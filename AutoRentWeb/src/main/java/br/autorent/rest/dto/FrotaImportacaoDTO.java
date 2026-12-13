package br.autorent.rest.dto;

import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "frota")
@XmlAccessorType(XmlAccessType.FIELD)
public class FrotaImportacaoDTO {

	@XmlElement(name = "veiculo")
	private List<VeiculoImportacaoDTO> veiculos;

	public FrotaImportacaoDTO() {
	}

	public List<VeiculoImportacaoDTO> getVeiculos() {
		return veiculos;
	}

	public void setVeiculos(List<VeiculoImportacaoDTO> veiculos) {
		this.veiculos = veiculos;
	}
}