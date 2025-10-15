package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.jf;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.ServisPartnerKlijent;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Named("spavanje")
public class Spavanje {

  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijentPartner;

  private int vrijeme;
  private String poruka;

  public String aktivirajSpavanje() {
    Response odgovor = klijentPartner.getSpava(vrijeme);
    if (odgovor.getStatus() == 200) {
      poruka = "Spavanje aktivirano na " + vrijeme + " ms.";
      return "uspjeh";
    } else {
      poruka = "Greška pri aktiviranju spavanja.";
      return null;
    }
  }

  public int getVrijeme() {
    return vrijeme;
  }

  public void setVrijeme(int vrijeme) {
    this.vrijeme = vrijeme;
  }

  public String getPoruka() {
    return poruka;
  }

}
