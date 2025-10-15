package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.jf;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.ServisPartnerKlijent;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Named("upravljanjeServerom")
public class UpravljanjeServerom {

  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijentPartner;

  private String statusPoruka;


  public String provjeriStatusDijela(int dioId) {
    Response odgovor = klijentPartner.headStatus(dioId);
    if (odgovor.getStatus() == 200) {
      statusPoruka = "Dio " + dioId + " radi.";
      return "radi";
    } else {
      statusPoruka = "Dio " + dioId + " ne radi.";
      return "ne radi";
    }
  }

  public boolean aktivirajPauzu(int dioId) {
    Response odgovor = klijentPartner.headPauza(dioId);
    return odgovor.getStatus() == 200;
  }

  public boolean aktivirajStart(int dioId) {
    Response odgovor = klijentPartner.headStart(dioId);
    return odgovor.getStatus() == 200;
  }

  public boolean krajRada() {
    Response odgovor = klijentPartner.headKraj();
    return odgovor.getStatus() == 200;
  }

  public String getStatusPoruka() {
    return statusPoruka;
  }

}
