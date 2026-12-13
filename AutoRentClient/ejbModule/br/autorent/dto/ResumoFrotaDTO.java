package br.autorent.dto;

import java.io.Serializable;

/**
 * Resumo consolidado dos indicadores da frota (lido em memória a partir do {@code StatusFrotaSB}).
 */
public class ResumoFrotaDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	private final long totalVeiculos;
	private final long totalDisponiveis;
	private final long totalAlugados;
	private final long totalReservados;
	private final long totalManutencao;

	public ResumoFrotaDTO(long totalVeiculos, long totalDisponiveis, long totalAlugados, long totalReservados,
			long totalManutencao) {
		this.totalVeiculos = totalVeiculos;
		this.totalDisponiveis = totalDisponiveis;
		this.totalAlugados = totalAlugados;
		this.totalReservados = totalReservados;
		this.totalManutencao = totalManutencao;
	}

	public long getTotalVeiculos() {
		return totalVeiculos;
	}

	public long getTotalDisponiveis() {
		return totalDisponiveis;
	}

	public long getTotalAlugados() {
		return totalAlugados;
	}

	public long getTotalReservados() {
		return totalReservados;
	}

	public long getTotalManutencao() {
		return totalManutencao;
	}
}