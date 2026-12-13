package br.autorent.rest.dto;

import java.time.LocalDate;

/**
 * Corpo JSON esperado em POST /api/interesses.
 */
public class InteresseRequestDTO {

	private Long usuarioId;
	private Long agenciaId;
	private String categoria;
	private LocalDate dataRetirada;
	private LocalDate dataPrevDevolucao;

	public InteresseRequestDTO() {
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

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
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
}