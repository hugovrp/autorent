package br.autorent.rest.service;

import java.util.List;

import br.autorent.modelo.NotificacaoHistorico;
import br.autorent.sessionbeans.INotificacaoHistorico;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/**
 * Service REST para consulta ao histórico de notificações processadas pelo consumidor JMS.
 */
@Stateless
public class NotificacaoRestService {

	@EJB
	private INotificacaoHistorico historicoEJB;

	public List<NotificacaoHistorico> listar(String tipoEvento) {
		if (tipoEvento != null && !tipoEvento.isBlank())
			return historicoEJB.listarPorTipo(tipoEvento);

		return historicoEJB.listarTodas();
	}
}