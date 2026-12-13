package br.autorent.rest;

import java.util.List;

import br.autorent.modelo.NotificacaoHistorico;
import br.autorent.rest.service.NotificacaoRestService;
import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

/**
 * Resource JAX-RS para consulta do histórico de notificações.
 */
@Path("/notificacoes")
@Produces(MediaType.APPLICATION_JSON)
public class NotificacaoResource {

	@EJB
	private NotificacaoRestService service;

	/** GET /notificacoes ou GET /notificacoes?tipoEvento=VEICULO_DISPONIVEL */
	@GET
	public List<NotificacaoHistorico> listar(@QueryParam("tipoEvento") String tipoEvento) {
		return service.listar(tipoEvento);
	}
}