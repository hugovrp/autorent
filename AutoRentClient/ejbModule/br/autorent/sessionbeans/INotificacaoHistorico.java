package br.autorent.sessionbeans;

import java.util.List;

import br.autorent.modelo.NotificacaoHistorico;

/**
 * Contrato de consulta ao histórico de notificações processadas pelo consumidor JMS.
 */
public interface INotificacaoHistorico {

	/**
	 * Lista todas as notificações registradas, da mais recente para a mais antiga.
	 */
	List<NotificacaoHistorico> listarTodas();

	/**
	 * Lista as notificações filtrando pelo tipo de evento ({@code VEICULO_DISPONIVEL} ou {@code LOCACAO_EM_ATRASO}).
	 */
	List<NotificacaoHistorico> listarPorTipo(String tipoEvento);
}