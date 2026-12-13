package br.autorent.graphql;

import javax.naming.NamingException;

import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import br.autorent.dto.ResumoFrotaDTO;

@Controller
public class DashboardController {

	private final ConexaoEJB conexaoEJB;

	public DashboardController(ConexaoEJB conexaoEJB) {
		this.conexaoEJB = conexaoEJB;
	}

	@QueryMapping
	public ResumoFrotaDTO dashboardFrota() throws NamingException {
		return conexaoEJB.getStatusFrotaService().obterResumo();
	}
}