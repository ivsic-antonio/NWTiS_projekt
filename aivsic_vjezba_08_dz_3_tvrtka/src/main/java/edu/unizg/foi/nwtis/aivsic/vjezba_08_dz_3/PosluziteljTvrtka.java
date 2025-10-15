package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;
import com.google.gson.Gson;
import edu.unizg.foi.nwtis.konfiguracije.Konfiguracija;
import edu.unizg.foi.nwtis.konfiguracije.KonfiguracijaApstraktna;
import edu.unizg.foi.nwtis.konfiguracije.NeispravnaKonfiguracija;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import edu.unizg.foi.nwtis.podaci.Obracun;
import edu.unizg.foi.nwtis.podaci.Partner;

public class PosluziteljTvrtka {

  /** Konfiguracijski podaci */
  protected Konfiguracija konfig;

  /** Pokretač dretvi */
  private ExecutorService executor = null;

  /** Liste aktivnih dretvi */
  private final List<Future<?>> dretveZaRegistraciju =
      Collections.synchronizedList(new ArrayList<>());
  private final List<Future<?>> dretveZaRad = Collections.synchronizedList(new ArrayList<>());

  /** Liste aktivnih mrežnih utičnica */
  private final List<Socket> aktivneUticnice = Collections.synchronizedList(new ArrayList<>());
  private ServerSocket ssKraj, ssRegistracija, ssRad;

  /** Pauza dretve. */
  private int pauzaDretve = 1000;

  /** Kod za kraj rada */
  private String kodZaKraj = "";

  private String kodZaAdminTvrtke = "";

  /** Zastavica za kraj rada */
  private AtomicBoolean kraj = new AtomicBoolean(false);

  private AtomicBoolean pauzaPosluziteljRegistracija = new AtomicBoolean(false);

  private AtomicBoolean pauzaPosluziteljPartneri = new AtomicBoolean(false);

  private final ReentrantLock obracunLock = new ReentrantLock();

  /** Predlošci */
  private Pattern predlozakKraj = Pattern.compile("^KRAJ (?<kodZaKraj>\\S+)$");
  private Pattern predlozakKuhinje = Pattern.compile("^kuhinja_[1-9]$");
  private Pattern predlozakPartnerRegistracija = Pattern.compile(
      "^PARTNER (?<id>\\d+) \"(?<naziv>[^\"]+)\" (?<vrstaKuhinje>\\S+) (?<adresa>\\S+) (?<mreznaVrata>\\d+) (?<gpsSirina>\\d+\\.\\d+) (?<gpsDuzina>\\d+\\.\\d+) (?<mreznaVrataKraj>\\d+) (?<adminKod>\\w+)$");
  private Pattern predlozakObrisi = Pattern.compile("^OBRIŠI (?<id>\\d+) (?<sigurnosniKod>\\S+)$");
  private Pattern predlozakPopis = Pattern.compile("^POPIS$");
  private Pattern predlozakJelovnik =
      Pattern.compile("^JELOVNIK (?<id>\\d+) (?<sigurnosniKod>\\S+)$");
  private Pattern predlozakKartaPica =
      Pattern.compile("^KARTAPIĆA (?<id>\\d+) (?<sigurnosniKod>\\S+)$");
  private Pattern predlozakObracun =
      Pattern.compile("^OBRAČUN (?<id>\\d+) (?<sigurnosniKod>\\S+)$");
  private Pattern predlozakStatus =
      Pattern.compile("^STATUS\\s+(?<kodZaAdminTvrtke>\\w+)\\s+(?<opcija>[12])$");
  private Pattern predlozakPauza =
      Pattern.compile("^PAUZA\\s+(?<kodZaAdminTvrtke>\\w+)\\s+(?<opcija>[12])$");
  private Pattern predlozakStart =
      Pattern.compile("^START\\s+(?<kodZaAdminTvrtke>\\w+)\\s+(?<opcija>[12])$");
  private Pattern predlozakSpava =
      Pattern.compile("^SPAVA\\s+(?<kodZaAdminTvrtke>\\w+)\\s+(?<milisek>\\d+)$");
  private Pattern predlozakOsvjezi = Pattern.compile("^OSVJEŽI\\s+(?<kodZaAdminTvrtke>\\w+)$");
  private Pattern predlozakKrajWS = Pattern.compile("^KRAJWS\\s+(?<kodZaKraj>\\w+)$");
  private Pattern predlozakObracunWS =
      Pattern.compile("^OBRAČUNWS\\s+(?<id>\\d+)\\s+(?<sigurnosniKod>\\d+)$");


  private Map<String, String> kuhinje = new ConcurrentHashMap<>();
  private Map<String, Map<String, Jelovnik>> jelovnici = new ConcurrentHashMap<>();
  private Map<String, KartaPica> kartaPica = new ConcurrentHashMap<>();
  private Map<Integer, Partner> partneri = new ConcurrentHashMap<>();
  private List obracuni = Collections.synchronizedList(new ArrayList());

  public static void main(String[] args) {
    if (args.length != 1) {
      return;
    }

    var program = new PosluziteljTvrtka();
    var nazivDatoteke = args[0];

    program.pripremiKreni(nazivDatoteke);
  }

  public void pripremiKreni(String nazivDatoteke) {
    if (!ucitajKonfiguraciju(nazivDatoteke) || !ucitajPartnere() || !ucitajJelovnike()
        || !ucitajKartuPica()) {
      return;
    }

    this.kodZaKraj = this.konfig.dajPostavku("kodZaKraj");
    this.kodZaAdminTvrtke = this.konfig.dajPostavku("kodZaAdminTvrtke");
    this.pauzaDretve = Integer.parseInt(this.konfig.dajPostavku("pauzaDretve"));


    var builder = Thread.ofVirtual();
    var factory = builder.factory();
    this.executor = Executors.newThreadPerTaskExecutor(factory);

    var dretvaZaKraj = this.executor.submit(() -> this.pokreniPosluziteljKraj());
    var dretvaZaRegistracijuPartnera =
        this.executor.submit(() -> this.pokreniPosluziteljZaRegistracijuPartnera());
    var dretvaZaRadSPartnerima =
        this.executor.submit(() -> this.pokreniPosluziteljZaRadSPartnerima());

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      obradiNasilniPrekid();
    }));

    while (!dretvaZaKraj.isDone()) {
      try {
        Thread.sleep(this.pauzaDretve);
      } catch (InterruptedException e) {
      }
    }

    dretvaZaRegistracijuPartnera.cancel(true);
    dretvaZaRadSPartnerima.cancel(true);
    this.executor.shutdown();
  }

  private void obradiNasilniPrekid() {
    this.kraj.set(true);

    int zatvorenoVeza = zatvoriAktivneUticnice();

    zatvoriServerSocket(ssKraj);
    zatvoriServerSocket(ssRegistracija);
    zatvoriServerSocket(ssRad);

    int prekinutoDretvi = zaustaviSveDretve();

    System.out.printf("Zatvoreno %d veza na mrežnim utičnicama%n", zatvorenoVeza);
    System.out.printf("Prekinuto %d virtualnih dretvi%n", prekinutoDretvi);
  }

  private int zatvoriAktivneUticnice() {
    synchronized (aktivneUticnice) {
      return (int) aktivneUticnice.stream().peek(s -> {
        try {
          s.close();
        } catch (IOException e) {
        }
      }).count();
    }
  }

  private int zaustaviSveDretve() {
    dretveZaRegistraciju.removeIf(Future::isDone);
    dretveZaRad.removeIf(Future::isDone);
    int ukupno = dretveZaRegistraciju.size() + dretveZaRad.size();
    zaustaviDretve(dretveZaRegistraciju);
    zaustaviDretve(dretveZaRad);
    return ukupno;
  }

  private void zatvoriServerSocket(ServerSocket ss) {
    if (ss != null && !ss.isClosed()) {
      try {
        ss.close();
      } catch (IOException e) {
      }
    }
  }

  private void zaustaviDretve(List<Future<?>> futures) {
    synchronized (futures) {
      for (Future<?> f : futures) {
        if (!f.isDone())
          f.cancel(true);
      }
    }
  }

  public void pokreniPosluziteljKraj() {
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataKraj"));
    var brojCekaca = Integer.parseInt(this.konfig.dajPostavku("brojCekaca"));
    try (ServerSocket ss = new ServerSocket(mreznaVrata, brojCekaca)) {
      while (!this.kraj.get()) {
        var mreznaUticnica = ss.accept();
        this.obradaKomandiPosluziteljaZaKraj(mreznaUticnica);
      }
    } catch (IOException e) {
    } finally {
      zatvoriServerSocket(ssKraj);
    }
  }

  public void pokreniPosluziteljZaRegistracijuPartnera() {
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataRegistracija"));
    var brojCekaca = Integer.parseInt(this.konfig.dajPostavku("brojCekaca"));
    try {
      this.ssRegistracija = new ServerSocket(mreznaVrata, brojCekaca);
      while (!this.kraj.get()) {
        Socket mreznaUticnica = ssRegistracija.accept();
        aktivneUticnice.add(mreznaUticnica);

        Future<?> future = executor.submit(() -> {
          try {
            obradaKomandiPosluziteljZaRegistracijuPartnera(mreznaUticnica);
          } finally {
            aktivneUticnice.remove(mreznaUticnica);
          }
        });
        dretveZaRegistraciju.add(future);
        dretveZaRegistraciju.removeIf(Future::isDone);
      }
    } catch (IOException e) {
    } finally {
      zatvoriServerSocket(ssRegistracija);
    }
  }

  public void pokreniPosluziteljZaRadSPartnerima() {
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataRad"));
    var brojCekaca = Integer.parseInt(this.konfig.dajPostavku("brojCekaca"));
    try {
      this.ssRad = new ServerSocket(mreznaVrata, brojCekaca);
      while (!this.kraj.get()) {
        Socket mreznaUticnica = ssRad.accept();
        aktivneUticnice.add(mreznaUticnica);

        Future<?> futute = executor.submit(() -> {
          try {
            obradaKomandiPosluziteljZaRadSPartnerima(mreznaUticnica);
          } finally {
            aktivneUticnice.remove(mreznaUticnica);
          }
        });
        dretveZaRad.add(futute);
        dretveZaRad.removeIf(Future::isDone);
      }
    } catch (IOException e) {
    } finally {
      zatvoriServerSocket(ssRad);
    }
  }

  public Boolean obradaKomandiPosluziteljaZaKraj(Socket mreznaUticnica) {
    try {
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));
      String linija = in.readLine();
      mreznaUticnica.shutdownInput();

      String poruka = "";

      switch (linija.split(" ")[0]) {
        case "STATUS":
          poruka = obradiStatus(linija);
          break;

        case "PAUZA":
          poruka = obradiPauza(linija);
          break;

        case "START":
          poruka = obradiStart(linija);
          break;

        case "SPAVA":
          poruka = obradiSpava(linija);
          break;

        case "KRAJ":
          poruka = obradiKraj(linija);
          break;

        case "KRAJWS":
          poruka = obradiKrajWS(linija);
          break;

        case "OSVJEŽI":
          poruka = obradiOsvjezi(linija);
          break;

        default:
          poruka = "ERROR 20 - Format komande nije ispravan\n";
          break;
      }

      out.write(poruka);
      out.flush();
      mreznaUticnica.shutdownOutput();
      mreznaUticnica.close();
    } catch (Exception e) {

    }
    return Boolean.TRUE;
  }


  private String obradiOsvjezi(String komanda) {
    var poklapanje = this.predlozakOsvjezi.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (poklapanje.group("kodZaAdminTvrtke").equals(this.kodZaAdminTvrtke)) {

        if (this.pauzaPosluziteljPartneri.get()) {
          return ("ERROR 15 - Poslužitelj za partnere u pauzi\n");
        } else {
          if (!ucitajKartuPica() || !ucitajJelovnike()) {
            return ("ERROR 19 - Nešto drugo nije u redu\n");
          } else {
            return ("OK\n");
          }
        }
      } else {
        return ("ERROR 12 - Pogrešan kodZaAdminTvrtke\n");
      }
    } else {
      return ("ERROR 10 - Format komande nije ispravan\n");
    }
  }



  private String obradiKrajWS(String komanda) {
    var poklapanje = this.predlozakKrajWS.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (poklapanje.group("kodZaKraj").equals(this.kodZaKraj)) {

        var statusPosluziteljaPartnera = zaustaviPosluziteljePartnere();

        if (statusPosluziteljaPartnera) {
          this.kraj.set(true);
          return ("OK\n");
        } else {
          return ("ERROR 14 - Barem jedan partner nije završio rad\n");
        }
      } else {
        return ("ERROR 10 - Kod za kraj nije ispravan\n");
      }
    } else {
      return ("ERROR 10 - Format komande nije ispravan\n");
    }
  }


  private boolean zaustaviPosluziteljePartnere() {
    boolean sviOk = true;

    for (Partner partner : this.partneri.values()) {
      try (var mreznaUticnica = new Socket(partner.adresa(), partner.mreznaVrataKraj());) {

        try (
            BufferedReader in =
                new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream()));
            PrintWriter out = new PrintWriter(mreznaUticnica.getOutputStream(), true)) {

          out.println("KRAJ " + kodZaKraj + "\n");
          String odgovor = in.readLine();

          if (!"OK".equals(odgovor)) {
            sviOk = false;
          }

        } catch (IOException e) {
          sviOk = false;
        }

      } catch (IOException e) {
        sviOk = false;
      }
    }

    return sviOk ? true : false;
  }

  private String obradiSpava(String komanda) {
    var poklapanje = this.predlozakSpava.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (poklapanje.group("kodZaAdminTvrtke").equals(this.kodZaAdminTvrtke)) {
        var spavanje = Integer.parseInt(poklapanje.group("milisek"));
        try {
          Thread.sleep(spavanje);
          return ("OK\n");
        } catch (InterruptedException e) {
          return ("ERROR 16 – Prekid spavanja dretve\n");
        }
      } else {
        return ("ERROR 12 - Pogrešan kodZaAdminTvrtke\n");
      }
    } else {
      return ("ERROR 10 - Format komande nije ispravan\n");
    }
  }

  private String obradiStart(String komanda) {
    var poklapanje = this.predlozakStart.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (poklapanje.group("kodZaAdminTvrtke").equals(this.kodZaAdminTvrtke)) {
        if (Integer.parseInt(poklapanje.group("opcija")) == 1) {
          if (!this.pauzaPosluziteljRegistracija.get()) {
            return ("ERROR 13 - Pogrešna promjena pauze ili starta\n");
          } else {
            this.pauzaPosluziteljRegistracija.set(false);
            return ("OK\n");
          }
        } else {
          if (!this.pauzaPosluziteljPartneri.get()) {
            return ("ERROR 13 - Pogrešna promjena pauze ili starta\n");
          } else {
            this.pauzaPosluziteljPartneri.set(false);
            return ("OK\n");
          }
        }
      } else {
        return ("ERROR 12 - Pogrešan kodZaAdminTvrtke\n");
      }
    } else {
      return ("ERROR 10 - Format komande nije ispravan\n");
    }
  }

  private String obradiPauza(String komanda) {
    var poklapanje = this.predlozakPauza.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (poklapanje.group("kodZaAdminTvrtke").equals(this.kodZaAdminTvrtke)) {
        if (Integer.parseInt(poklapanje.group("opcija")) == 1) {
          if (this.pauzaPosluziteljRegistracija.get()) {
            return ("ERROR 13 - Pogrešna promjena pauze ili starta\n");
          } else {
            this.pauzaPosluziteljRegistracija.set(true);
            return ("OK\n");
          }
        } else {
          if (this.pauzaPosluziteljPartneri.get()) {
            return ("ERROR 13 - Pogrešna promjena pauze ili starta\n");
          } else {
            this.pauzaPosluziteljPartneri.set(true);
            return ("OK\n");
          }
        }
      } else {
        return ("ERROR 12 - Pogrešan kodZaAdminTvrtke\n");
      }
    } else {
      return ("ERROR 10 - Format komande nije ispravan\n");
    }
  }

  private String obradiStatus(String komanda) {
    var poklapanje = this.predlozakStatus.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (poklapanje.group("kodZaAdminTvrtke").equals(this.kodZaAdminTvrtke)) {
        var statusniKod = 0;
        if (Integer.parseInt(poklapanje.group("opcija")) == 1) {
          statusniKod = (this.pauzaPosluziteljRegistracija.get()) ? 0 : 1;
        } else {
          statusniKod = (this.pauzaPosluziteljPartneri.get()) ? 0 : 1;
        }
        return ("OK " + statusniKod + "\n");
      } else {
        return ("ERROR 12 - Pogrešan kodZaAdminTvrtke\n");
      }
    } else {
      return ("ERROR 10 - Format komande nije ispravan\n");
    }
  }

  public Boolean obradaKomandiPosluziteljZaRegistracijuPartnera(Socket mreznaUticnica) {
    try {
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));
      String linija = in.readLine();
      mreznaUticnica.shutdownInput();

      String poruka = "";

      switch (linija.split(" ")[0]) {
        case "PARTNER":
          poruka = obradiRegistraciju(linija);
          break;
        case "OBRIŠI":
          poruka = obradiBrisanje(linija);
          break;

        case "POPIS":
          poruka = obradiPopis(linija);
          break;

        default:
          poruka = "ERROR 20 - Format komande nije ispravan\n";
          break;
      }

      out.write(poruka);
      out.flush();
      mreznaUticnica.shutdownOutput();
      mreznaUticnica.close();
    } catch (Exception e) {

    }
    return Boolean.TRUE;
  }

  public Boolean obradaKomandiPosluziteljZaRadSPartnerima(Socket mreznaUticnica) {
    try {
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));
      String linija = in.readLine();


      String poruka = "";

      switch (linija.split(" ")[0]) {
        case "JELOVNIK":
          poruka = obradiJelovnik(linija);
          mreznaUticnica.shutdownInput();
          break;
        case "KARTAPIĆA":
          poruka = obradiKartaPica(linija);
          mreznaUticnica.shutdownInput();
          break;

        case "OBRAČUN":

          poruka = obradiObracun(linija, in, mreznaUticnica);
          mreznaUticnica.shutdownInput();
          break;

        case "OBRAČUNWS":
          // TODO
          poruka = obradiObracunWS(linija);
          mreznaUticnica.shutdownInput();
          break;

        default:
          poruka = "ERROR 30 - Format komande nije ispravan\n";
          break;
      }

      out.write(poruka);
      out.flush();
      mreznaUticnica.shutdownOutput();
      mreznaUticnica.close();
    } catch (Exception e) {

    }
    return Boolean.TRUE;
  }


  private String obradiObracunWS(String komanda) {
    // TODO
    var poklapanje = this.predlozakObracunWS.matcher(komanda);
    var status = poklapanje.matches();
    if (status) {
      return ("OK\n");
    } else {
      return ("ERROR 30 - Format komande nije ispravan\n");
    }
  }

  public String obradiKraj(String linija) {

    var poklapanje = this.predlozakKraj.matcher(linija);
    var status = poklapanje.matches();

    if (status) {
      if (poklapanje.group("kodZaKraj").equals(this.kodZaKraj)) {
        if (zaustaviPosluziteljePartnere()) {
          if (posaljiZahtjevHEAD()) {
            this.kraj.set(true);
            return ("OK\n");
          } else {
            return ("ERROR 17 - RESTful zahtjev nije uspješan\n");
          }
        } else {
          return ("ERROR 14 - Barem jedan partner nije završio rad\n");
        }
      } else {
        return ("ERROR 10 - Kod za kraj nije ispravan\n");
      }
    } else {
      return ("ERROR 10 - Format komande nije ispravan\n");
    }
  }

  private boolean posaljiZahtjevHEAD() {

    try {
      URL url = new URI(this.konfig.dajPostavku("restAdresa").concat("/kraj/info")).toURL();

      HttpURLConnection con = (HttpURLConnection) url.openConnection();

      con.setRequestMethod("HEAD");
      con.setConnectTimeout(2000);
      con.setReadTimeout(2000);

      int responseCode = con.getResponseCode();

      if (responseCode == 200) {
        con.disconnect();
        return true;
      } else {
        return false;
      }

    } catch (Exception e) {
      return false;
    }
  }

  public String obradiRegistraciju(String komanda) {
    var poklapanje = this.predlozakPartnerRegistracija.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (!this.partneri.containsKey(Integer.parseInt(poklapanje.group("id")))) {
        var id = Integer.parseInt(poklapanje.group("id"));
        var naziv = poklapanje.group("naziv");
        var vrstaKuhinje = poklapanje.group("vrstaKuhinje");
        var adresa = poklapanje.group("adresa");
        var mreznaVrata = Integer.parseInt(poklapanje.group("mreznaVrata"));
        var gpsSirina = Float.parseFloat(poklapanje.group("gpsSirina"));
        var gpsDuzina = Float.parseFloat(poklapanje.group("gpsDuzina"));
        var mreznaVrataKraj = Integer.parseInt(poklapanje.group("mreznaVrataKraj"));

        var nazivAdresa = naziv.concat(adresa).hashCode();
        var sigurnosniKod = Integer.toHexString(nazivAdresa);

        var adminKod = poklapanje.group("adminKod");

        var partner = new Partner(id, naziv, vrstaKuhinje, adresa, mreznaVrata, mreznaVrataKraj,
            gpsSirina, gpsDuzina, sigurnosniKod, adminKod);

        this.partneri.put(id, partner);

        if (!spremiPartnere()) {
          return ("ERROR 29 - Nešto drugo nije u redu\n");
        }
        return ("OK " + sigurnosniKod + "\n");
      } else {
        return ("ERROR 21 - Već postoji partner s id u kolekciji partnera\n");
      }
    } else {
      return ("ERROR 20 - Format komande nije ispravan\n");
    }
  };

  public String obradiBrisanje(String komanda) {
    var poklapanje = this.predlozakObrisi.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.partneri.containsKey(Integer.parseInt(poklapanje.group("id")))) {
        var id = Integer.parseInt(poklapanje.group("id"));
        var sigurnosniKod = poklapanje.group("sigurnosniKod");

        if (this.partneri.get(id).sigurnosniKod().equals(sigurnosniKod)) {
          this.partneri.remove(id);

          if (!spremiPartnere()) {
            return ("ERROR 29 - Nešto drugo nije u redu\n");
          }

          return ("OK\n");
        } else {
          return ("ERROR 22 - Neispravan sigurnosni kod partnera\n");
        }
      } else {
        return ("ERROR 23 - Ne postoji partner s id u kolekciji partnera i/ili neispravan sigurnosni kod partnera");
      }
    } else {
      return ("ERROR 20 - Format komande nije ispravan\n");
    }
  };

  public String obradiPopis(String komanda) {
    var poklapanje = this.predlozakPopis.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      Gson gson = new Gson();
      List<Partner> partneriLista = new ArrayList<>(this.partneri.values());
      return "OK\n" + gson.toJson(partneriLista) + "\n";
    } else {
      return ("ERROR 20 - Format komande nije ispravan\n");
    }
  };

  public String obradiJelovnik(String komanda) {
    var poklapanje = this.predlozakJelovnik.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.partneri.containsKey(Integer.parseInt(poklapanje.group("id")))) {
        var id = Integer.parseInt(poklapanje.group("id"));
        var sigurnosniKod = poklapanje.group("sigurnosniKod");

        if (this.partneri.get(id).sigurnosniKod().equals(sigurnosniKod)) {
          var vrstaKuhinje = this.partneri.get(id).vrstaKuhinje();

          if (this.jelovnici.containsKey(vrstaKuhinje)) {
            Map<String, Jelovnik> jelovnik = new ConcurrentHashMap<>();
            jelovnik = this.jelovnici.get(vrstaKuhinje);

            Gson gson = new Gson();
            List<Jelovnik> jelovnikLista = new ArrayList<>(jelovnik.values());
            return "OK\n" + gson.toJson(jelovnikLista) + "\n";
          } else {
            return ("ERROR 32 - Ne postoji jelovnik s vrstom kuhinje koju partner ima ugovorenu\n");
          }
        } else {
          return ("ERROR 31 - Neispravan sigurnosni kod partnera\n");
        }
      } else {
        return ("ERROR 31 - Ne postoji partner s id u kolekciji partnera\n");
      }
    } else {
      return ("ERROR 30 - Format komande nije ispravan\n");
    }
  }

  public String obradiKartaPica(String komanda) {
    var poklapanje = this.predlozakKartaPica.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.partneri.containsKey(Integer.parseInt(poklapanje.group("id")))) {
        var id = Integer.parseInt(poklapanje.group("id"));
        var sigurnosniKod = poklapanje.group("sigurnosniKod");

        if (this.partneri.get(id).sigurnosniKod().equals(sigurnosniKod)) {
          Gson gson = new Gson();
          List<KartaPica> kartaPicaLista = new ArrayList<>(this.kartaPica.values());
          return "OK\n" + gson.toJson(kartaPicaLista) + "\n";
        } else {
          return ("ERROR 31 - Neispravan sigurnosni kod partnera\n");
        }
      } else {
        return ("ERROR 31 - Ne postoji partner s id u kolekciji partnera\n");
      }
    } else {
      return ("ERROR 30 - Format komande nije ispravan\n");
    }
  }

  public String obradiObracun(String komanda, BufferedReader in, Socket mreznaUticnica) {
    var poklapanje = this.predlozakObracun.matcher(komanda);
    var status = poklapanje.matches();
    if (status) {
      if (this.partneri.containsKey(Integer.parseInt(poklapanje.group("id")))) {
        var id = Integer.parseInt(poklapanje.group("id"));
        var sigurnosniKod = poklapanje.group("sigurnosniKod");
        if (this.partneri.get(id).sigurnosniKod().equals(sigurnosniKod)) {
          obracunLock.lock();
          StringBuilder sb = new StringBuilder();
          try {
            mreznaUticnica.setSoTimeout(5000);
            String line;
            while ((line = in.readLine()) != null) {
              sb.append(line.trim());
              if (line.trim().endsWith("]")) {
                break;
              }
              if (sb.length() == 0) {
                break;
              }
            }
            Gson gson = new Gson();
            List<Obracun> noviObracuni =
                Arrays.asList(gson.fromJson(sb.toString(), Obracun[].class));

            for (Obracun obracun : noviObracuni) {
              if (obracun.partner() != id) {
                return "ERROR 35 - Neispravan obračun\n";
              }
            }
            ucitajObracune();
            this.obracuni.addAll(noviObracuni);
            spremiObracune();
            return ("OK\n");
          } catch (Exception e) {
            return "ERROR 35 - Neispravan obračun\n";
          } finally {
            obracunLock.unlock();
          }
        } else {
          return ("ERROR 31 - Neispravan sigurnosni kod partnera\n");
        }
      } else {
        return ("ERROR 31 - Ne postoji partner s id u kolekciji partnera\n");
      }
    } else {
      return ("ERROR 30 - Format komande nije ispravan\n");
    }
  }

  public boolean ucitajPartnere() {
    var datoteka = provjeraDatotekaPartnera();
    if (datoteka != null) {
      try (var br = Files.newBufferedReader(datoteka)) {
        Gson gson = new Gson();
        var partneriNiz = gson.fromJson(br, Partner[].class);
        var partneriTok = Arrays.stream(partneriNiz);
        partneriTok.forEach(partner -> this.partneri.put(partner.id(), partner));
      } catch (IOException ex) {
        return false;
      }
    } else {
      Gson gson = new Gson();
      Path putanjaDatoteke = Path.of(this.konfig.dajPostavku("datotekaPartnera"));
      try (BufferedWriter pisac = Files.newBufferedWriter(putanjaDatoteke)) {
        gson.toJson(new Partner[0], pisac);
      } catch (IOException e) {
        return false;
      }
    }
    return true;
  }

  public boolean ucitajObracune() {
    var datoteka = provjeraDatotekaObracun();
    if (datoteka != null) {
      try (var br = Files.newBufferedReader(datoteka)) {
        Gson gson = new Gson();
        var obracuniNiz = gson.fromJson(br, Obracun[].class);
        var obracuniTok = Arrays.stream(obracuniNiz);
        this.obracuni.clear();
        obracuniTok.forEach(obracun -> this.obracuni.add(obracun));
      } catch (IOException ex) {
        return false;
      }
    } else {
      Gson gson = new Gson();
      Path putanjaDatoteke = Path.of(this.konfig.dajPostavku("datotekaObracuna"));
      try (BufferedWriter pisac = Files.newBufferedWriter(putanjaDatoteke)) {
        gson.toJson(new Obracun[0], pisac);
      } catch (IOException e) {
        return false;
      }
    }
    return true;
  }

  public Path provjeraDatotekaPartnera() {
    var nazivDatotekePartnera = this.konfig.dajPostavku("datotekaPartnera");
    var datoteka = Path.of(nazivDatotekePartnera);
    if (!Files.exists(datoteka) || !Files.isRegularFile(datoteka) || !Files.isReadable(datoteka)) {
      return null;
    }
    return datoteka;
  }

  public Path provjeraDatotekaObracun() {
    var nazivDatotekeObracun = this.konfig.dajPostavku("datotekaObracuna");
    var datoteka = Path.of(nazivDatotekeObracun);
    if (!Files.exists(datoteka) || !Files.isRegularFile(datoteka) || !Files.isReadable(datoteka)) {
      return null;
    }
    return datoteka;
  }

  public void dohvatiKuhinje() {
    var postavke = this.konfig.dajSvePostavke();
    postavke.forEach((k, v) -> {
      var poklapanje = this.predlozakKuhinje.matcher(k.toString().trim());
      var status = poklapanje.matches();

      if (status) {
        this.kuhinje.put(k.toString(), v.toString());
      }
    });
  }

  public boolean ucitajJelovnike() {
    dohvatiKuhinje();

    for (String kuhinja : this.kuhinje.keySet()) {
      var nazivDatotekeJelovnika = kuhinja.concat(".json");
      var vrstaKuhinje = this.kuhinje.get(kuhinja).split(";")[0];
      var datoteka = Path.of(nazivDatotekeJelovnika);
      if (!Files.exists(datoteka) || !Files.isRegularFile(datoteka)
          || !Files.isReadable(datoteka)) {
        return false;
      }

      try (var br = Files.newBufferedReader(datoteka)) {
        Gson gson = new Gson();
        var jelovnikNiz = gson.fromJson(br, Jelovnik[].class);
        var jelovnikTok = Arrays.stream(jelovnikNiz);
        jelovnikTok.forEach(jelo -> this.jelovnici
            .computeIfAbsent(vrstaKuhinje, k -> new ConcurrentHashMap<>()).put(jelo.id(), jelo));
      } catch (IOException ex) {
        return false;
      }
    }
    return true;
  }

  public boolean ucitajKartuPica() {
    var nazivDatotekePica = this.konfig.dajPostavku("datotekaKartaPica");
    var datoteka = Path.of(nazivDatotekePica);
    if (!Files.exists(datoteka) || !Files.isRegularFile(datoteka) || !Files.isReadable(datoteka)) {
      return false;
    }

    try (var br = Files.newBufferedReader(datoteka)) {
      Gson gson = new Gson();
      var kartaPicaNiz = gson.fromJson(br, KartaPica[].class);
      var kartaPicaTok = Arrays.stream(kartaPicaNiz);
      kartaPicaTok.forEach(kp -> this.kartaPica.put(kp.id(), kp));
    } catch (IOException ex) {
      return false;
    }

    return true;
  }

  private boolean spremiPartnere() {
    Path datoteka = Path.of(this.konfig.dajPostavku("datotekaPartnera"));
    try (BufferedWriter pisac = Files.newBufferedWriter(datoteka)) {
      Gson gson = new Gson();
      List<Partner> partneriLista = new ArrayList<>(this.partneri.values());
      gson.toJson(partneriLista, pisac);
      return true;
    } catch (IOException e) {
      return false;
    }
  }

  private boolean spremiObracune() {
    Path datoteka = Path.of(this.konfig.dajPostavku("datotekaObracuna"));
    try (BufferedWriter pisac = Files.newBufferedWriter(datoteka)) {
      Gson gson = new Gson();
      List<Obracun> obracunLista = new ArrayList<>(this.obracuni);
      gson.toJson(obracunLista, pisac);
      return true;
    } catch (IOException e) {
      return false;
    }
  }



  /**
   * Ucitaj konfiguraciju.
   *
   * @param nazivDatoteke naziv datoteke
   * @return true, ako je uspješno učitavanje konfiguracije
   */
  public boolean ucitajKonfiguraciju(String nazivDatoteke) {
    try {
      this.konfig = KonfiguracijaApstraktna.preuzmiKonfiguraciju(nazivDatoteke);
      return true;
    } catch (NeispravnaKonfiguracija ex) {

    }
    return false;
  }
}
