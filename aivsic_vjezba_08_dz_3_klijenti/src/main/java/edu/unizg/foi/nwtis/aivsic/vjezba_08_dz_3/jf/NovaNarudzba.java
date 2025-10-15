package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.jf;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.Narudzba;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Named("novaNarudzba")
public class NovaNarudzba {

  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijentPartner;

  @Inject
  PrijavaKorisnika prijavaKorisnika;

  private Narudzba narudzba;
  private String narudzbaId;
  private String porukaNarudzba;

  public String novaNarudzba() {
    String korisnik = prijavaKorisnika.getKorisnickoIme();
    String lozinka = prijavaKorisnika.getLozinka();
    Response odgovor = klijentPartner.postNarudzba("test", korisnik, lozinka);
    if (odgovor.getStatus() == 200 || odgovor.getStatus() == 201) {
      narudzba = klijentPartner.getNarudzba(korisnik, lozinka).readEntity(Narudzba.class);
      narudzbaId = narudzba != null ? narudzba.id() : null;
      porukaNarudzba = "Narudžba kreirana!";
      return null;
    }
    porukaNarudzba = "Greška pri kreiranju narudžbe!";
    return null;
  }

  public String naruciJelo(int jeloId, int kolicina) {
    String korisnik = prijavaKorisnika.getKorisnickoIme();
    String lozinka = prijavaKorisnika.getLozinka();
    Response odgovor = klijentPartner.postJelo(narudzbaId, jeloId, kolicina, korisnik, lozinka);
    return (odgovor.getStatus() == 200 || odgovor.getStatus() == 201) ? null : "greska";
  }

  public String naruciPice(int piceId, int kolicina) {
    String korisnik = prijavaKorisnika.getKorisnickoIme();
    String lozinka = prijavaKorisnika.getLozinka();
    Response odgovor = klijentPartner.postPice(narudzbaId, piceId, kolicina, korisnik, lozinka);
    return (odgovor.getStatus() == 200 || odgovor.getStatus() == 201) ? null : "greska";
  }

  public String platiNarudzbu() {
    String korisnik = prijavaKorisnika.getKorisnickoIme();
    String lozinka = prijavaKorisnika.getLozinka();
    Response odgovor = klijentPartner.postRacun(narudzbaId, korisnik, lozinka);
    return (odgovor.getStatus() == 200 || odgovor.getStatus() == 201) ? "placeno" : "greska";
  }

  public void dopuniNarudzbu() {
    String korisnik = prijavaKorisnika.getKorisnickoIme();
    String lozinka = prijavaKorisnika.getLozinka();
    narudzba = klijentPartner.getNarudzba(korisnik, lozinka).readEntity(Narudzba.class);
    narudzbaId = narudzba != null ? narudzba.id() : null;
  }

  public Narudzba getNarudzba() {
    return narudzba;
  }

  public String getNarudzbaId() {
    return narudzbaId;
  }

  public String getPorukaNarudzba() {
    return porukaNarudzba;
  }
}
