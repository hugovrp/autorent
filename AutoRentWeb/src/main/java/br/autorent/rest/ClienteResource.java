package br.autorent.rest;

import java.util.List;

import br.autorent.dto.LocacaoDTO;
import br.autorent.rest.service.LocacaoRestService;
import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Resource JAX-RS de clientes.
 */
@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
public class ClienteResource {

	@EJB
	private LocacaoRestService locacaoService;

	/** GET /clientes/{id}/locacoes */
	@GET
	@Path("/{id}/locacoes")
	public List<LocacaoDTO> listarLocacoes(@PathParam("id") Long id) {
		return locacaoService.listarPorCliente(id);
	}
}