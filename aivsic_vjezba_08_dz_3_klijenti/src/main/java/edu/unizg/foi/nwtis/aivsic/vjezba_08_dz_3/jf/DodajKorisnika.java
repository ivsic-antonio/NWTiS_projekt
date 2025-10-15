package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.jf;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Named("dodavanjeKorisnika")
public class DodajKorisnika {
  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijentPartner;

  private String korisnik;
  private String ime;
  private String prezime;
  private String email;
  private String lozinka;
  private String poruka;

  public String registriraj() {
    Korisnik noviKorisnik = new Korisnik(korisnik, lozinka, prezime, ime, email);
    Response odgovor = klijentPartner.postPartner(noviKorisnik);
    if (odgovor.getStatus() == 200 || odgovor.getStatus() == 201) {
      poruka = "Uspješna registracija!";
      return "login.xhtml?faces-redirect=true";
    }
    poruka = "Greška pri registraciji!";
    return null;
  }


  public String getKorisnik() {
    return korisnik;
  }

  public void setKorisnik(String korisnik) {
    this.korisnik = korisnik;
  }

  public String getIme() {
    return ime;
  }

  public void setIme(String ime) {
    this.ime = ime;
  }

  public String getPrezime() {
    return prezime;
  }

  public void setPrezime(String prezime) {
    this.prezime = prezime;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getLozinka() {
    return lozinka;
  }

  public void setLozinka(String lozinka) {
    this.lozinka = lozinka;
  }

  public String getPoruka() {
    return poruka;
  }

}
