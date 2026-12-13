package br.autorent.rest.dto;

/**
 * Corpo de entrada para cadastro (POST) e atualização (PUT) de veículos em JSON.
 * O status não é informado: o veículo nasce DISPONIVEL e só muda pelas operações de locação.
 */
public class VeiculoRequestDTO {

	private String placa;
	private String marca;
	private String modelo;
	private Integer ano;
	private String categoria;
	private Double valorDiaria;
	private Long agenciaId;

	public VeiculoRequestDTO() {
	}

	public String getPlaca() {
		return placa;
	}

	public void setPlaca(String placa) {
		this.placa = placa;
	}

	public String getMarca() {
		return marca;
	}

	public void setMarca(String marca) {
		this.marca = marca;
	}

	public String getModelo() {
		return modelo;
	}

	public void setModelo(String modelo) {
		this.modelo = modelo;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public Double getValorDiaria() {
		return valorDiaria;
	}

	public void setValorDiaria(Double valorDiaria) {
		this.valorDiaria = valorDiaria;
	}

	public Long getAgenciaId() {
		return agenciaId;
	}

	public void setAgenciaId(Long agenciaId) {
		this.agenciaId = agenciaId;
	}
}
