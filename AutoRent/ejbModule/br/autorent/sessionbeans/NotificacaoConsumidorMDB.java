package br.autorent.sessionbeans;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

import br.autorent.dto.LocacaoEmAtrasoMessage;
import br.autorent.dto.VeiculoDisponivelMessage;
import br.autorent.modelo.NotificacaoHistorico;
import br.autorent.modelo.Usuario;
import br.autorent.modelo.enums.CategoriaVeiculo;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.EJB;
import jakarta.ejb.MessageDriven;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.persistence.EntityManager;

/**
 * Consumidor JMS (MDB) responsável por processar notificações assíncronas do AutoRent:
 * registra histórico em banco, simula envio no console e dispara e-mail via {@link EmailNotificacaoSB}.
 * Não altera veículos nem locações.
 */
@MessageDriven(activationConfig = {
		@ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = JmsConfig.FILA_NOTIFICACOES),
		@ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue")
})
public class NotificacaoConsumidorMDB implements MessageListener {

	private static final Logger LOG = Logger.getLogger(NotificacaoConsumidorMDB.class.getName());

	@EJB
	private EmailNotificacaoSB emailService;

	@Override
	public void onMessage(Message message) {
		try {
			if (!(message instanceof TextMessage textMessage)) {
				LOG.warning("Mensagem JMS ignorada (tipo não suportado): " + message);
				return;
			}

			String json = textMessage.getText();
			String tipoEvento = textMessage.getStringProperty("tipoEvento");
			if (tipoEvento == null || tipoEvento.isBlank())
				tipoEvento = inferirTipoEvento(json);

			if (VeiculoDisponivelMessage.TIPO_EVENTO.equals(tipoEvento)) {
				processarDisponibilidade(json);
			}
			else if (LocacaoEmAtrasoMessage.TIPO_EVENTO.equals(tipoEvento)) {
				processarAtraso(json);
			}
			else {
				System.out.println("[NOTIFICAÇÃO][" + tipoEvento + "] " + json);
				registrarHistorico(tipoEvento, json, null, "REGISTRADA");
			}
		}
		catch (Exception e) {
			// Não relança para evitar loop infinito de reentrega no broker
			LOG.severe("Erro ao processar notificação JMS: " + e.getMessage());
		}
	}

	private void processarDisponibilidade(String json) throws Exception {
		VeiculoDisponivelMessage evento;
		try (Jsonb jsonb = JsonbBuilder.create()) {
			evento = jsonb.fromJson(json, VeiculoDisponivelMessage.class);
		}

		List<String> emails = buscarEmailsInteressados(evento.agenciaId(), CategoriaVeiculo.valueOf(evento.categoria()));
		System.out.println("[NOTIFICAÇÃO][VEICULO_DISPONIVEL] Veículo " + evento.marca() + " " + evento.modelo()
				+ " (" + evento.placa() + ") disponível na agência " + evento.agenciaId()
				+ " | Interessados: " + emails);

		String assunto = "AutoRent - Veículo " + evento.categoria() + " disponível!";
		String corpo = "Olá! Um veículo da categoria " + evento.categoria() + " (" + evento.marca() + " "
				+ evento.modelo() + ", placa " + evento.placa() + ") ficou disponível na agência #"
				+ evento.agenciaId() + ". Acesse o sistema AutoRent para realizar sua reserva.";

		String statusEnvio = emails.isEmpty() ? "REGISTRADA" : enviarEmails(emails, assunto, corpo);
		String destinatarios = emails.isEmpty() ? null : String.join(", ", emails);
		registrarHistorico(VeiculoDisponivelMessage.TIPO_EVENTO, json, destinatarios, statusEnvio);
	}

	private void processarAtraso(String json) throws Exception {
		LocacaoEmAtrasoMessage evento;
		try (Jsonb jsonb = JsonbBuilder.create()) {
			evento = jsonb.fromJson(json, LocacaoEmAtrasoMessage.class);
		}

		String email = buscarEmailUsuario(evento.usuarioId());
		System.out.println("[NOTIFICAÇÃO][LOCACAO_EM_ATRASO] Locação #" + evento.locacaoId()
				+ " | Veículo " + evento.placa() + " | Atraso de " + evento.diasEmAtraso()
				+ " dia(s) | Cliente: " + email);

		String assunto = "AutoRent - Aviso de atraso na devolução (Locação #" + evento.locacaoId() + ")";
		String corpo = "Olá! A devolução do veículo de placa " + evento.placa() + " (locação #"
				+ evento.locacaoId() + "), prevista para " + evento.dataPrevDevolucao()
				+ ", está com " + evento.diasEmAtraso() + " dia(s) de atraso. "
				+ "Por favor, procure a agência de devolução o quanto antes.";

		String statusEnvio = (email == null) ? "REGISTRADA" : emailService.enviar(email, assunto, corpo);
		registrarHistorico(LocacaoEmAtrasoMessage.TIPO_EVENTO, json, email, statusEnvio);
	}

	private String enviarEmails(List<String> emails, String assunto, String corpo) {
		boolean algumEnviado = false;
		for (String email : emails) {
			String resultado = emailService.enviar(email, assunto, corpo);
			if ("EMAIL_ENVIADO".equals(resultado))
				algumEnviado = true;
		}
		return algumEnviado ? "EMAIL_ENVIADO" : "EMAIL_SIMULADO";
	}

	private List<String> buscarEmailsInteressados(Long agenciaId, CategoriaVeiculo categoria) {
		EntityManager em = JPAUtil.createEntityManager();
		try {
			return em.createQuery(
					"select distinct u.email from Usuario u where u.id in ("
							+ "select i.usuarioId from InteresseDisponibilidade i "
							+ "where i.agenciaId = :agenciaId and i.categoria = :categoria and i.dataPrevDevolucao >= :hoje)",
					String.class)
					.setParameter("agenciaId", agenciaId)
					.setParameter("categoria", categoria)
					.setParameter("hoje", LocalDate.now())
					.getResultList();
		}
		finally {
			em.close();
		}
	}

	private String buscarEmailUsuario(Long usuarioId) {
		if (usuarioId == null)
			return null;

		EntityManager em = JPAUtil.createEntityManager();
		try {
			Usuario usuario = em.find(Usuario.class, usuarioId);
			return usuario == null ? null : usuario.getEmail();
		}
		finally {
			em.close();
		}
	}

	private void registrarHistorico(String tipoEvento, String conteudoJson, String destinatarios, String statusEnvio) {
		EntityManager em = JPAUtil.createEntityManager();
		try {
			em.getTransaction().begin();
			NotificacaoHistorico historico = new NotificacaoHistorico(
					tipoEvento, conteudoJson, destinatarios, statusEnvio, LocalDateTime.now());
			em.persist(historico);
			em.getTransaction().commit();
		}
		finally {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			em.close();
		}
	}

	private String inferirTipoEvento(String json) {
		if (json != null && json.contains(VeiculoDisponivelMessage.TIPO_EVENTO))
			return VeiculoDisponivelMessage.TIPO_EVENTO;
		if (json != null && json.contains(LocacaoEmAtrasoMessage.TIPO_EVENTO))
			return LocacaoEmAtrasoMessage.TIPO_EVENTO;
		return "DESCONHECIDO";
	}
}