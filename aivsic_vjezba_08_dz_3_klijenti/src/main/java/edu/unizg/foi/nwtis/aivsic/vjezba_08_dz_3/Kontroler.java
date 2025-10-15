/*
 * To change this license header, choose License Headers in Project Properties. To change this
 * template file, choose Tools | Templates and open the template in the editor.
 */
package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3;

import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import edu.unizg.foi.nwtis.podaci.Obracun;
import edu.unizg.foi.nwtis.podaci.Partner;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.mvc.Controller;
import jakarta.mvc.Models;
import jakarta.mvc.View;
import jakarta.mvc.binding.BindingResult;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;

/**
 *
 * @author NWTiS
 */
@Controller
@Path("tvrtka")
@RequestScoped
public class Kontroler {

  @Inject
  private Models model;

  @Inject
  private BindingResult bindingResult;

  @Inject
  @RestClient
  ServisTvrtkaKlijent servisTvrtka;

  // ----- JAVNI DIO -----

  @GET
  @Path("pocetak")
  @View("index.jsp")
  public void pocetak() {}

  @GET
  @Path("provjera")
  @View("provjera.jsp")
  public void provjeraPosluzitelja() {
    int status = this.servisTvrtka.headPosluzitelj().getStatus();
    this.model.put("status", status == 200 ? "RADI" : "NE RADI");
  }

  @GET
  @Path("partneri")
  @View("partneri.jsp")
  public void partneri() {
    var odgovor = this.servisTvrtka.getPartneri();
    var status = odgovor.getStatus();
    if (status == 200) {
      var partneri = odgovor.readEntity(new GenericType<List<Partner>>() {});
      this.model.put("status", status);
      this.model.put("partneri", partneri);
    }
  }

  @GET
  @Path("partner/{id}")
  @View("partner.jsp")
  public void partnerDetalji(@PathParam("id") int id) {
    var odgovor = this.servisTvrtka.getPartner(id);
    var status = odgovor.getStatus();
    if (status == 200) {
      Partner partner = odgovor.readEntity(Partner.class);
      this.model.put("partner", partner);
    }
  }


  // ----- PRIVATNI DIO -----

  @GET
  @Path("privatno/obracuni")
  @View("obracuni.jsp")
  public void pregledObracuna(@QueryParam("od") String od, @QueryParam("do") String doV,
      @QueryParam("tip") String tip, @QueryParam("partnerId") String partnerId) {

    Response odgovor;

    if (partnerId != null && !partnerId.isBlank()) {
      try {
        int id = Integer.parseInt(partnerId);
        odgovor = this.servisTvrtka.getObracuniPartner(id, od, doV);
      } catch (NumberFormatException e) {
        if ("jelo".equals(tip)) {
          odgovor = this.servisTvrtka.getObracuniJelo(od, doV);
        } else if ("piće".equals(tip)) {
          odgovor = this.servisTvrtka.getObracuniPice(od, doV);
        } else {
          odgovor = this.servisTvrtka.getObracuni(od, doV);
        }
      }
    } else {
      if ("jelo".equals(tip)) {
        odgovor = this.servisTvrtka.getObracuniJelo(od, doV);
      } else if ("piće".equals(tip)) {
        odgovor = this.servisTvrtka.getObracuniPice(od, doV);
      } else {
        odgovor = this.servisTvrtka.getObracuni(od, doV);
      }
    }

    var status = odgovor.getStatus();
    if (status == 200) {
      List<Obracun> obracuni = odgovor.readEntity(new GenericType<List<Obracun>>() {});
      this.model.put("obracuni", obracuni);
    }

    var partneri = this.servisTvrtka.getPartneri();
    var partneriList = partneri.readEntity(new GenericType<List<Partner>>() {});
    this.model.put("partneri", partneriList);
  }



  // ----- ADMINISTRACIJSKI DIO -----

  @GET
  @Path("admin/dodajPartneraForm")
  @View("dodajPartnera.jsp")
  public void prikaziFormu() {}

  @POST
  @Path("admin/dodajPartnera")
  @View("odgovorDodajPartnera.jsp")
  public void dodajPartnera(@FormParam("id") int id, @FormParam("naziv") String naziv,
      @FormParam("vrstaKuhinje") String vrstaKuhinje, @FormParam("adresa") String adresa,
      @FormParam("mreznaVrata") int mreznaVrata, @FormParam("mreznaVrataKraj") int mreznaVrataKraj,
      @FormParam("gpsSirina") float gpsSirina, @FormParam("gpsDuzina") float gpsDuzina,
      @FormParam("sigurnosniKod") String sigurnosniKod, @FormParam("adminKod") String adminKod) {

    Partner noviPartner = new Partner(id, naziv, vrstaKuhinje, adresa, mreznaVrata, mreznaVrataKraj,
        gpsSirina, gpsDuzina, sigurnosniKod, adminKod);
    var odgovor = this.servisTvrtka.postPartner(noviPartner);
    var status = odgovor.getStatus();

    if (status == 201) {
      this.model.put("poruka", "Partner uspješno dodan!");
    } else {
      this.model.put("poruka", "Greška pri dodavanju partnera!");
    }
  }

  @GET
  @Path("admin/spavaForm")
  @View("spavaForm.jsp")
  public void prikaziSpavaFormu() {}


  @GET
  @Path("admin/spavaOdgovor")
  @View("spavaOdgovor.jsp")
  public void formaSpava(@QueryParam("vrijeme") Integer vrijeme) {
    if (vrijeme != null) {
      var odgovor = this.servisTvrtka.spava(vrijeme);
      this.model.put("status", odgovor.getStatus());
      this.model.put("vrijeme", vrijeme);
    }
  }

  @GET
  @Path("admin/nadzornaKonzolaTvrtka")
  @View("nadzornaKonzolaTvrtka.jsp")
  public void nadzornaKonzolaTvrtka() {
    dohvatiStatuse();
  }


  @GET
  @Path("admin/status/{id}")
  @View("nadzornaKonzolaTvrtka.jsp")
  public void statusDio(@PathParam("id") int id) {
    int status = this.servisTvrtka.headPosluziteljStatus(id).getStatus();
    this.model.put("statusOperacije", status);
  }

  @GET
  @Path("admin/pauza/{id}")
  @View("nadzornaKonzolaTvrtka.jsp")
  public void pauzaDio(@PathParam("id") int id) {
    int status = this.servisTvrtka.headPosluziteljPauza(id).getStatus();
    dohvatiStatuse();
  }

  @GET
  @Path("admin/start/{id}")
  @View("nadzornaKonzolaTvrtka.jsp")
  public void startDio(@PathParam("id") int id) {
    int status = this.servisTvrtka.headPosluziteljStart(id).getStatus();
    dohvatiStatuse();
  }

  @GET
  @Path("admin/kraj")
  @View("nadzornaKonzolaTvrtka.jsp")
  public void kraj() {
    int status = this.servisTvrtka.headPosluziteljKraj().getStatus();
    dohvatiStatuse();
  }

  private void dohvatiStatuse() {
    int statusT = servisTvrtka.headPosluzitelj().getStatus();
    int statusT1 = servisTvrtka.headPosluziteljStatus(1).getStatus();
    int statusT2 = servisTvrtka.headPosluziteljStatus(2).getStatus();

    model.put("statusT", statusT == 200 ? "RADI" : "NE RADI");
    model.put("statusT1", statusT1 == 200 ? "RADI" : "NE RADI");
    model.put("statusT2", statusT2 == 200 ? "RADI" : "NE RADI");
  }



}
