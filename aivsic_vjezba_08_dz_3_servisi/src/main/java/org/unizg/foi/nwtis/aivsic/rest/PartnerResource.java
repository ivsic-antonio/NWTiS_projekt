package org.unizg.foi.nwtis.aivsic.rest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.metrics.annotation.Counted;
import org.eclipse.microprofile.metrics.annotation.Timed;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import com.google.gson.Gson;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.dao.KorisnikDAO;
import edu.unizg.foi.nwtis.podaci.Jelovnik;
import edu.unizg.foi.nwtis.podaci.KartaPica;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import edu.unizg.foi.nwtis.podaci.Narudzba;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("api/partner")
public class PartnerResource {

  @Inject
  @ConfigProperty(name = "adresaPartner")
  private String adresaPartner;
  @Inject
  @ConfigProperty(name = "mreznaVrataKrajPartner")
  private String mreznaVrataKrajPartner;
  @Inject
  @ConfigProperty(name = "mreznaVrataRadPartner")
  private String mreznaVrataRadPartner;
  @Inject
  @ConfigProperty(name = "mreznaVrataRad")
  private String mreznaVrataRad;
  @Inject
  @ConfigProperty(name = "kodZaAdminPartnera")
  private String kodZaAdminPartnera;
  @Inject
  @ConfigProperty(name = "kodZaKraj")
  private String kodZaKraj;

  @Inject
  RestConfiguration restConfiguration;

  @HEAD
  @Operation(summary = "Provjera statusa poslužitelja Partner")
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "Uspješna operacija"),
      @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_", description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_headPosluzitelj", description = "Vrijeme trajanja metode")
  public Response headPosluzitelj() {
    var status = posaljiKomandu("KRAJ xxx", this.mreznaVrataKrajPartner);
    if (status != null) {
      return Response.status(Response.Status.OK).build();
    } else {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Path("status/{id}")
  @HEAD
  @Operation(summary = "Provjera statusa dijela poslužitelja Partner")
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "Uspješna operacija"),
      @APIResponse(responseCode = "204", description = "Pogrešna operacija")})
  @Counted(name = "brojZahtjeva_eadPosluziteljStatus",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_eadPosluziteljStatus", description = "Vrijeme trajanja metode")
  public Response headPosluziteljStatus(@PathParam("id") int id) {
    var status =
        posaljiKomandu("STATUS " + this.kodZaAdminPartnera + " " + id, this.mreznaVrataKrajPartner);
    if (status == null) {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
    if (status.equals("OK 1")) {
      return Response.status(Response.Status.OK).build();
    } else {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
  }

  @Path("pauza/{id}")
  @HEAD
  @Operation(summary = "Postavljanje dijela poslužitelja Partner u pauzu")
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "Uspješna operacija"),
      @APIResponse(responseCode = "204", description = "Pogrešna operacija")})
  @Counted(name = "brojZahtjeva_headPosluziteljPauza",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_headPosluziteljPauza", description = "Vrijeme trajanja metode")
  public Response headPosluziteljPauza(@PathParam("id") int id) {
    var status =
        posaljiKomandu("PAUZA " + this.kodZaAdminPartnera + " " + id, this.mreznaVrataKrajPartner);
    if (status == null) {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
    if (status.equals("OK")) {
      return Response.status(Response.Status.OK).build();
    } else {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
  }

  @Path("start/{id}")
  @HEAD
  @Operation(summary = "Postavljanje dijela poslužitelja Partner u rad")
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "Uspješna operacija"),
      @APIResponse(responseCode = "204", description = "Pogrešna operacija")})
  @Counted(name = "brojZahtjeva_headPosluziteljStart",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_headPosluziteljStart", description = "Vrijeme trajanja metode")
  public Response headPosluziteljStart(@PathParam("id") int id) {
    var status =
        posaljiKomandu("START " + this.kodZaAdminPartnera + " " + id, this.mreznaVrataKrajPartner);
    if (status == null) {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
    if (status.equals("OK")) {
      return Response.status(Response.Status.OK).build();
    } else {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
  }

  @Path("kraj")
  @HEAD
  @Operation(summary = "Zaustavljanje poslužitelja Partner")
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "Uspješna operacija"),
      @APIResponse(responseCode = "204", description = "Pogrešna operacija")})
  @Counted(name = "brojZahtjeva_headPosluziteljKraj",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_headPosluziteljKraj", description = "Vrijeme trajanja metode")
  public Response headPosluziteljKraj() {
    var status = posaljiKomandu("KRAJ " + this.kodZaKraj, this.mreznaVrataKrajPartner);
    if (status == null) {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
    if (status.equals("OK")) {
      return Response.status(Response.Status.OK).build();
    } else {
      return Response.status(Response.Status.NO_CONTENT).build();
    }
  }

  @Path("jelovnik")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  @Operation(summary = "Dohvat svih jelovnika")
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "Uspješna operacija"),
      @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_getJelovnici",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_getJelovnici", description = "Vrijeme trajanja metode")

  public Response getJelovnik(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var korisnikBaza = korisnikDAO.dohvati(korisnik, lozinka, true);
      if (korisnikBaza == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      } else {
        var komanda = "JELOVNIK " + korisnikBaza.korisnik();
        var json = posaljiKomanduJSONOdgovor(komanda, this.mreznaVrataRadPartner);
        if (json != null) {
          Gson gson = new Gson();
          var jelovnikNiz = gson.fromJson(json, Jelovnik[].class);
          return Response.ok(jelovnikNiz).status(Response.Status.OK).build();
        } else {
          return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Path("kartapica")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  @Operation(summary = "Dohvat karte pića")
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "Uspješna operacija"),
      @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_getKartaPica",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_getKartaPica", description = "Vrijeme trajanja metode")



  public Response getKartaPica(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var korisnikBaza = korisnikDAO.dohvati(korisnik, lozinka, true);
      if (korisnikBaza == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      } else {
        var komanda = "KARTAPIĆA " + korisnikBaza.korisnik();
        var json = posaljiKomanduJSONOdgovor(komanda, this.mreznaVrataRadPartner);
        if (json != null) {
          Gson gson = new Gson();
          var kartaPicaNiz = gson.fromJson(json, KartaPica[].class);
          return Response.ok(kartaPicaNiz).status(Response.Status.OK).build();
        } else {
          return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Path("narudzba")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  @Operation(summary = "")
  @APIResponses(
      value = {@APIResponse(responseCode = "201", description = "Uspješna kreiran resurs"),
          @APIResponse(responseCode = "409", description = "Već postoji resurs ili druga pogreška"),
          @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_postObracun",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_postObracun", description = "Vrijeme trajanja metode")

  public Response getNarudzba(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var korisnikBaza = korisnikDAO.dohvati(korisnik, lozinka, true);
      if (korisnikBaza == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      } else {
        var komanda = "STANJE " + korisnikBaza.korisnik();
        var json = posaljiKomanduJSONOdgovor(komanda, this.mreznaVrataRadPartner);
        if (json != null) {
          Gson gson = new Gson();
          var narudzbaNiz = gson.fromJson(json, Narudzba[].class);
          return Response.ok(narudzbaNiz).status(Response.Status.OK).build();
        } else {
          return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Path("narudzba")
  @POST
  @Produces({MediaType.APPLICATION_JSON})
  @Operation(summary = "")
  @APIResponses(
      value = {@APIResponse(responseCode = "201", description = "Uspješna kreiran resurs"),
          @APIResponse(responseCode = "409", description = "Već postoji resurs ili druga pogreška"),
          @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_postObracun",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_postObracun", description = "Vrijeme trajanja metode")

  public Response postNarudzba(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var korisnikBaza = korisnikDAO.dohvati(korisnik, lozinka, true);
      if (korisnikBaza == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      } else {
        var komanda = "NARUDŽBA " + korisnikBaza.korisnik();
        var status = posaljiKomandu(komanda, this.mreznaVrataRadPartner);
        if (status == null) {
          return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
        if (status.equals("OK")) {
          return Response.status(Response.Status.CREATED).build();
        } else {
          return Response.status(Response.Status.CONFLICT).build();
        }
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }


  @Path("jelo")
  @POST
  @Consumes({MediaType.APPLICATION_JSON})
  @Produces({MediaType.APPLICATION_JSON})
  @Operation(summary = "")
  @APIResponses(
      value = {@APIResponse(responseCode = "201", description = "Uspješna kreiran resurs"),
          @APIResponse(responseCode = "409", description = "Već postoji resurs ili druga pogreška"),
          @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_postObracun",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_postObracun", description = "Vrijeme trajanja metode")

  public Response postPartner(Narudzba jelo, @HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var korisnikBaza = korisnikDAO.dohvati(korisnik, lozinka, true);
      if (korisnikBaza == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      } else {
        var komanda = "JELO " + jelo.korisnik() + " " + jelo.id() + " " + jelo.kolicina();
        var status = posaljiKomandu(komanda, this.mreznaVrataRadPartner);
        if (status == null) {
          return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
        if (status.equals("OK")) {
          return Response.status(Response.Status.CREATED).build();
        } else {
          return Response.status(Response.Status.CONFLICT).build();
        }
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Path("pice")
  @POST
  @Consumes({MediaType.APPLICATION_JSON})
  @Produces({MediaType.APPLICATION_JSON})
  @Operation(summary = "")
  @APIResponses(
      value = {@APIResponse(responseCode = "201", description = "Uspješna kreiran resurs"),
          @APIResponse(responseCode = "409", description = "Već postoji resurs ili druga pogreška"),
          @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_postObracun",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_postObracun", description = "Vrijeme trajanja metode")

  public Response postPice(Narudzba pice, @HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var korisnikBaza = korisnikDAO.dohvati(korisnik, lozinka, true);
      if (korisnikBaza == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      } else {
        var komanda = "PIĆE " + pice.korisnik() + " " + pice.id() + " " + pice.kolicina();
        var status = posaljiKomandu(komanda, this.mreznaVrataRadPartner);
        if (status == null) {
          return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
        if (status.equals("OK")) {
          return Response.status(Response.Status.CREATED).build();
        } else {
          return Response.status(Response.Status.CONFLICT).build();
        }
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Path("racun")
  @POST
  @Consumes({MediaType.APPLICATION_JSON})
  @Produces({MediaType.APPLICATION_JSON})
  @Operation(summary = "")
  @APIResponses(
      value = {@APIResponse(responseCode = "201", description = "Uspješna kreiran resurs"),
          @APIResponse(responseCode = "409", description = "Već postoji resurs ili druga pogreška"),
          @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_postObracun",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_postObracun", description = "Vrijeme trajanja metode")

  public Response postPartner(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var korisnikBaza = korisnikDAO.dohvati(korisnik, lozinka, true);
      if (korisnikBaza == null) {
        return Response.status(Response.Status.UNAUTHORIZED).build();
      } else {
        var komanda = "RAČUN " + korisnikBaza.korisnik();
        var status = posaljiKomandu(komanda, this.mreznaVrataRadPartner);
        if (status == null) {
          return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
        if (status.equals("OK")) {
          return Response.status(Response.Status.CREATED).build();
        } else {
          return Response.status(Response.Status.CONFLICT).build();
        }
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Path("korisnik")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  @Operation(summary = "Dohvat svih korisnika")
  @APIResponses(value = {@APIResponse(responseCode = "200", description = "Uspješna operacija"),
      @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_getKorisnici",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_getKorisnici", description = "Vrijeme trajanja metode")

  public Response getKorisnici() {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var korisnici = korisnikDAO.dohvatiSve();
      if (korisnici != null) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }
      return Response.ok(korisnici).status(Response.Status.OK).build();
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }

  }

  public Response getKorisnik(@PathParam("id") String id) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var korisnici = korisnikDAO.dohvatiSve();
      if (korisnici != null) {
        for (Korisnik kor : korisnici) {
          if (kor.korisnik().equals(id)) {
            return Response.ok(kor).status(Response.Status.OK).build();
          }
        }
        return Response.status(Response.Status.NOT_FOUND).build();
      } else {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Path("korisnik")
  @POST
  @Consumes({MediaType.APPLICATION_JSON})
  @Produces({MediaType.APPLICATION_JSON})
  @Operation(summary = "DOdavanje novog korisnika")
  @APIResponses(
      value = {@APIResponse(responseCode = "201", description = "Uspješna kreiran resurs"),
          @APIResponse(responseCode = "409", description = "Već postoji resurs ili druga pogreška"),
          @APIResponse(responseCode = "500", description = "Interna pogreška")})
  @Counted(name = "brojZahtjeva_postKorisnik",
      description = "Koliko puta je pozvana operacija servisa")
  @Timed(name = "trajanjeMetode_postKorisnik", description = "Vrijeme trajanja metode")

  public Response postKorisnik(Korisnik korisnik) {
    try (var vezaBP = this.restConfiguration.dajVezu()) {
      var korisnikDAO = new KorisnikDAO(vezaBP);
      var status = korisnikDAO.dodaj(korisnik);
      if (status) {
        return Response.status(Response.Status.CREATED).build();
      } else {
        return Response.status(Response.Status.CONFLICT).build();
      }
    } catch (Exception e) {
      return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
    }
  }

  private String posaljiKomandu(String komanda, String mreznaVrata) {
    try {
      var mreznaUticnica = new Socket(this.adresaPartner, Integer.parseInt(mreznaVrata));
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));
      out.write(komanda + "\n");
      out.flush();
      mreznaUticnica.shutdownOutput();
      var linija = in.readLine();
      mreznaUticnica.shutdownInput();
      mreznaUticnica.close();
      return linija;
    } catch (IOException e) {
    }
    return null;
  }

  private String posaljiKomanduJSONOdgovor(String komanda, String mreznaVrata) {
    try {
      var mreznaUticnica = new Socket(this.adresaPartner, Integer.parseInt(mreznaVrata));
      BufferedReader in =
          new BufferedReader(new InputStreamReader(mreznaUticnica.getInputStream(), "utf8"));
      PrintWriter out =
          new PrintWriter(new OutputStreamWriter(mreznaUticnica.getOutputStream(), "utf8"));
      out.write(komanda + "\n");
      out.flush();
      mreznaUticnica.shutdownOutput();

      var linija = in.readLine();
      if (linija.equals("OK")) {
        var json = in.readLine();
        mreznaUticnica.shutdownInput();
        mreznaUticnica.close();
        return json;
      } else {
        mreznaUticnica.shutdownInput();
        mreznaUticnica.close();
        return null;
      }

    } catch (IOException e) {

    }
    return null;
  }
}
