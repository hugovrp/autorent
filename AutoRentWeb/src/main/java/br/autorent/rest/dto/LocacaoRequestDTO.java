package br.autorent.rest.dto;

import java.time.LocalDate;

/**
 * Corpo JSON esperado em POST /api/locacoes.
 */
public class LocacaoRequestDTO {

	private Long clienteId;
	private Long veiculoId;
	private Long agenciaRetiradaId;
	private Long agenciaDevolucaoId;
	private LocalDate dataRetirada;
	private LocalDate dataPrevDevolucao;

	public LocacaoRequestDTO() {
	}

	public Long getClienteId() {
		return clienteId;
	}

	public void setClienteId(Long clienteId) {
		this.clienteId = clienteId;
	}

	public Long getVeiculoId() {
		return veiculoId;
	}

	public void setVeiculoId(Long veiculoId) {
		this.veiculoId = veiculoId;
	}

	public Long getAgenciaRetiradaId() {
		return agenciaRetiradaId;
	}

	public void setAgenciaRetiradaId(Long agenciaRetiradaId) {
		this.agenciaRetiradaId = agenciaRetiradaId;
	}

	public Long getAgenciaDevolucaoId() {
		return agenciaDevolucaoId;
	}

	public void setAgenciaDevolucaoId(Long agenciaDevolucaoId) {
		this.agenciaDevolucaoId = agenciaDevolucaoId;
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