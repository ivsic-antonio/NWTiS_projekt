package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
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
import java.util.regex.Pattern;
import com.google.gson.Gson;
import edu.unizg.foi.nwtis.konfiguracije.Konfiguracija;
import edu.unizg.foi.nwtis.konfiguracije.KonfiguracijaApstraktna;
import edu.unizg.foi.nwtis.konfiguracije.NeispravnaKonfiguracija;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import edu.unizg.foi.nwtis.podaci.Narudzba;
import edu.unizg.foi.nwtis.podaci.Obracun;

public class PosluziteljPartner {

  /** Konfiguracijski podaci */
  private Konfiguracija konfig;

  /** Pokretač dretvi */
  private ExecutorService executor = null;

  private final List<Future<?>> dretveZaKraj = Collections.synchronizedList(new ArrayList<>());
  private final List<Future<?>> dretvaZaPrijemZahtjevaKupca =
      Collections.synchronizedList(new ArrayList<>());

  /** Liste aktivnih mrežnih utičnica */
  private final List<Socket> aktivneUticnice = Collections.synchronizedList(new ArrayList<>());
  private ServerSocket ssKraj, ssPrijemZahtjeva;

  /** Pauza dretve. */
  private int pauzaDretve = 1000;

  private int kvotaNarudzbi = 0;

  private AtomicBoolean kraj = new AtomicBoolean(false);

  private AtomicBoolean pauzaPosluziteljKupci = new AtomicBoolean(false);

  /** Predlošci */
  private Pattern predlozakKraj = Pattern.compile("^KRAJ$");
  private Pattern predlozakPartner = Pattern.compile("^PARTNER$");
  private Pattern predlozakJelovnik = Pattern.compile("^JELOVNIK (?<korisnik>\\S+)$");
  private Pattern predlozakKartaPica = Pattern.compile("^KARTAPIĆA (?<korisnik>\\S+)$");
  private Pattern predlozakNarudzba = Pattern.compile("^NARUDŽBA (?<korisnik>\\S+)$");
  private Pattern predlozakJelo =
      Pattern.compile("^JELO (?<korisnik>\\S+) (?<idJela>\\S+) (?<kolicina>\\S+)$");
  private Pattern predlozakPice =
      Pattern.compile("^PIĆE (?<korisnik>\\S+) (?<idPica>\\S+) (?<kolicina>\\S+)$");
  private Pattern predlozakRacun = Pattern.compile("^RAČUN (?<korisnik>\\S+)$");
  private Pattern predlozakStanje = Pattern.compile("^STANJE\\s+(?<korisnik>\\w+)$");
  private Pattern predlozakKrajKod = Pattern.compile("^KRAJ\\s+(?<kodZaKraj>\\w+)$");
  private Pattern predlozakOsvjezi =
      Pattern.compile("^OSVJEŽI\\s+(?<kodZaAdminPartnera>\\w+)\\s+1$");
  private Pattern predlozakStatus = Pattern.compile("^STATUS\\s+(?<kodZaAdminPartnera>\\w+)\\s+1$");
  private Pattern predlozakPauza = Pattern.compile("^PAUZA\\s+(?<kodZaAdminPartnera>\\w+)\\s+1$");
  private Pattern predlozakStart = Pattern.compile("^START\\s+(?<kodZaAdminPartnera>\\w+)\\s+1$");
  private Pattern predlozakSpava =
      Pattern.compile("^SPAVA\\s+(?<kodZaAdminPartnera>\\w+)\\s+(?<milisek>\\d+)$");

  private Map<String, Jelovnik> jelovnici = new ConcurrentHashMap<>();
  private Map<String, KartaPica> kartaPica = new ConcurrentHashMap<>();
  private Map<String, List<Narudzba>> otvoreneNarudzbe = new ConcurrentHashMap<>();
  private List<List<Narudzba>> placeneNarudzbe = new ArrayList<>();
  private List<Obracun> obracun = new ArrayList<>();

  public static void main(String[] args) {
    if (args.length < 1 || args.length > 2) {
      return;
    }

    var program = new PosluziteljPartner();
    var nazivDatoteke = "";


    switch (args.length) {
      case 1:
        nazivDatoteke = args[0];
        if (!program.ucitajKonfiguraciju(nazivDatoteke)) {

          return;
        }

        program.registrirajPartnera();
        return;

      case 2:
        nazivDatoteke = args[0];
        if (!program.ucitajKonfiguraciju(nazivDatoteke)) {

          return;
        }
        var linija = args[1].trim();

        var poklapanje = program.predlozakKraj.matcher(linija);
        var status = poklapanje.matches();
        if (status) {
          program.posaljiKraj();
          return;
        } else {
          poklapanje = program.predlozakPartner.matcher(linija);
          status = poklapanje.matches();
          if (status) {
            program.pripremiKreni();
          } else {
            return;
          }
        }
        break;
    }
  }

  public void pripremiKreni() {
    if (!dohvatiPodatke()) {
      return;
    }

    this.pauzaDretve = Integer.parseInt(this.konfig.dajPostavku("pauzaDretve"));
    this.kvotaNarudzbi = Integer.parseInt(this.konfig.dajPostavku("kvotaNarudzbi"));
    this.obracun = new ArrayList<Obracun>();

    var builder = Thread.ofVirtual();
    var factory = builder.factory();
    this.executor = Executors.newThreadPerTaskExecutor(factory);

    var dretvaZaKraj = this.executor.submit(() -> this.pokreniPosluziteljZaKrajRada());
    var dretvaZaPrijemZahtjevaKupca =
        this.executor.submit(() -> this.pokreniPosluziteljZaPrijemZahtjevaKupca());

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      obradiNasilniPrekid();
    }));

    while (!dretvaZaKraj.isDone()) {
      try {
        Thread.sleep(this.pauzaDretve);
      } catch (InterruptedException e) {
      }
    }

    dretvaZaPrijemZahtjevaKupca.cancel(true);
    this.executor.shutdown();
  }

  private void registrirajPartnera() {
    var adresa = this.konfig.dajPostavku("adresa").trim();
    var mreznaVrataRegistracije =
        Integer.parseInt(this.konfig.dajPostavku("mreznaVrataRegistracija").trim());
    var id = Integer.parseInt(this.konfig.dajPostavku("id").trim());
    var nazivPartnera = this.konfig.dajPostavku("naziv").trim();
    var vrstaKuhinje = this.konfig.dajPostavku("kuhinja".trim());
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrata").trim());
    var gpsSirina = this.konfig.dajPostavku("gpsSirina").trim();
    var gpsDuzina = this.konfig.dajPostavku("gpsDuzina").trim();

    try {
      var mreznaUticnica = new Socket(adresa, mreznaVrataRegistracije);
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));

      String komanda = "PARTNER " + id + " \"" + nazivPartnera + "\" " + vrstaKuhinje + " " + adresa
          + " " + mreznaVrata + " " + gpsSirina + " " + gpsDuzina + "\n";
      out.write(komanda);

      out.flush();
      mreznaUticnica.shutdownOutput();
      var linija = in.readLine();
      System.out.println(linija);
      mreznaUticnica.shutdownInput();
      if (linija.startsWith("OK")) {
        var sigurnosniKod = linija.split(" ")[1];
        if (this.konfig.postojiPostavka("sigKod")) {
          this.konfig.azurirajPostavku("sigKod", sigurnosniKod);
        } else {
          this.konfig.spremiPostavku("sigKod", sigurnosniKod);
        }
        try {
          this.konfig.spremiKonfiguraciju();
        } catch (NeispravnaKonfiguracija e) {
        }
      }
      mreznaUticnica.close();
    } catch (IOException e) {
    }
  }

  private void obradiNasilniPrekid() {
    this.kraj.set(true);

    int zatvorenoVeza = zatvoriAktivneUticnice();

    zatvoriServerSocket(ssKraj);
    zatvoriServerSocket(ssPrijemZahtjeva);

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
    dretvaZaPrijemZahtjevaKupca.removeIf(Future::isDone);
    int ukupno = dretvaZaPrijemZahtjevaKupca.size();
    zaustaviDretve(dretvaZaPrijemZahtjevaKupca);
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

  public void pokreniPosluziteljZaKrajRada() {
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataKrajPartner"));
    var brojCekaca = Integer.parseInt(this.konfig.dajPostavku("brojCekaca"));
    try (ServerSocket ss = new ServerSocket(mreznaVrata, brojCekaca)) {
      while (!this.kraj.get()) {
        var mreznaUticnica = ss.accept();
        this.obradaKomandiPosluziteljZaKrajRada(mreznaUticnica);
      }
    } catch (IOException e) {
    } finally {
      zatvoriServerSocket(ssKraj);
    }
  }

  private boolean obradaKomandiPosluziteljZaKrajRada(Socket mreznaUticnica) {
    try {
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));
      String linija = in.readLine();
      mreznaUticnica.shutdownInput();

      String poruka = "";

      switch (linija.split(" ")[0]) {
        case "KRAJ":
          poruka = obradiKrajKodZaKraj(linija);
          break;

        case "OSVJEŽI":
          poruka = obradiOsvjezi(linija);
          break;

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

        default:
          poruka = "ERROR 60 - Format komande nije ispravan\n";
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

  public void pokreniPosluziteljZaPrijemZahtjevaKupca() {
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrata"));
    var brojCekaca = Integer.parseInt(this.konfig.dajPostavku("brojCekaca"));
    try {
      this.ssPrijemZahtjeva = new ServerSocket(mreznaVrata, brojCekaca);
      while (!this.kraj.get()) {
        Socket mreznaUticnica = ssPrijemZahtjeva.accept();
        aktivneUticnice.add(mreznaUticnica);

        Future<?> future = executor.submit(() -> {
          try {
            obradaKomandiPosluziteljZaPrijemZahtjevaKupca(mreznaUticnica);
          } finally {
            aktivneUticnice.remove(mreznaUticnica);
          }
        });
        dretvaZaPrijemZahtjevaKupca.add(future);
        dretvaZaPrijemZahtjevaKupca.removeIf(Future::isDone);
      }
    } catch (IOException e) {
    } finally {
      zatvoriServerSocket(ssPrijemZahtjeva);
    }
  }


  public Boolean obradaKomandiPosluziteljZaPrijemZahtjevaKupca(Socket mreznaUticnica) {
    try {
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));
      String linija = in.readLine();
      mreznaUticnica.shutdownInput();

      String poruka = "";

      switch (linija.split(" ")[0]) {
        case "JELOVNIK":
          poruka = obradiJelovnik(linija);
          break;
        case "KARTAPIĆA":
          poruka = obradiKartaPica(linija);
          break;

        case "NARUDŽBA":
          poruka = obradiNarudzba(linija);
          break;

        case "JELO":
          poruka = obradiJelo(linija);
          break;

        case "PIĆE":
          poruka = obradiPice(linija);
          break;

        case "RAČUN":
          poruka = obradiRacun(linija);
          break;

        case "STANJE":
          poruka = obradiStanje(linija);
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

  private String obradiStanje(String komanda) {
    var poklapanje = this.predlozakStanje.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.pauzaPosluziteljKupci.get()) {
        return "ERROR 48 - Poslužitelj za prijem zahtjeva kupaca u pauzi\n";
      } else {
        var korisnik = poklapanje.group("korisnik");
        if (this.otvoreneNarudzbe.containsKey(korisnik)) {
          Gson gson = new Gson();
          List<Narudzba> narudzbaLista = new ArrayList<>(this.otvoreneNarudzbe.get(korisnik));
          return "OK\n" + gson.toJson(narudzbaLista) + "\n";
        } else {
          return "ERROR 43 - Ne postoji otvorena narudžba za korisnika/kupca\n";
        }
      }
    } else {
      return ("ERROR 40 - Format komande nije ispravan\n");
    }
  }

  private String obradiSpava(String komanda) {
    var poklapanje = this.predlozakSpava.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      var kodZaAdmin = this.konfig.dajPostavku("kodZaAdmin");

      if (poklapanje.group("kodZaAdminPartnera").equals(kodZaAdmin)) {
        var spavanje = Integer.parseInt(poklapanje.group("milisek"));
        try {
          Thread.sleep(spavanje);
          return ("OK\n");
        } catch (InterruptedException e) {
          return ("ERROR 63 – Prekid spavanja dretve\n");
        }
      } else {
        return ("ERROR 61 - Pogrešan kodZaAdminPartnera");
      }
    } else {
      return ("ERROR 60 - Format komande nije ispravan\n");
    }
  }

  private String obradiStart(String komanda) {
    var poklapanje = this.predlozakStart.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      var kodZaAdmin = this.konfig.dajPostavku("kodZaAdmin");

      if (poklapanje.group("kodZaAdminPartnera").equals(kodZaAdmin)) {
        if (this.pauzaPosluziteljKupci.get()) {
          this.pauzaPosluziteljKupci.set(false);
          return ("OK\n");
        } else {
          return ("ERROR 62 - Pogrešna promjena pauze ili starta\n");
        }
      } else {
        return ("ERROR 61 - Pogrešan kodZaAdminPartnera");
      }

    } else {
      return ("ERROR 60 - Format komande nije ispravan\n");
    }
  }

  private String obradiPauza(String komanda) {
    var poklapanje = this.predlozakPauza.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      var kodZaAdmin = this.konfig.dajPostavku("kodZaAdmin");

      if (poklapanje.group("kodZaAdminPartnera").equals(kodZaAdmin)) {
        if (this.pauzaPosluziteljKupci.get()) {
          return ("ERROR 62 - Pogrešna promjena pauze ili starta\n");
        } else {
          this.pauzaPosluziteljKupci.set(true);
          return ("OK\n");
        }
      } else {
        return ("ERROR 61 - Pogrešan kodZaAdminPartnera");
      }

    } else {
      return ("ERROR 60 - Format komande nije ispravan\n");
    }
  }

  private String obradiStatus(String komanda) {
    var poklapanje = this.predlozakStatus.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      var kodZaAdmin = this.konfig.dajPostavku("kodZaAdmin");

      if (poklapanje.group("kodZaAdminPartnera").equals(kodZaAdmin)) {
        if (this.pauzaPosluziteljKupci.get()) {
          return ("OK 0\n");
        } else {
          return ("OK 1\n");
        }
      } else {
        return ("ERROR 61 - Pogrešan kodZaAdminPartnera");
      }

    } else {
      return ("ERROR 60 - Format komande nije ispravan\n");
    }
  }

  private String obradiOsvjezi(String komanda) {
    // TODO
    var poklapanje = this.predlozakOsvjezi.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      var kodZaAdmin = this.konfig.dajPostavku("kodZaAdmin");

      if (poklapanje.group("kodZaAdminPartnera").equals(kodZaAdmin)) {
        if (dohvatiPodatke()) {
          return "OK\n";
        } else {
          return ("ERROR 69 - Nešto drugo nije u redu");
        }
      } else {
        return ("ERROR 61 - Pogrešan kodZaAdminPartnera");
      }

    } else {
      return ("ERROR 60 - Format komande nije ispravan\n");
    }
  }

  private String obradiKrajKodZaKraj(String komanda) {
    var poklapanje = this.predlozakKrajKod.matcher(komanda);
    var status = poklapanje.matches();
    var kodZaKraj = this.konfig.dajPostavku("kodZaKraj");

    if (status) {
      if (poklapanje.group("kodZaKraj").equals(kodZaKraj)) {
        this.kraj.set(true);
        return "OK\n";
      } else {
        return ("ERROR 60 - Nije ispravan kod za kraj\n");
      }
    } else {
      return ("ERROR 60 - Format komande nije ispravan\n");
    }
  }

  public String obradiJelovnik(String komanda) {
    var poklapanje = this.predlozakJelovnik.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.pauzaPosluziteljKupci.get()) {
        return "ERROR 48 - Poslužitelj za prijem zahtjeva kupaca u pauzi\n";
      } else {
        Gson gson = new Gson();
        List<Jelovnik> jelovnikLista = new ArrayList<>(this.jelovnici.values());
        return "OK\n" + gson.toJson(jelovnikLista) + "\n";
      }
    } else {
      return ("ERROR 40 - Format komande nije ispravan\n");
    }
  };

  public String obradiKartaPica(String komanda) {
    var poklapanje = this.predlozakKartaPica.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.pauzaPosluziteljKupci.get()) {
        return "ERROR 48 - Poslužitelj za prijem zahtjeva kupaca u pauzi\n";
      } else {
        Gson gson = new Gson();
        List<KartaPica> kartaPicaLista = new ArrayList<>(this.kartaPica.values());
        return "OK\n" + gson.toJson(kartaPicaLista) + "\n";
      }
    } else {
      return ("ERROR 40 - Format komande nije ispravan\n");
    }
  };

  public String obradiNarudzba(String komanda) {
    var poklapanje = this.predlozakNarudzba.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.pauzaPosluziteljKupci.get()) {
        return "ERROR 48 - Poslužitelj za prijem zahtjeva kupaca u pauzi\n";
      } else {
        var korisnik = poklapanje.group("korisnik");

        if (this.otvoreneNarudzbe.containsKey(korisnik)) {
          return "ERROR 44 - Već postoji otvorena narudžba za korisnika/kupcan";
        } else {
          this.otvoreneNarudzbe.put(korisnik, new ArrayList<Narudzba>());
          return "OK\n";
        }
      }
    } else {
      return ("ERROR 40 - Format komande nije ispravan\n");
    }
  };

  public String obradiJelo(String komanda) {
    var poklapanje = this.predlozakJelo.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.pauzaPosluziteljKupci.get()) {
        return "ERROR 48 - Poslužitelj za prijem zahtjeva kupaca u pauzi\n";
      } else {
        var korisnik = poklapanje.group("korisnik");

        if (this.otvoreneNarudzbe.containsKey(korisnik)) {
          var idJela = poklapanje.group("idJela");
          if (this.jelovnici.containsKey(idJela)) {
            var kolicina = Float.parseFloat(poklapanje.group("kolicina"));
            var cijena = this.jelovnici.get(idJela).cijena();
            Narudzba novaNarudzba =
                new Narudzba(korisnik, idJela, true, kolicina, cijena, System.currentTimeMillis());
            this.otvoreneNarudzbe.get(korisnik).add(novaNarudzba);

            return "OK\n";
          } else {
            return "ERROR 41 - Ne postoji jelo s id u kolekciji jelovnika kod partnera\n";
          }
        } else {
          return "ERROR 43 - Ne postoji otvorena narudžba za korisnika/kupca\n";
        }
      }
    } else {
      return ("ERROR 40 - Format komande nije ispravan\n");
    }
  };

  public String obradiPice(String komanda) {
    var poklapanje = this.predlozakPice.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.pauzaPosluziteljKupci.get()) {
        return "ERROR 48 - Poslužitelj za prijem zahtjeva kupaca u pauzi\n";
      } else {
        var korisnik = poklapanje.group("korisnik");

        if (this.otvoreneNarudzbe.containsKey(korisnik)) {
          var idPica = poklapanje.group("idPica");
          if (this.kartaPica.containsKey(idPica)) {
            var kolicina = Float.parseFloat(poklapanje.group("kolicina"));
            var cijena = this.kartaPica.get(idPica).cijena();
            Narudzba novaNarudzba =
                new Narudzba(korisnik, idPica, false, kolicina, cijena, System.currentTimeMillis());
            this.otvoreneNarudzbe.get(korisnik).add(novaNarudzba);

            return "OK\n";
          } else {
            return "ERROR 42 - Ne postoji piće s id u kolekciji karte pića kod partnera\n";
          }
        } else {
          return "ERROR 43 - Ne postoji otvorena narudžba za korisnika/kupca\n";
        }
      }
    } else {
      return ("ERROR 40 - Format komande nije ispravan\n");
    }
  };

  public String obradiRacun(String komanda) {
    var poklapanje = this.predlozakRacun.matcher(komanda);
    var status = poklapanje.matches();

    if (status) {
      if (this.pauzaPosluziteljKupci.get()) {
        return "ERROR 48 - Poslužitelj za prijem zahtjeva kupaca u pauzi\n";
      } else {
        var korisnik = poklapanje.group("korisnik");

        if (this.otvoreneNarudzbe.containsKey(korisnik)) {
          List<Narudzba> novaNarudzba = this.otvoreneNarudzbe.get(korisnik);
          this.placeneNarudzbe.add(novaNarudzba);
          this.otvoreneNarudzbe.remove(korisnik);

          provjeraObracun();

          return "OK\n";

        } else {
          return "ERROR 43 - Ne postoji otvorena narudžba za korisnika/kupca\n";
        }
      }
    } else {
      return ("ERROR 40 - Format komande nije ispravan\n");
    }
  };

  public String provjeraObracun() {
    if (this.placeneNarudzbe.size() % this.kvotaNarudzbi == 0) {
      try {
        Map<String, Float> mapa = new ConcurrentHashMap<>();
        this.placeneNarudzbe.forEach(narudzba -> {
          narudzba.forEach(stavka -> {
            mapa.merge(stavka.id(), stavka.kolicina(), Float::sum);
          });
        });
        mapa.forEach((id, kolicina) -> {
          var idPartnera = Integer.parseInt(this.konfig.dajPostavku("id").trim());
          var jelo = this.jelovnici.containsKey(id);
          float cijena = 0;
          if (jelo) {
            cijena = this.jelovnici.get(id).cijena();
          } else {
            cijena = this.kartaPica.get(id).cijena();
          }
          Obracun noviObracun =
              new Obracun(idPartnera, id, jelo, kolicina, cijena, System.currentTimeMillis());
          this.obracun.add(noviObracun);
        });
      } catch (Exception e) {
        return "ERROR 49 - Nešto drugo nije u redu.\n";
      }

      if (posaljiObracun().equals("OK")) {
        this.placeneNarudzbe.clear();
        return "OK\n";
      } else {
        return "ERROR 45 - Neuspješno slanje obračuna\n";
      }
    } else {
      return "OK\n";
    }
  }

  private String posaljiObracun() {
    var id = this.konfig.dajPostavku("id");
    var sigurnosniKod = this.konfig.dajPostavku("sigKod");
    var adresa = this.konfig.dajPostavku("adresa");
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataRad"));

    try {
      var mreznaUticnica = new Socket(adresa, mreznaVrata);
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));

      Gson gson = new Gson();
      List<Obracun> obracunLista = new ArrayList<>(this.obracun);

      String komanda =
          "OBRACUN " + id + " " + sigurnosniKod + "\n" + gson.toJson(obracunLista) + "\n";
      out.write(komanda);
      out.flush();
      mreznaUticnica.shutdownOutput();
      var linija = in.readLine();
      mreznaUticnica.shutdownInput();
      mreznaUticnica.close();
      return linija;
    } catch (IOException e) {
    }
    return "ERROR 49 - Nešto drugo nije u redu\n";
  }


  private boolean dohvatiPodatke() {
    var ucitanJelovnik = false;
    var ucitanaKartaPica = false;

    var id = this.konfig.dajPostavku("id");
    var sigurnosniKod = this.konfig.dajPostavku("sigKod");
    var adresa = this.konfig.dajPostavku("adresa");
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataRad"));

    try {
      var mreznaUticnica = new Socket(adresa, mreznaVrata);
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));

      out.write("JELOVNIK " + id + " " + sigurnosniKod + "\n");
      out.flush();

      var linija = in.readLine();
      if (linija.equals("OK")) {
        var jelovnik = in.readLine();
        dohvatiJelovnik(jelovnik);
        ucitanJelovnik = true;
      }

      mreznaUticnica.shutdownOutput();
      mreznaUticnica.shutdownInput();
      mreznaUticnica.close();


    } catch (IOException e) {
    }

    try {
      var mreznaUticnica = new Socket(adresa, mreznaVrata);
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));

      out.write("KARTAPIĆA " + id + " " + sigurnosniKod + "\n");
      out.flush();

      var linija = in.readLine();
      if (linija.equals("OK")) {
        var kartaPica = in.readLine();
        dohvatiKartuPica(kartaPica);
        ucitanaKartaPica = true;
      }

      mreznaUticnica.shutdownOutput();
      mreznaUticnica.shutdownInput();
      mreznaUticnica.close();


    } catch (IOException e) {
    }



    return (ucitanJelovnik && ucitanaKartaPica);
  }

  private void dohvatiJelovnik(String jelovnik) {
    Gson gson = new Gson();
    var jelovnikNiz = gson.fromJson(jelovnik, Jelovnik[].class);
    var jelovnikTok = Arrays.stream(jelovnikNiz);
    jelovnikTok.forEach(jelo -> this.jelovnici.put(jelo.id(), jelo));
  };

  private void dohvatiKartuPica(String kartaPica) {
    Gson gson = new Gson();
    var kartaPicaNiz = gson.fromJson(kartaPica, KartaPica[].class);
    var kartaPicaTok = Arrays.stream(kartaPicaNiz);
    kartaPicaTok.forEach(pice -> this.kartaPica.put(pice.id(), pice));
  };

  private void posaljiKraj() {
    var kodZaKraj = this.konfig.dajPostavku("kodZaKraj");
    var adresa = this.konfig.dajPostavku("adresa");
    var mreznaVrata = Integer.parseInt(this.konfig.dajPostavku("mreznaVrataKraj"));

    try {
      var mreznaUticnica = new Socket(adresa, mreznaVrata);
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));
      out.write("KRAJ " + kodZaKraj + "\n");
      out.flush();
      mreznaUticnica.shutdownOutput();
      var linija = in.readLine();
      mreznaUticnica.shutdownInput();
      if (linija.equals("OK")) {
        System.out.println("Uspješan kraj poslužitelja.");
      }
      mreznaUticnica.close();
    } catch (IOException e) {
    }
  }


  /**
   * Ucitaj konfiguraciju.
   *
   * @param nazivDatoteke naziv datoteke
   * @return true, ako je uspješno učitavanje konfiguracije
   */
  private boolean ucitajKonfiguraciju(String nazivDatoteke) {
    try {
      this.konfig = KonfiguracijaApstraktna.preuzmiKonfiguraciju(nazivDatoteke);
      return true;
    } catch (NeispravnaKonfiguracija ex) {

    }
    return false;
  }
}
