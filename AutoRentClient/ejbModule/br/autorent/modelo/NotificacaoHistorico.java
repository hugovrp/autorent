package br.autorent.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * Histórico de notificações consumidas da fila JMS pelo {@code NotificacaoConsumidorMDB}.
 */
@Entity
@Table(name = "notificacao_historico")
public class NotificacaoHistorico implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@SequenceGenerator(
			name = "notificacao_id",
			sequenceName = "notificacao_seq",
			allocationSize = 1
	)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notificacao_id")
	private Long id;

	@Column(name = "tipo_evento", nullable = false, length = 40)
	private String tipoEvento;

	@Column(name = "conteudo_json", nullable = false, length = 2000)
	private String conteudoJson;

	@Column(length = 1000)
	private String destinatarios;

	@Column(name = "status_envio", nullable = false, length = 40)
	private String statusEnvio;

	@Column(name = "data_recebimento", nullable = false)
	private LocalDateTime dataRecebimento;

	public NotificacaoHistorico() {
	}

	public NotificacaoHistorico(String tipoEvento, String conteudoJson, String destinatarios,
			String statusEnvio, LocalDateTime dataRecebimento) {
		this.tipoEvento = tipoEvento;
		this.conteudoJson = conteudoJson;
		this.destinatarios = destinatarios;
		this.statusEnvio = statusEnvio;
		this.dataRecebimento = dataRecebimento;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTipoEvento() {
		return tipoEvento;
	}

	public void setTipoEvento(String tipoEvento) {
		this.tipoEvento = tipoEvento;
	}

	public String getConteudoJson() {
		return conteudoJson;
	}

	public void setConteudoJson(String conteudoJson) {
		this.conteudoJson = conteudoJson;
	}

	public String getDestinatarios() {
		return destinatarios;
	}

	public void setDestinatarios(String destinatarios) {
		this.destinatarios = destinatarios;
	}

	public String getStatusEnvio() {
		return statusEnvio;
	}

	public void setStatusEnvio(String statusEnvio) {
		this.statusEnvio = statusEnvio;
	}

	public LocalDateTime getDataRecebimento() {
		return dataRecebimento;
	}

	public void setDataRecebimento(LocalDateTime dataRecebimento) {
		this.dataRecebimento = dataRecebimento;
	}
}