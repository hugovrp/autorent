package br.autorent.rest;

import java.net.URI;
import java.util.Map;

import br.autorent.dto.LocacaoDTO;
import br.autorent.rest.dto.DevolucaoRequestDTO;
import br.autorent.rest.dto.LocacaoRequestDTO;
import br.autorent.rest.exception.ApiException;
import br.autorent.rest.service.LocacaoRestService;
import jakarta.ejb.EJB;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * Resource JAX-RS de locações.
 */
@Path("/locacoes")
@Produces(MediaType.APPLICATION_JSON)
public class LocacaoResource {

	@EJB
	private LocacaoRestService service;

	@Context
	private UriInfo uriInfo;

	/** POST /locacoes */
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public Response criar(LocacaoRequestDTO requisicao) {
		LocacaoDTO criada = service.criar(requisicao);
		URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(criada.getId())).build();
		return Response.created(location).entity(criada).build();
	}

	/** GET /locacoes/{id} */
	@GET
	@Path("/{id}")
	public LocacaoDTO buscar(@PathParam("id") Long id) {
		return service.buscarPorId(id);
	}

	/** PATCH /locacoes/{id}/retirada */
	@PATCH
	@Path("/{id}/retirada")
	public LocacaoDTO retirada(@PathParam("id") Long id) {
		return service.retirada(id);
	}

	/**
	 * PATCH /locacoes/{id}/devolucao
	 * Aceita corpo vazio (usa a agência prevista na reserva) ou JSON {"agenciaDevolucaoId": ...}.
	 */
	@PATCH
	@Path("/{id}/devolucao")
	public LocacaoDTO devolucao(@PathParam("id") Long id, String corpo) {
		Long agenciaDevolucaoId = extrairAgenciaDevolucao(corpo);
		return service.devolucao(id, agenciaDevolucaoId);
	}

	/** POST /locacoes/verificar-atrasos -> dispara a verificação de atrasos sob demanda. */
	@POST
	@Path("/verificar-atrasos")
	public Map<String, Integer> verificarAtrasos() {
		return Map.of("notificados", service.verificarAtrasos());
	}

	private Long extrairAgenciaDevolucao(String corpo) {
		if (corpo == null || corpo.isBlank())
			return null;

		try (Jsonb jsonb = JsonbBuilder.create()) {
			DevolucaoRequestDTO req = jsonb.fromJson(corpo, DevolucaoRequestDTO.class);
			return req == null ? null : req.getAgenciaDevolucaoId();
		}
		catch (JsonbException e) {
			throw new ApiException.RequisicaoInvalida("Corpo JSON inválido para devolução.");
		}
		catch (Exception e) {
			throw new ApiException.RequisicaoInvalida("Não foi possível ler o corpo da devolução.");
		}
	}
}