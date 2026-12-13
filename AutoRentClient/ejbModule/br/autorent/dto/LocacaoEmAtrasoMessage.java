package br.autorent.dto;

import java.io.Serializable;

/**
 * Mensagem publicada na fila JMS quando uma locação ativa ultrapassa a data prevista de devolução.
 */
public record LocacaoEmAtrasoMessage(
		String tipoEvento,
		Long usuarioId,
		Long locacaoId,
		Long veiculoId,
		String placa,
		String dataPrevDevolucao,
		long diasEmAtraso) implements Serializable {

	public static final String TIPO_EVENTO = "LOCACAO_EM_ATRASO";
}