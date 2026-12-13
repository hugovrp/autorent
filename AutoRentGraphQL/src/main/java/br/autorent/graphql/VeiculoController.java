package br.autorent.graphql;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.naming.NamingException;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import br.autorent.dto.AgenciaDTO;
import br.autorent.dto.VeiculoDTO;
import br.autorent.modelo.enums.CategoriaVeiculo;
import br.autorent.modelo.enums.StatusVeiculo;

@Controller
public class VeiculoController {

	private final ConexaoEJB conexaoEJB;

	public VeiculoController(ConexaoEJB conexaoEJB) {
		this.conexaoEJB = conexaoEJB;
	}

	@QueryMapping
	public VeiculoDTO veiculoByPlaca(@Argument String placa) throws NamingException {
		return conexaoEJB.getConsultaFrotaService().buscarVeiculoPorPlaca(placa);
	}

	@QueryMapping
	public List<VeiculoDTO> veiculosDisponiveis(@Argument VeiculoFiltroInput filtro) throws NamingException {
		Long agenciaId = (filtro == null) ? null : filtro.agenciaId();
		CategoriaVeiculo categoria = (filtro == null) ? null : converterCategoria(filtro.categoria());
		return conexaoEJB.getConsultaFrotaService().consultarFrota(agenciaId, StatusVeiculo.DISPONIVEL, categoria);
	}

	@MutationMapping
	public VeiculoDTO cadastrarVeiculo(@Argument VeiculoInput veiculo) throws Exception {
		if (veiculo == null)
			throw new IllegalArgumentException("Informe os dados do veículo.");

		CategoriaVeiculo categoria = converterCategoria(veiculo.categoria());
		return conexaoEJB.getVeiculoService().cadastrarVeiculo(veiculo.placa(), veiculo.marca(), veiculo.modelo(),
				veiculo.ano(), categoria, veiculo.valorDiaria(), veiculo.agenciaId());
	}

	@MutationMapping
	public VeiculoDTO alterarStatusVeiculo(@Argument Long veiculoId, @Argument String status) throws Exception {
		StatusVeiculo novoStatus = converterStatus(status);
		return conexaoEJB.getVeiculoService().alterarStatus(veiculoId, novoStatus);
	}

	@BatchMapping(typeName = "Veiculo", field = "agencia")
	public Map<VeiculoDTO, AgenciaDTO> agencia(List<VeiculoDTO> veiculos) throws NamingException {
		if (veiculos.isEmpty())
			return Map.of();

		List<AgenciaDTO> agencias = conexaoEJB.getConsultaFrotaService().listarAgencias();
		Map<Long, AgenciaDTO> porId = agencias.stream()
				.collect(Collectors.toMap(AgenciaDTO::getId, Function.identity()));

		Map<VeiculoDTO, AgenciaDTO> resultado = new HashMap<>();
		for (VeiculoDTO v : veiculos) {
			resultado.put(v, porId.get(v.getAgenciaId()));
		}
		return resultado;
	}

	private CategoriaVeiculo converterCategoria(String categoria) {
		if (categoria == null || categoria.isBlank())
			return null;

		try {
			return CategoriaVeiculo.valueOf(categoria.trim().toUpperCase());
		}
		catch (IllegalArgumentException e) {
			throw new IllegalArgumentException(
					"Categoria inválida: " + categoria + ". Valores aceitos: " + Arrays.toString(CategoriaVeiculo.values()));
		}
	}

	private StatusVeiculo converterStatus(String status) {
		if (status == null || status.isBlank())
			throw new IllegalArgumentException("Informe o novo status do veículo.");

		String valor = status.trim().toUpperCase();
		if (valor.equals("ALUGADO"))
			valor = StatusVeiculo.LOCADO.name();

		try {
			return StatusVeiculo.valueOf(valor);
		}
		catch (IllegalArgumentException e) {
			throw new IllegalArgumentException(
					"Status inválido: " + status + ". Valores aceitos: " + Arrays.toString(StatusVeiculo.values()) + " (ou ALUGADO).");
		}
	}
}