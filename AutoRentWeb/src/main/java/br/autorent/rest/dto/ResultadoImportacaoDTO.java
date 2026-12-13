package br.autorent.rest.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Relatório retornado por POST /api/veiculos/importacao.
 */
public class ResultadoImportacaoDTO {

	private int criados;
	private int ignorados;
	private List<String> placasCriadas = new ArrayList<>();
	private List<String> placasIgnoradas = new ArrayList<>();
	private List<String> erros = new ArrayList<>();

	public ResultadoImportacaoDTO() {
	}

	public void registrarCriado(String placa) {
		criados++;
		placasCriadas.add(placa);
	}

	public void registrarIgnorado(String placa) {
		ignorados++;
		placasIgnoradas.add(placa);
	}

	public void registrarErro(String erro) {
		erros.add(erro);
	}

	public int getCriados() {
		return criados;
	}

	public void setCriados(int criados) {
		this.criados = criados;
	}

	public int getIgnorados() {
		return ignorados;
	}

	public void setIgnorados(int ignorados) {
		this.ignorados = ignorados;
	}

	public List<String> getPlacasCriadas() {
		return placasCriadas;
	}

	public void setPlacasCriadas(List<String> placasCriadas) {
		this.placasCriadas = placasCriadas;
	}

	public List<String> getPlacasIgnoradas() {
		return placasIgnoradas;
	}

	public void setPlacasIgnoradas(List<String> placasIgnoradas) {
		this.placasIgnoradas = placasIgnoradas;
	}

	public List<String> getErros() {
		return erros;
	}

	public void setErros(List<String> erros) {
		this.erros = erros;
	}
}