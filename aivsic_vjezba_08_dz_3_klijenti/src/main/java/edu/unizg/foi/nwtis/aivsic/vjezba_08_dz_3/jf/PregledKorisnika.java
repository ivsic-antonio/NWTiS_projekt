package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.jf;

import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.GenericType;

@RequestScoped
@Named("pregledKorisnika")
public class PregledKorisnika {

  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijentPartner;

  private List<Korisnik> korisnici;

  public void pretrazi() {
    korisnici = klijentPartner.getKorisnici().readEntity(new GenericType<List<Korisnik>>() {});
  }

  public List<Korisnik> getKorisnici() {
    return korisnici;
  }
}

