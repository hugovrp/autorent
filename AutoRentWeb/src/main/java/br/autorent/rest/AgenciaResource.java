package br.autorent.rest;

import java.util.List;

import br.autorent.dto.AgenciaDTO;
import br.autorent.dto.VeiculoDTO;
import br.autorent.rest.service.AgenciaRestService;
import br.autorent.rest.service.VeiculoRestService;
import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

/**
 * Resource JAX-RS de agências.
 */
@Path("/agencias")
@Produces(MediaType.APPLICATION_JSON)
public class AgenciaResource {

	@EJB
	private AgenciaRestService agenciaService;

	@EJB
	private VeiculoRestService veiculoService;

	/** GET /agencias */
	@GET
	public List<AgenciaDTO> listar() {
		return agenciaService.listar();
	}

	/** GET /agencias/{id} */
	@GET
	@Path("/{id}")
	public AgenciaDTO buscar(@PathParam("id") Long id) {
		return agenciaService.buscar(id);
	}

	/** GET /agencias/{id}/veiculos?status=...&categoria=... (filtros opcionais). */
	@GET
	@Path("/{id}/veiculos")
	public List<VeiculoDTO> listarVeiculos(@PathParam("id") Long id,
			@QueryParam("categoria") String categoria,
			@QueryParam("status") String status) {
		return veiculoService.listarPorAgencia(id, categoria, status);
	}
}