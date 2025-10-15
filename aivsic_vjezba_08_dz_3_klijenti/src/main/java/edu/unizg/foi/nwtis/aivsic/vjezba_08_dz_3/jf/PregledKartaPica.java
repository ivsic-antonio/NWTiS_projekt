package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.jf;

import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.ServisPartnerKlijent;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.GenericType;

@RequestScoped
@Named("pregledKartaPica")
public class PregledKartaPica {

  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijentPartner;

  @Inject
  PrijavaKorisnika prijavaKorisnika;

  private List<KartaPica> kartaPica = Collections.emptyList();


  @PostConstruct
  public void init() {
    String korisnik = prijavaKorisnika.getKorisnickoIme();
    String lozinka = prijavaKorisnika.getLozinka();
    kartaPica = klijentPartner.getKartaPica(korisnik, lozinka)
        .readEntity(new GenericType<List<KartaPica>>() {});

  }

  public List<KartaPica> getKartaPica() {
    return kartaPica;
  }

}
