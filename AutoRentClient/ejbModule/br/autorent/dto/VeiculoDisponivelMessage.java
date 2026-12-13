package br.autorent.dto;

import java.io.Serializable;

/**
 * Mensagem publicada na fila JMS quando um veículo passa para {@code DISPONIVEL}
 * em uma agência/categoria que não tinha disponíveis e possui interessados cadastrados.
 */
public record VeiculoDisponivelMessage(
		String tipoEvento,
		Long veiculoId,
		String placa,
		String marca,
		String modelo,
		String categoria,
		Long agenciaId,
		String dataHora) implements Serializable {

	public static final String TIPO_EVENTO = "VEICULO_DISPONIVEL";
}