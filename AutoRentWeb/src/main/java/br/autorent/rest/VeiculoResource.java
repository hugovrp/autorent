package br.autorent.rest;

import java.net.URI;
import java.util.List;

import br.autorent.dto.VeiculoDTO;
import br.autorent.rest.dto.FrotaImportacaoDTO;
import br.autorent.rest.dto.ResultadoImportacaoDTO;
import br.autorent.rest.dto.VeiculoRequestDTO;
import br.autorent.rest.service.VeiculoRestService;
import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * Resource JAX-RS de veículos: apenas mapeamento HTTP.
 */
@Path("/veiculos")
@Produces(MediaType.APPLICATION_JSON)
public class VeiculoResource {

	@EJB
	private VeiculoRestService service;

	@Context
	private UriInfo uriInfo;

	/** GET /veiculos?agenciaId=1&categoria=SUV&status=DISPONIVEL (todos opcionais). */
	@GET
	public List<VeiculoDTO> listar(@QueryParam("agenciaId") Long agenciaId,
			@QueryParam("categoria") String categoria,
			@QueryParam("status") String status) {
		return service.listar(agenciaId, categoria, status);
	}

	/** GET /veiculos/{id} */
	@GET
	@Path("/{id}")
	public VeiculoDTO buscar(@PathParam("id") Long id) {
		return service.buscar(id);
	}

	/**
	 * POST /veiculos (formulário HTML, application/x-www-form-urlencoded) -> 201 Created.
	 */
	@POST
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response cadastrarFormulario(@FormParam("placa") String placa,
			@FormParam("marca") String marca,
			@FormParam("modelo") String modelo,
			@FormParam("ano") String ano,
			@FormParam("categoria") String categoria,
			@FormParam("valorDiaria") String valorDiaria,
			@FormParam("agenciaId") String agenciaId) {
		return criado(service.cadastrarDeFormulario(placa, marca, modelo, ano, categoria, valorDiaria, agenciaId));
	}

	/** POST /veiculos (application/json) -> 201 Created. */
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public Response cadastrarJson(VeiculoRequestDTO requisicao) {
		return criado(service.cadastrar(requisicao));
	}

	/** POST /veiculos/importacao (application/xml ou application/json) -> 200 OK com relatório. */
	@POST
	@Path("/importacao")
	@Consumes({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON })
	@Produces(MediaType.APPLICATION_JSON)
	public ResultadoImportacaoDTO importar(FrotaImportacaoDTO frota) {
		return service.importar(frota);
	}

	/** PUT /veiculos/{id} -> 200 OK com o veículo atualizado. */
	@PUT
	@Path("/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	public VeiculoDTO atualizar(@PathParam("id") Long id, VeiculoRequestDTO requisicao) {
		return service.atualizar(id, requisicao);
	}

	private Response criado(VeiculoDTO veiculo) {
		URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(veiculo.getId())).build();
		return Response.created(location).entity(veiculo).build();
	}
}