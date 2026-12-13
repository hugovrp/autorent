package br.autorent.graphql;

public record VeiculoInput(
		String placa,
		String marca,
		String modelo,
		Integer ano,
		String categoria,
		Double valorDiaria,
		Long agenciaId) {
}