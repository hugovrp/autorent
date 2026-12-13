package br.autorent.rest.service;

import java.util.Arrays;
import java.util.List;

import br.autorent.dto.VeiculoDTO;
import br.autorent.modelo.enums.CategoriaVeiculo;
import br.autorent.modelo.enums.StatusVeiculo;
import br.autorent.rest.dto.FrotaImportacaoDTO;
import br.autorent.rest.dto.ResultadoImportacaoDTO;
import br.autorent.rest.dto.VeiculoImportacaoDTO;
import br.autorent.rest.dto.VeiculoRequestDTO;
import br.autorent.rest.exception.ApiException;
import br.autorent.rest.exception.NegocioExceptionTranslator;
import br.autorent.sessionbeans.IConsultaFrota;
import br.autorent.sessionbeans.IVeiculo;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/**
 *  Service REST de veículos.
 */
@Stateless
public class VeiculoRestService {

	@EJB
	private IConsultaFrota consultaFrota;

	@EJB
	private IVeiculo veiculoEJB;

	/** 
	 * Lista veículos; todos os filtros são opcionais e combináveis. 
	 */
	public List<VeiculoDTO> listar(Long agenciaId, String categoria, String status) {
		return consultaFrota.consultarFrota(agenciaId, converterStatus(status), converterCategoria(categoria));
	}

	/** 
	 * Lista os veículos de uma agência (404 se a agência não existir). 
	 */
	public List<VeiculoDTO> listarPorAgencia(Long agenciaId, String categoria, String status) {
		if (consultaFrota.buscarAgencia(agenciaId) == null)
			throw new ApiException.NaoEncontrado("Agência não encontrada: " + agenciaId);

		return listar(agenciaId, categoria, status);
	}

	public VeiculoDTO buscar(Long id) {
		VeiculoDTO veiculo = consultaFrota.buscarVeiculo(id);

		if (veiculo == null)
			throw new ApiException.NaoEncontrado("Veículo não encontrado: " + id);

		return veiculo;
	}

	/** 
	 * Cadastra um veículo (status inicial DISPONIVEL) a partir do corpo JSON. 
	 */
	public VeiculoDTO cadastrar(VeiculoRequestDTO req) {
		exigirCorpo(req);
		CategoriaVeiculo categoria = converterCategoria(req.getCategoria());

		try {
			return veiculoEJB.cadastrarVeiculo(req.getPlaca(), req.getMarca(), req.getModelo(), req.getAno(),
					categoria, req.getValorDiaria(), req.getAgenciaId());
		}
		catch (Exception e) {
			throw NegocioExceptionTranslator.traduzir(e);
		}
	}

	/** 
	 * Cadastra um veículo a partir dos campos de um formulário HTML (todos chegam como texto). 
	 */
	public VeiculoDTO cadastrarDeFormulario(String placa, String marca, String modelo, String ano, String categoria,
			String valorDiaria, String agenciaId) {
		VeiculoRequestDTO req = new VeiculoRequestDTO();
		req.setPlaca(placa);
		req.setMarca(marca);
		req.setModelo(modelo);
		req.setAno(lerInteiro("ano", ano));
		req.setCategoria(categoria);
		req.setValorDiaria(lerDecimal("valorDiaria", valorDiaria));
		req.setAgenciaId(lerLong("agenciaId", agenciaId));
		return cadastrar(req);
	}

	/** 
	 * Atualiza os dados cadastrais do veículo. 
	 */
	public VeiculoDTO atualizar(Long id, VeiculoRequestDTO req) {
		exigirCorpo(req);
		CategoriaVeiculo categoria = converterCategoria(req.getCategoria());

		try {
			veiculoEJB.atualizarVeiculo(id, req.getPlaca(), req.getMarca(), req.getModelo(), req.getAno(),
					categoria, req.getValorDiaria(), req.getAgenciaId());
		}
		catch (Exception e) {
			throw NegocioExceptionTranslator.traduzir(e);
		}

		return buscar(id);
	}

	/**
	 * Importa uma lista de veículos (vinda de XML ou JSON) reutilizando os EJBs existentes.
	 * Placas já cadastradas são ignoradas; erros em um item não impedem os demais.
	 */
	public ResultadoImportacaoDTO importar(FrotaImportacaoDTO frota) {
		if (frota == null || frota.getVeiculos() == null || frota.getVeiculos().isEmpty())
			throw new ApiException.RequisicaoInvalida("Nenhum veículo informado para importação.");

		ResultadoImportacaoDTO resultado = new ResultadoImportacaoDTO();
		int indice = 0;

		for (VeiculoImportacaoDTO item : frota.getVeiculos()) {
			indice++;
			if (item == null) {
				resultado.registrarErro("Item #" + indice + ": registro vazio.");
				continue;
			}

			String placaNormalizada = item.getPlaca() == null ? "" : item.getPlaca().replaceAll("[\\s-]", "").toUpperCase();
			String rotulo = placaNormalizada.isBlank() ? "Item #" + indice : "Placa " + placaNormalizada;

			if (!placaNormalizada.isBlank() && consultaFrota.buscarVeiculoPorPlaca(placaNormalizada) != null) {
				resultado.registrarIgnorado(placaNormalizada);
				continue;
			}

			if (item.getAgenciaId() == null) {
				resultado.registrarErro(rotulo + ": informe o agenciaId.");
				continue;
			}

			if (consultaFrota.buscarAgencia(item.getAgenciaId()) == null) {
				resultado.registrarErro(rotulo + ": agência " + item.getAgenciaId() + " não encontrada.");
				continue;
			}

			try {
				CategoriaVeiculo categoria = converterCategoria(item.getCategoria());
				VeiculoDTO criado = veiculoEJB.cadastrarVeiculo(placaNormalizada, item.getMarca(), item.getModelo(),
						item.getAno(), categoria, item.getValorDiaria(), item.getAgenciaId());
				resultado.registrarCriado(criado.getPlaca());
			}
			catch (Exception e) {
				resultado.registrarErro(rotulo + ": " + e.getMessage());
			}
		}

		return resultado;
	}

	private void exigirCorpo(VeiculoRequestDTO req) {
		if (req == null)
			throw new ApiException.RequisicaoInvalida("Corpo da requisição ausente.");
	}

	private Integer lerInteiro(String campo, String valor) {
		if (valor == null || valor.isBlank())
			return null;
		try {
			return Integer.valueOf(valor.trim());
		}
		catch (NumberFormatException e) {
			throw new ApiException.RequisicaoInvalida("Valor inválido para '" + campo + "': " + valor);
		}
	}

	private Long lerLong(String campo, String valor) {
		if (valor == null || valor.isBlank())
			return null;
		try {
			return Long.valueOf(valor.trim());
		}
		catch (NumberFormatException e) {
			throw new ApiException.RequisicaoInvalida("Valor inválido para '" + campo + "': " + valor);
		}
	}

	/** 
	 * Aceita vírgula como separador decimal. 
	 */
	private Double lerDecimal(String campo, String valor) {
		if (valor == null || valor.isBlank())
			return null;
		try {
			return Double.valueOf(valor.trim().replace(',', '.'));
		}
		catch (NumberFormatException e) {
			throw new ApiException.RequisicaoInvalida("Valor inválido para '" + campo + "': " + valor);
		}
	}

	private CategoriaVeiculo converterCategoria(String categoria) {
		if (categoria == null || categoria.isBlank())
			return null;

		try {
			return CategoriaVeiculo.valueOf(categoria.trim().toUpperCase());
		}
		catch (IllegalArgumentException e) {
			throw new ApiException.RequisicaoInvalida(
					"Categoria inválida: " + categoria + ". Valores aceitos: " + Arrays.toString(CategoriaVeiculo.values()));
		}
	}

	private StatusVeiculo converterStatus(String status) {
		if (status == null || status.isBlank())
			return null;

		String valor = status.trim().toUpperCase();

		if (valor.equals("ALUGADO"))
			valor = StatusVeiculo.LOCADO.name();

		try {
			return StatusVeiculo.valueOf(valor);
		}
		catch (IllegalArgumentException e) {
			throw new ApiException.RequisicaoInvalida(
					"Status inválido: " + status + ". Valores aceitos: " + Arrays.toString(StatusVeiculo.values()) + " (ou ALUGADO).");
		}
	}
}