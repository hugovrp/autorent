package br.autorent.rest;

import java.net.URI;
import java.util.List;

import br.autorent.modelo.InteresseDisponibilidade;
import br.autorent.rest.dto.InteresseRequestDTO;
import br.autorent.rest.service.InteresseRestService;
import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * Resource JAX-RS para cadastro e consulta de interesses por disponibilidade.
 */
@Path("/interesses")
@Produces(MediaType.APPLICATION_JSON)
public class InteresseResource {

	@EJB
	private InteresseRestService service;

	@Context
	private UriInfo uriInfo;

	/** POST /interesses -> 201 Created. */
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public Response cadastrar(InteresseRequestDTO requisicao) {
		InteresseDisponibilidade criado = service.cadastrar(requisicao);
		URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(criado.getId())).build();
		return Response.created(location).entity(criado).build();
	}

	/** GET /interesses?agenciaId=1&categoria=SUV (filtros opcionais). */
	@GET
	public List<InteresseDisponibilidade> listar(@QueryParam("agenciaId") Long agenciaId,
			@QueryParam("categoria") String categoria) {
		return service.listar(agenciaId, categoria);
	}
}