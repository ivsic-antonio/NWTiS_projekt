package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import edu.unizg.foi.nwtis.konfiguracije.Konfiguracija;
import edu.unizg.foi.nwtis.konfiguracije.KonfiguracijaApstraktna;
import edu.unizg.foi.nwtis.konfiguracije.NeispravnaKonfiguracija;

public class KorisnikKupac {

  protected Konfiguracija konfig;
  protected Konfiguracija podaci;

  public static void main(String[] args) {
    if (args.length != 2) {
      return;
    }

    var program = new KorisnikKupac();

    if (!program.ucitajKonfiguraciju(args[0])) {
      return;
    }

    program.posaljiKomande(args[1]);



  }

  public void posaljiKomande(String datoteka) {
    var idPartnera = this.konfig.dajPostavku("partner");
    var mreznaVrata = 0;
    var adresa = "";
    var korisnik = "";
    var spavanje = 0;
    var komanda = "";


    try (BufferedReader br = new BufferedReader(new FileReader(datoteka))) {
      String linija;
      while ((linija = br.readLine()) != null) {
        String[] stupci = linija.split(";");
        korisnik = stupci[0];
        adresa = stupci[1];
        mreznaVrata = Integer.parseInt(stupci[2]);
        spavanje = Integer.parseInt(stupci[3]);
        komanda = stupci[4];


        try {
          var mreznaUticnica = new Socket(adresa, mreznaVrata);
          BufferedReader in =
              new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
          PrintWriter out =
              new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));

          var komandaZaSlanje = komanda + "\n";

          out.write(komandaZaSlanje);
          out.flush();
          var odgovor = in.readLine();
          mreznaUticnica.shutdownInput();
          mreznaUticnica.close();

          try {
            Thread.sleep(spavanje);
          } catch (InterruptedException e) {
          }
        } catch (IOException e) {
        }
      }

      return;
    } catch (IOException e) {
    }
  }


  public boolean ucitajKonfiguraciju(String nazivDatoteke) {
    try {
      this.konfig = KonfiguracijaApstraktna.preuzmiKonfiguraciju(nazivDatoteke);
      return true;
    } catch (NeispravnaKonfiguracija ex) {

    }
    return false;
  }
}


