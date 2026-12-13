package br.autorent.modelo;

import java.io.Serializable;
import java.time.LocalDate;

import br.autorent.modelo.enums.CategoriaVeiculo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * Registra o interesse de um cliente em ser notificado quando um veículo de determinada categoria
 * voltar a ficar disponível em uma agência.
 */
@Entity
@Table(name = "interesse_disponibilidade")
public class InteresseDisponibilidade implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@SequenceGenerator(
			name = "interesse_id",
			sequenceName = "interesse_seq",
			allocationSize = 1
	)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "interesse_id")
	private Long id;

	@Column(name = "usuario_id", nullable = false)
	private Long usuarioId;

	@Column(name = "agencia_id", nullable = false)
	private Long agenciaId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private CategoriaVeiculo categoria;

	@Column(name = "data_retirada", nullable = false)
	private LocalDate dataRetirada;

	@Column(name = "data_prev_devolucao", nullable = false)
	private LocalDate dataPrevDevolucao;

	@Column(name = "data_inscricao", nullable = false)
	private LocalDate dataInscricao;

	public InteresseDisponibilidade() {
	}

	public InteresseDisponibilidade(Long usuarioId, Long agenciaId, CategoriaVeiculo categoria,
			LocalDate dataRetirada, LocalDate dataPrevDevolucao, LocalDate dataInscricao) {
		this.usuarioId = usuarioId;
		this.agenciaId = agenciaId;
		this.categoria = categoria;
		this.dataRetirada = dataRetirada;
		this.dataPrevDevolucao = dataPrevDevolucao;
		this.dataInscricao = dataInscricao;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(Long usuarioId) {
		this.usuarioId = usuarioId;
	}

	public Long getAgenciaId() {
		return agenciaId;
	}

	public void setAgenciaId(Long agenciaId) {
		this.agenciaId = agenciaId;
	}

	public CategoriaVeiculo getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaVeiculo categoria) {
		this.categoria = categoria;
	}

	public LocalDate getDataRetirada() {
		return dataRetirada;
	}

	public void setDataRetirada(LocalDate dataRetirada) {
		this.dataRetirada = dataRetirada;
	}

	public LocalDate getDataPrevDevolucao() {
		return dataPrevDevolucao;
	}

	public void setDataPrevDevolucao(LocalDate dataPrevDevolucao) {
		this.dataPrevDevolucao = dataPrevDevolucao;
	}

	public LocalDate getDataInscricao() {
		return dataInscricao;
	}

	public void setDataInscricao(LocalDate dataInscricao) {
		this.dataInscricao = dataInscricao;
	}
}