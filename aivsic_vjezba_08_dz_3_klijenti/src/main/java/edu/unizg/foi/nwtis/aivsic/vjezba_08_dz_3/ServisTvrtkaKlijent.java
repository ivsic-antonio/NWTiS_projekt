package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import edu.unizg.foi.nwtis.podaci.Partner;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RegisterRestClient(configKey = "klijentTvrtka")
@Path("api/tvrtka")
public interface ServisTvrtkaKlijent {

  // ----- JAVNI DIO -----

  @HEAD
  public Response headPosluzitelj();

  @Path("partner")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  public Response getPartneri();

  @Path("partner/{id}")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  public Response getPartner(@PathParam("id") int id);



  // ----- PRIVATNI DIO -----

  @Path("obracun")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  public Response getObracuni(@QueryParam("od") String od, @QueryParam("do") String doV);

  @Path("obracun/jelo")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  public Response getObracuniJelo(@QueryParam("od") String od, @QueryParam("do") String doV);

  @Path("obracun/pice")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  public Response getObracuniPice(@QueryParam("od") String od, @QueryParam("do") String doV);

  @Path("obracun/{id}")
  @GET
  @Produces({MediaType.APPLICATION_JSON})
  public Response getObracuniPartner(@PathParam("id") int id, @QueryParam("od") String od,
      @QueryParam("do") String doV);



  // ----- ADMINISTRACIJSKI DIO -----

  @POST
  @Path("partner")
  @Consumes(MediaType.APPLICATION_JSON)
  public Response postPartner(Partner partner);

  @Path("spava")
  @GET
  public Response spava(@QueryParam("vrijeme") int vrijeme);

  @Path("status/{id}")
  @HEAD
  public Response headPosluziteljStatus(@PathParam("id") int id);

  @Path("pauza/{id}")
  @HEAD
  public Response headPosluziteljPauza(@PathParam("id") int id);

  @Path("start/{id}")
  @HEAD
  public Response headPosluziteljStart(@PathParam("id") int id);

  @Path("kraj")
  @HEAD
  public Response headPosluziteljKraj();

  @Path("kraj/info")
  @HEAD
  public Response headPosluziteljKrajInfo();


}
