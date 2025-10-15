package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.jf;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Named("detaljiKorisnika")
public class DetaljiKorisnika {

  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijentPartner;

  private Korisnik korisnikDetalji;
  private int korisnikId;

  public void dohvatiDetalje() {
    Response odgovor = klijentPartner.getKorisnik(korisnikId);
    if (odgovor.getStatus() == 200) {
      korisnikDetalji = odgovor.readEntity(Korisnik.class);
    } else {
      korisnikDetalji = null;
    }
  }

  public Korisnik getKorisnikDetalji() {
    return korisnikDetalji;
  }

  public int getKorisnikId() {
    return korisnikId;
  }

  public void setKorisnikId(int korisnikId) {
    this.korisnikId = korisnikId;
  }

}
