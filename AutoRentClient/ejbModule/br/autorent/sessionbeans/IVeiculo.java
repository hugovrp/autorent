package br.autorent.sessionbeans;

import java.util.List;

import br.autorent.dto.VeiculoDTO;
import br.autorent.modelo.Veiculo;
import br.autorent.modelo.enums.CategoriaVeiculo;
import br.autorent.modelo.enums.StatusVeiculo;

/**
 * Define o contrato de operações de veiculo disponibilizadas pelo backend.
 */
public interface IVeiculo extends ICrud<Veiculo, Long> {

	/**
	 * Busca locações relacionadas a uma agência.
	 * 
	 * @param agenciaId valor utilizado para agenciaId.
	 * @return lista de resultados correspondentes aos critérios informados.
	 */
	List<Veiculo> buscarPorAgencia(Long agenciaId);

	/**
	 * Busca locações pelo status.
	 * 
	 * @param status valor utilizado para status.
	 * @return lista de resultados correspondentes aos critérios informados.
	 */
	List<Veiculo> buscarPorStatus(StatusVeiculo status);

	/**
	 * Busca veículos pela categoria.
	 * 
	 * @param categoria valor utilizado para categoria.
	 * @return lista de resultados correspondentes aos critérios informados.
	 */
	List<Veiculo> buscarPorCategoria(CategoriaVeiculo categoria);

	/**
	 * Busca um veículo pela placa.
	 * 
	 * @param placa valor utilizado para placa.
	 * @return objeto ou resultado correspondente à operação.
	 */
	Veiculo buscarPorPlaca(String placa);

	/**
	 * Busca veículos disponíveis conforme os filtros informados.
	 * 
	 * @param agenciaId valor utilizado para agenciaId.
	 * @param categoria valor utilizado para categoria.
	 * @return lista de resultados correspondentes aos critérios informados.
	 */
	List<Veiculo> buscarDisponiveis(Long agenciaId, CategoriaVeiculo categoria);

	/**
	 * Busca veículos disponíveis em uma agência.
	 * 
	 * @param agenciaId valor utilizado para agenciaId.
	 * @return lista de resultados correspondentes aos critérios informados.
	 */
	List<Veiculo> buscarDisponiveisPorAgencia(Long agenciaId);

	/**
	 * Lista os veículos atualmente alugados.
	 * 
	 * @return lista de resultados correspondentes aos critérios informados.
	 */
	List<Veiculo> buscarAlugados();

	/**
	 * Valida e cadastra um veículo na frota.
	 * 
	 * @param placa valor utilizado para placa.
	 * @param marca valor utilizado para marca.
	 * @param modelo valor utilizado para modelo.
	 * @param ano valor utilizado para ano.
	 * @param categoria valor utilizado para categoria.
	 * @param valorDiaria valor utilizado para valorDiaria.
	 * @param agenciaId valor utilizado para agenciaId.
	 * @return objeto ou resultado correspondente à operação.
	 */
	VeiculoDTO cadastrarVeiculo(String placa, String marca, String modelo, Integer ano, CategoriaVeiculo categoria, Double valorDiaria, Long agenciaId) throws Exception;

	/**
	 * Valida e atualiza os dados cadastrais de um veículo (o status não é alterado).
	 * 
	 * @param id identificador do veículo.
	 * @param placa nova placa.
	 * @param marca nova marca.
	 * @param modelo novo modelo.
	 * @param ano novo ano.
	 * @param categoria nova categoria.
	 * @param valorDiaria novo valor da diária.
	 * @param agenciaId agência à qual o veículo pertence.
	 * @return o veículo atualizado.
	 * @throws Exception se o veículo ou a agência não existirem, a placa pertencer a outro veículo ou algum dado for inválido.
	 */
	VeiculoDTO atualizarVeiculo(Long id, String placa, String marca, String modelo, Integer ano, CategoriaVeiculo categoria, Double valorDiaria, Long agenciaId) throws Exception;

	/**
	 * Altera o status operacional de um veículo respeitando as regras de transição
	 * (apenas {@code DISPONIVEL <-> MANUTENCAO}; alterações de/para {@code LOCADO} ocorrem apenas via locação).
	 *
	 * @param veiculoId identificador do veículo.
	 * @param novoStatus novo status desejado.
	 * @return o veículo atualizado.
	 * @throws Exception se o veículo não existir ou a transição não for permitida.
	 */
	VeiculoDTO alterarStatus(Long veiculoId, StatusVeiculo novoStatus) throws Exception;
}