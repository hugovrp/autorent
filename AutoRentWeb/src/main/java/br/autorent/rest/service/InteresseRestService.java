package br.autorent.rest.service;

import java.util.Arrays;
import java.util.List;

import br.autorent.modelo.InteresseDisponibilidade;
import br.autorent.modelo.enums.CategoriaVeiculo;
import br.autorent.rest.dto.InteresseRequestDTO;
import br.autorent.rest.exception.ApiException;
import br.autorent.rest.exception.NegocioExceptionTranslator;
import br.autorent.sessionbeans.IInteresse;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/**
 * Service REST de interesses por disponibilidade de veículos.
 */
@Stateless
public class InteresseRestService {

	@EJB
	private IInteresse interesseEJB;

	public InteresseDisponibilidade cadastrar(InteresseRequestDTO req) {
		if (req == null)
			throw new ApiException.RequisicaoInvalida("Corpo da requisição ausente.");

		CategoriaVeiculo categoria = converterCategoria(req.getCategoria());

		try {
			return interesseEJB.cadastrarInteresse(req.getUsuarioId(), req.getAgenciaId(), categoria,
					req.getDataRetirada(), req.getDataPrevDevolucao());
		}
		catch (Exception e) {
			throw NegocioExceptionTranslator.traduzir(e);
		}
	}

	public List<InteresseDisponibilidade> listar(Long agenciaId, String categoria) {
		if (agenciaId != null && categoria != null && !categoria.isBlank())
			return interesseEJB.buscarPorAgenciaECategoria(agenciaId, converterCategoria(categoria));

		return interesseEJB.buscarTodos();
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
}