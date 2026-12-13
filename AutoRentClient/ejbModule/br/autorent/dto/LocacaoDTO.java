package br.autorent.dto;

import java.io.Serializable;
import java.time.LocalDate;

import br.autorent.modelo.Locacao;
import br.autorent.modelo.enums.StatusLocacao;

/**
 * Objeto de transferência de dados (LocacaoDTO) utilizado pela aplicação cliente.
 */
public class LocacaoDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	private final Long id;
	private final Long clienteId;
	private final String clienteNome;
	private final String clienteCpf;
	private final Long veiculoId;
	private final String veiculoMarca;
	private final String veiculoModelo;
	private final String veiculoPlaca;
	private final Long agenciaRetiradaId;
	private final String agenciaRetiradaNome;
	private final Long agenciaDevolucaoId;
	private final String agenciaDevolucaoNome;
	private final LocalDate dataRetirada;
	private final LocalDate dataPrevDevolucao;
	private final LocalDate dataRetiradaEfetiva;
	private final LocalDate dataDevolucao;
	private final Double valorTotal;
	private final StatusLocacao status;
	private final boolean atrasada;

	/**
	 * Construtor original (mantido por compatibilidade com o Desktop e o JSF); os ids ficam nulos.
	 */
	public LocacaoDTO(Long id, String clienteNome, String clienteCpf, String veiculoMarca, String veiculoModelo,
			String veiculoPlaca, String agenciaRetiradaNome, String agenciaDevolucaoNome, LocalDate dataRetirada,
			LocalDate dataPrevDevolucao, LocalDate dataDevolucao, Double valorTotal, StatusLocacao status, boolean atrasada) {
		this(id, null, clienteNome, clienteCpf, null, veiculoMarca, veiculoModelo, veiculoPlaca, null, agenciaRetiradaNome,
				null, agenciaDevolucaoNome, dataRetirada, dataPrevDevolucao, null, dataDevolucao, valorTotal, status, atrasada);
	}

	/**
	 * Construtor completo, com os identificadores das associações.
	 */
	public LocacaoDTO(Long id, Long clienteId, String clienteNome, String clienteCpf, Long veiculoId, String veiculoMarca,
			String veiculoModelo, String veiculoPlaca, Long agenciaRetiradaId, String agenciaRetiradaNome,
			Long agenciaDevolucaoId, String agenciaDevolucaoNome, LocalDate dataRetirada, LocalDate dataPrevDevolucao,
			LocalDate dataRetiradaEfetiva, LocalDate dataDevolucao, Double valorTotal, StatusLocacao status, boolean atrasada) {
		this.id = id;
		this.clienteId = clienteId;
		this.clienteNome = clienteNome;
		this.clienteCpf = clienteCpf;
		this.veiculoId = veiculoId;
		this.veiculoMarca = veiculoMarca;
		this.veiculoModelo = veiculoModelo;
		this.veiculoPlaca = veiculoPlaca;
		this.agenciaRetiradaId = agenciaRetiradaId;
		this.agenciaRetiradaNome = agenciaRetiradaNome;
		this.agenciaDevolucaoId = agenciaDevolucaoId;
		this.agenciaDevolucaoNome = agenciaDevolucaoNome;
		this.dataRetirada = dataRetirada;
		this.dataPrevDevolucao = dataPrevDevolucao;
		this.dataRetiradaEfetiva = dataRetiradaEfetiva;
		this.dataDevolucao = dataDevolucao;
		this.valorTotal = valorTotal;
		this.status = status;
		this.atrasada = atrasada;
	}

	/**
	 * Monta o DTO a partir de uma locação cujas associações (cliente, veículo e agências) já foram carregadas
	 * (join fetch ou em.find dentro do mesmo EntityManager). A flag "atrasada" é calculada aqui.
	 *
	 * @param l locação com associações carregadas.
	 * @return DTO completo.
	 */
	public static LocacaoDTO de(Locacao l) {
		boolean atrasada = l.getStatus() == StatusLocacao.ATIVA && l.getDataPrevDevolucao() != null
				&& l.getDataPrevDevolucao().isBefore(LocalDate.now());

		return new LocacaoDTO(l.getId(),
				l.getCliente().getId(), l.getCliente().getNome(), l.getCliente().getCpf(),
				l.getVeiculo().getId(), l.getVeiculo().getMarca(), l.getVeiculo().getModelo(), l.getVeiculo().getPlaca(),
				l.getAgenciaRetirada().getId(), l.getAgenciaRetirada().getNome(),
				l.getAgenciaDevolucao().getId(), l.getAgenciaDevolucao().getNome(),
				l.getDataRetirada(), l.getDataPrevDevolucao(), l.getDataRetiradaEfetiva(), l.getDataDevolucao(),
				l.getValorTotal(), l.getStatus(), atrasada);
	}

	public Long getId() {
		return id;
	}

	public Long getClienteId() {
		return clienteId;
	}

	public String getClienteNome() {
		return clienteNome;
	}

	public String getClienteCpf() {
		return clienteCpf;
	}

	public Long getVeiculoId() {
		return veiculoId;
	}

	public String getVeiculoMarca() {
		return veiculoMarca;
	}

	public String getVeiculoModelo() {
		return veiculoModelo;
	}

	public String getVeiculoPlaca() {
		return veiculoPlaca;
	}

	public Long getAgenciaRetiradaId() {
		return agenciaRetiradaId;
	}

	public String getAgenciaRetiradaNome() {
		return agenciaRetiradaNome;
	}

	public Long getAgenciaDevolucaoId() {
		return agenciaDevolucaoId;
	}

	public String getAgenciaDevolucaoNome() {
		return agenciaDevolucaoNome;
	}

	public LocalDate getDataRetirada() {
		return dataRetirada;
	}

	public LocalDate getDataPrevDevolucao() {
		return dataPrevDevolucao;
	}

	public LocalDate getDataRetiradaEfetiva() {
		return dataRetiradaEfetiva;
	}

	public LocalDate getDataDevolucao() {
		return dataDevolucao;
	}

	public Double getValorTotal() {
		return valorTotal;
	}

	public StatusLocacao getStatus() {
		return status;
	}

	public boolean isAtrasada() {
		return atrasada;
	}
}