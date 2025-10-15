package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.jf;

import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.ServisPartnerKlijent;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Named("provjeraStatusa")
public class ProvjeraRadaPosluzitelja {
  @Inject
  RestConfiguration restConfiguration;

  @Inject
  @RestClient
  private ServisPartnerKlijent klijentPartner;

  public boolean provjeraPosluzitelja() {
    Response odgovor = klijentPartner.headPosluzitelj();
    if (odgovor.getStatus() == 200) {
      return true;
    } else {
      return false;
    }
  }

}
