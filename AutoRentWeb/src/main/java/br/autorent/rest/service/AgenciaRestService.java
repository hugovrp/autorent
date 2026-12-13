package br.autorent.rest.service;

import java.util.List;

import br.autorent.dto.AgenciaDTO;
import br.autorent.rest.exception.ApiException;
import br.autorent.sessionbeans.IConsultaFrota;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/**
 * Service REST de agências: adapta as chamadas aos EJBs de negócio.
 */
@Stateless
public class AgenciaRestService {

	@EJB
	private IConsultaFrota consultaFrota;

	public List<AgenciaDTO> listar() {
		return consultaFrota.listarAgencias();
	}

	public AgenciaDTO buscar(Long id) {
		AgenciaDTO agencia = consultaFrota.buscarAgencia(id);

		if (agencia == null)
			throw new ApiException.NaoEncontrado("Agência não encontrada: " + id);

		return agencia;
	}
}
