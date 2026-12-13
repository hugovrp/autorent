package br.autorent.sessionbeans;

import java.time.LocalDate;
import java.util.List;

import br.autorent.modelo.InteresseDisponibilidade;
import br.autorent.modelo.enums.CategoriaVeiculo;

/**
 * Define o contrato de operações de interesse por disponibilidade de veículos.
 */
public interface IInteresse extends ICrud<InteresseDisponibilidade, Long> {

	/**
	 * Valida e cadastra o interesse de um cliente em uma categoria/agência sem veículos disponíveis.
	 *
	 * @param usuarioId identificador do cliente interessado.
	 * @param agenciaId identificador da agência desejada.
	 * @param categoria categoria do veículo desejada.
	 * @param dataRetirada data prevista de retirada.
	 * @param dataPrevDevolucao data prevista de devolução.
	 * @return interesse cadastrado.
	 * @throws Exception se algum dado for inválido, cliente/agência não existir ou já houver veículo disponível.
	 */
	InteresseDisponibilidade cadastrarInteresse(Long usuarioId, Long agenciaId, CategoriaVeiculo categoria,
			LocalDate dataRetirada, LocalDate dataPrevDevolucao) throws Exception;

	/**
	 * Lista os interesses ativos (ainda não vencidos) para uma agência e categoria.
	 *
	 * @param agenciaId identificador da agência.
	 * @param categoria categoria do veículo.
	 * @return lista de interesses ativos ordenados pela data de inscrição.
	 */
	List<InteresseDisponibilidade> buscarPorAgenciaECategoria(Long agenciaId, CategoriaVeiculo categoria);

	/**
	 * Verifica se existe pelo menos um interesse ativo para a agência e categoria informadas.
	 *
	 * @param agenciaId identificador da agência.
	 * @param categoria categoria do veículo.
	 * @return {@code true} se houver pelo menos um interessado ativo.
	 */
	boolean existeInteressado(Long agenciaId, CategoriaVeiculo categoria);
}