package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import edu.unizg.foi.nwtis.podaci.Korisnik;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RegisterRestClient(configKey = "klijentPartner")
@Path("api/partner")
public interface ServisPartnerKlijent {

  // ----- JAVNI DIO -----

  @HEAD
  public Response headPosluzitelj();


  @POST
  @Path("korisnik")
  @Consumes(MediaType.APPLICATION_JSON)
  public Response postPartner(Korisnik korisnik);



  // ----- PRIVATNI DIO -----

  @GET
  @Path("jelovnik")
  @Produces(MediaType.APPLICATION_JSON)
  Response getJelovnik(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @GET
  @Path("kartapica")
  @Produces(MediaType.APPLICATION_JSON)
  Response getKartaPica(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @GET
  @Path("narudzba")
  @Produces(MediaType.APPLICATION_JSON)
  Response getNarudzba(@HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @POST
  @Path("narudzba")
  @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
  Response postNarudzba(@FormParam("...") String test, @HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @POST
  @Path("jelo")
  @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
  Response postJelo(@FormParam("narudzbaId") String narudzbaId, @FormParam("jeloId") int jeloId,
      @FormParam("kolicina") float kolicina, @HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @POST
  @Path("pice")
  @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
  Response postPice(@FormParam("narudzbaId") String narudzbaId, @FormParam("piceId") int piceId,
      @FormParam("kolicina") float kolicina, @HeaderParam("korisnik") String korisnik,
      @HeaderParam("lozinka") String lozinka);

  @POST
  @Path("racun")
  @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
  Response postRacun(@FormParam("narudzbaId") String narudzbaId,
      @HeaderParam("korisnik") String korisnik, @HeaderParam("lozinka") String lozinka);


  // ----- ADMINISTRACIJSKI DIO -----

  @GET
  @Path("spava")
  Response getSpava(@QueryParam("vrijeme") int vrijeme);

  @GET
  @Path("korisnik")
  @Produces(MediaType.APPLICATION_JSON)
  Response getKorisnici();

  @GET
  @Path("korisnik/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  Response getKorisnik(@PathParam("id") int korisnikId);

  @HEAD
  @Path("status/{id}")
  Response headStatus(@PathParam("id") int dioId);

  @HEAD
  @Path("pauza/{id}")
  Response headPauza(@PathParam("id") int dioId);

  @HEAD
  @Path("start/{id}")
  Response headStart(@PathParam("id") int dioId);

  @HEAD
  @Path("kraj")
  Response headKraj();

}
