package br.autorent.sessionbeans;

import java.util.logging.Logger;

import br.autorent.dto.LocacaoEmAtrasoMessage;
import br.autorent.dto.VeiculoDisponivelMessage;
import br.autorent.modelo.enums.CategoriaVeiculo;
import jakarta.annotation.Resource;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.Queue;
import jakarta.jms.TextMessage;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

/**
 * Produtor assíncrono de mensagens JMS do sistema AutoRent.
 * Atua apenas como efeito colateral das operações de negócio (nunca propaga exceções).
 */
@Stateless
public class NotificacaoProdutorSB {

	private static final Logger LOG = Logger.getLogger(NotificacaoProdutorSB.class.getName());

	@Resource(lookup = JmsConfig.CONNECTION_FACTORY)
	private ConnectionFactory connectionFactory;

	@Resource(lookup = JmsConfig.FILA_NOTIFICACOES)
	private Queue fila;

	@EJB
	private IInteresse interesseEJB;

	/**
	 * Publica evento {@code VEICULO_DISPONIVEL} somente se:
	 * (1) antes da mudança não havia nenhum veículo disponível daquela categoria na agência, e
	 * (2) existe pelo menos um cliente com interesse ativo para aquela agência e categoria.
	 */
	@Asynchronous
	public void publicarDisponibilidadeSeNecessario(VeiculoDisponivelMessage mensagem,
			boolean haviaDisponivelAntes, CategoriaVeiculo categoria) {
		if (mensagem == null || haviaDisponivelAntes || categoria == null)
			return;

		try {
			if (!interesseEJB.existeInteressado(mensagem.agenciaId(), categoria))
				return;

			publicar(VeiculoDisponivelMessage.TIPO_EVENTO, mensagem);
		}
		catch (Exception e) {
			LOG.warning("Falha ao avaliar/publicar notificação de disponibilidade: " + e.getMessage());
		}
	}

	/**
	 * Publica evento {@code LOCACAO_EM_ATRASO} na fila JMS.
	 */
	@Asynchronous
	public void publicarAtraso(LocacaoEmAtrasoMessage mensagem) {
		if (mensagem == null)
			return;

		publicar(LocacaoEmAtrasoMessage.TIPO_EVENTO, mensagem);
	}

	private void publicar(String tipoEvento, Object payload) {
		try (Jsonb jsonb = JsonbBuilder.create();
				JMSContext ctx = connectionFactory.createContext()) {
			String json = jsonb.toJson(payload);
			TextMessage textMessage = ctx.createTextMessage(json);
			textMessage.setStringProperty("tipoEvento", tipoEvento);
			ctx.createProducer().send(fila, textMessage);
			LOG.info("Mensagem JMS publicada [" + tipoEvento + "]: " + json);
		}
		catch (Exception e) {
			LOG.warning("Falha ao publicar mensagem JMS [" + tipoEvento + "]: " + e.getMessage());
		}
	}
}