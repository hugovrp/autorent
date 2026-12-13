package br.autorent.graphql;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.naming.NamingException;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import br.autorent.dto.AgenciaDTO;
import br.autorent.dto.LocacaoDTO;
import br.autorent.dto.VeiculoDTO;
import br.autorent.modelo.enums.StatusLocacao;

@Controller
public class LocacaoController {

	private final ConexaoEJB conexaoEJB;

	public LocacaoController(ConexaoEJB conexaoEJB) {
		this.conexaoEJB = conexaoEJB;
	}

	@QueryMapping
	public List<LocacaoDTO> locacoesAtivasCliente(@Argument Long clienteId) throws NamingException {
		return conexaoEJB.getConsultaFrotaService().consultarLocacoesCliente(clienteId, StatusLocacao.ATIVA);
	}

	@BatchMapping(typeName = "Locacao", field = "veiculo")
	public Map<LocacaoDTO, VeiculoDTO> veiculo(List<LocacaoDTO> locacoes) throws NamingException {
		if (locacoes.isEmpty())
			return Map.of();

		List<VeiculoDTO> veiculos = conexaoEJB.getConsultaFrotaService().consultarFrota(null, null, null);
		Map<Long, VeiculoDTO> porId = veiculos.stream()
				.collect(Collectors.toMap(VeiculoDTO::getId, Function.identity()));

		Map<LocacaoDTO, VeiculoDTO> resultado = new HashMap<>();
		for (LocacaoDTO l : locacoes) {
			resultado.put(l, porId.get(l.getVeiculoId()));
		}
		return resultado;
	}

	@BatchMapping(typeName = "Locacao", field = "agenciaRetirada")
	public Map<LocacaoDTO, AgenciaDTO> agenciaRetirada(List<LocacaoDTO> locacoes) throws NamingException {
		return mapearAgencias(locacoes, LocacaoDTO::getAgenciaRetiradaId);
	}

	@BatchMapping(typeName = "Locacao", field = "agenciaDevolucao")
	public Map<LocacaoDTO, AgenciaDTO> agenciaDevolucao(List<LocacaoDTO> locacoes) throws NamingException {
		return mapearAgencias(locacoes, LocacaoDTO::getAgenciaDevolucaoId);
	}

	private Map<LocacaoDTO, AgenciaDTO> mapearAgencias(List<LocacaoDTO> locacoes,
			Function<LocacaoDTO, Long> extratorAgenciaId) throws NamingException {
		if (locacoes.isEmpty())
			return Map.of();

		List<AgenciaDTO> agencias = conexaoEJB.getConsultaFrotaService().listarAgencias();
		Map<Long, AgenciaDTO> porId = agencias.stream()
				.collect(Collectors.toMap(AgenciaDTO::getId, Function.identity()));

		Map<LocacaoDTO, AgenciaDTO> resultado = new HashMap<>();
		for (LocacaoDTO l : locacoes) {
			resultado.put(l, porId.get(extratorAgenciaId.apply(l)));
		}
		return resultado;
	}
}