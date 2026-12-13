package br.autorent.sessionbeans;

import java.util.List;

import br.autorent.dto.AgenciaDTO;
import br.autorent.dto.LocacaoDTO;
import br.autorent.dto.VeiculoDTO;
import br.autorent.modelo.enums.CategoriaVeiculo;
import br.autorent.modelo.enums.StatusLocacao;
import br.autorent.modelo.enums.StatusVeiculo;

/**
 * Define o contrato de operações de consultafrota disponibilizadas pelo backend.
 */
public interface IConsultaFrota {

	/**
	 * Consulta os veículos da frota com filtros combináveis (qualquer um pode ser nulo).
	 *
	 * @param agenciaId filtro opcional de agência.
	 * @param status filtro opcional de status.
	 * @param categoria filtro opcional de categoria.
	 * @return lista de veículos que atendem aos filtros.
	 */
	List<VeiculoDTO> consultarFrota(Long agenciaId, StatusVeiculo status, CategoriaVeiculo categoria);

	/**
	 * Busca um veículo pelo identificador, já com os dados da agência.
	 *
	 * @param id identificador do veículo.
	 * @return o veículo, ou null se não existir.
	 */
	VeiculoDTO buscarVeiculo(Long id);

	/**
	 * Busca um veículo pela placa (ignorando espaços, hífen e caixa), já com os dados da agência.
	 *
	 * @param placa placa do veículo.
	 * @return o veículo, ou null se não existir.
	 */
	VeiculoDTO buscarVeiculoPorPlaca(String placa);

	/**
	 * Busca uma agência pelo identificador.
	 *
	 * @param id identificador da agência.
	 * @return a agência, ou null se não existir.
	 */
	AgenciaDTO buscarAgencia(Long id);

	/**
	 * Lista as agências cadastradas.
	 * 
	 * @return lista de resultados correspondentes aos critérios informados.
	 */
	List<AgenciaDTO> listarAgencias();

	/**
	 * Consulta os veículos da frota conforme os filtros informados.
	 * 
	 * @param agenciaId valor utilizado para agenciaId.
	 * @param status valor utilizado para status.
	 * @return lista de resultados correspondentes aos critérios informados.
	 */
	List<VeiculoDTO> consultarFrota(Long agenciaId, StatusVeiculo status);

	/**
	 * Consulta as locações conforme os filtros informados.
	 * 
	 * @param status valor utilizado para status.
	 * @param agenciaId valor utilizado para agenciaId.
	 * @return lista de resultados correspondentes aos critérios informados.
	 */
	List<LocacaoDTO> consultarLocacoes(StatusLocacao status, Long agenciaId);

	/**
	 * Busca uma locação pelo identificador, já com cliente, veículo e agências.
	 *
	 * @param id identificador da locação.
	 * @return a locação, ou null se não existir.
	 */
	LocacaoDTO buscarLocacao(Long id);

	/**
	 * Lista as locações de um cliente, com cliente, veículo e agências já carregados.
	 *
	 * @param clienteId identificador do cliente.
	 * @param status filtro opcional de status (null = todas).
	 * @return lista de locações do cliente (vazia se não houver).
	 */
	List<LocacaoDTO> consultarLocacoesCliente(Long clienteId, StatusLocacao status);
}