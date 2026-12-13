package br.autorent.sessionbeans;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.autorent.dto.AgenciaDTO;
import br.autorent.dto.LocacaoDTO;
import br.autorent.dto.VeiculoDTO;
import br.autorent.modelo.Agencia;
import br.autorent.modelo.Locacao;
import br.autorent.modelo.Veiculo;
import br.autorent.modelo.enums.CategoriaVeiculo;
import br.autorent.modelo.enums.StatusLocacao;
import br.autorent.modelo.enums.StatusVeiculo;
import jakarta.ejb.Remote;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;

/**
 * Disponibiliza consultas consolidadas sobre a frota e as locações.
 */
@Stateless
@Remote(IConsultaFrota.class)
public class ConsultaFrotaSB implements IConsultaFrota {

	/** Trecho comum das consultas de locação: carrega todas as associações LAZY de uma vez. */
	private static final String SELECT_LOCACAO_COMPLETA = "select l from Locacao l join fetch l.cliente c join fetch l.veiculo "
			+ "join fetch l.agenciaRetirada ar join fetch l.agenciaDevolucao ad ";
	
    /**
     * Lista os registros disponíveis.
     * 
     * @return resultado da operação.
     */
    @Override
    public List<AgenciaDTO> listarAgencias() {
        EntityManager em = JPAUtil.createEntityManager();

        try {
            List<AgenciaDTO> lista = new ArrayList<>();

            for (Agencia a : em.createQuery("select a from Agencia a order by a.nome", Agencia.class).getResultList())
            	lista.add(new AgenciaDTO(a.getId(), a.getNome(), a.getCidade(), a.getEndereco(), a.getTelefone()));

            return lista;
        }
        finally {
        	em.close();
        }
    }
    
    /**
     * Consulta informações relacionadas aos critérios informados.
     * 
     * @param agenciaId parâmetro utilizado na operação.
     * @param status parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override
    public List<VeiculoDTO> consultarFrota(Long agenciaId, StatusVeiculo status) {
        return consultarFrota(agenciaId, status, null);
    }

    /**
     * Busca um veículo pelo identificador, já com os dados da agência.
     *
     * @param id identificador do veículo.
     * @return o veículo, ou null se não existir.
     */
    @Override
    public VeiculoDTO buscarVeiculo(Long id) {
        if (id == null)
        	return null;

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	List<Veiculo> encontrados = em.createQuery("select v from Veiculo v join fetch v.agencia where v.id = :id", Veiculo.class)
        			.setParameter("id", id).getResultList();

        	return encontrados.isEmpty() ? null : montarVeiculoDTO(em, encontrados.get(0));
        }
        finally {
        	em.close();
        }
    }

    /**
     * Busca um veículo pela placa (normalizada), já com os dados da agência.
     *
     * @param placa placa do veículo.
     * @return o veículo, ou null se não existir.
     */
    @Override
    public VeiculoDTO buscarVeiculoPorPlaca(String placa) {
        if (placa == null || placa.isBlank())
        	return null;

        String placaNormalizada = placa.replaceAll("[\\s-]", "").toUpperCase();
        EntityManager em = JPAUtil.createEntityManager();

        try {
        	List<Veiculo> encontrados = em.createQuery("select v from Veiculo v join fetch v.agencia where upper(v.placa) = :placa", Veiculo.class)
        			.setParameter("placa", placaNormalizada).setMaxResults(1).getResultList();

        	return encontrados.isEmpty() ? null : montarVeiculoDTO(em, encontrados.get(0));
        }
        finally {
        	em.close();
        }
    }

    private VeiculoDTO montarVeiculoDTO(EntityManager em, Veiculo v) {
        List<LocalDate> devolucoes = em.createQuery("select l.dataPrevDevolucao from Locacao l "
        		+ "where l.veiculo.id = :id and l.status = :status", LocalDate.class)
        		.setParameter("id", v.getId()).setParameter("status", StatusLocacao.ATIVA).setMaxResults(1).getResultList();

        LocalDate devolucaoPrevista = devolucoes.isEmpty() ? null : devolucoes.get(0);
        return new VeiculoDTO(v.getId(), v.getPlaca(), v.getMarca(), v.getModelo(), v.getAno(), v.getCategoria(),
        		v.getValorDiaria(), v.getStatus(), v.getAgencia().getId(), v.getAgencia().getNome(),
        		v.getStatus() == StatusVeiculo.DISPONIVEL, devolucaoPrevista);
    }

    /**
     * Busca uma agência pelo identificador.
     *
     * @param id identificador da agência.
     * @return a agência, ou null se não existir.
     */
    @Override
    public AgenciaDTO buscarAgencia(Long id) {
        if (id == null)
        	return null;

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	Agencia a = em.find(Agencia.class, id);
        	return a == null ? null : new AgenciaDTO(a.getId(), a.getNome(), a.getCidade(), a.getEndereco(), a.getTelefone());
        }
        finally {
        	em.close();
        }
    }

    /**
     * Consulta os veículos da frota com filtros combináveis (qualquer um pode ser nulo).
     *
     * @param agenciaId filtro opcional de agência.
     * @param status filtro opcional de status.
     * @param categoria filtro opcional de categoria.
     * @return lista de veículos que atendem aos filtros.
     */
    @Override
    public List<VeiculoDTO> consultarFrota(Long agenciaId, StatusVeiculo status, CategoriaVeiculo categoria) {
        EntityManager em = JPAUtil.createEntityManager();

        try {
            String jpql = "select v from Veiculo v join fetch v.agencia a where 1 = 1";

            if (agenciaId != null)
            	jpql += " and a.id = :agenciaId";

            if (status != null)
            	jpql += " and v.status = :status";

            if (categoria != null)
            	jpql += " and v.categoria = :categoria";

            var consulta = em.createQuery(jpql + " order by a.nome, v.marca, v.modelo", Veiculo.class);

            if (agenciaId != null)
            	consulta.setParameter("agenciaId", agenciaId);

            if (status != null)
            	consulta.setParameter("status", status);

            if (categoria != null)
            	consulta.setParameter("categoria", categoria);

            // data prevista de devolução do veículo que está em locação ativa
            Map<Long, LocalDate> devolucoes = new HashMap<>();
            for (Object[] linha : em.createQuery("select l.veiculo.id, l.dataPrevDevolucao from Locacao l where l.status = :status", Object[].class)
                    .setParameter("status", StatusLocacao.ATIVA).getResultList())
            	devolucoes.put((Long) linha[0], (LocalDate) linha[1]);

            List<VeiculoDTO> frota = new ArrayList<>();

            for (Veiculo v : consulta.getResultList()) {
            	boolean disponivel = v.getStatus() == StatusVeiculo.DISPONIVEL;
            	frota.add(new VeiculoDTO(v.getId(), v.getPlaca(), v.getMarca(), v.getModelo(), v.getAno(), v.getCategoria(),
            			v.getValorDiaria(), v.getStatus(), v.getAgencia().getId(), v.getAgencia().getNome(), disponivel,
            			devolucoes.get(v.getId())));
            }
            return frota;
        }
        finally {
        	em.close();
        }
    }
    
    /**
     * Consulta informações relacionadas aos critérios informados.
     * 
     * @param status parâmetro utilizado na operação.
     * @param agenciaId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override
    public List<LocacaoDTO> consultarLocacoes(StatusLocacao status, Long agenciaId) {
        EntityManager em = JPAUtil.createEntityManager();

        try {
            String jpql = SELECT_LOCACAO_COMPLETA + "where 1 = 1";

            if (status != null)
            	jpql += " and l.status = :status";

            if (agenciaId != null)
            	jpql += " and (ar.id = :agenciaId or ad.id = :agenciaId)";

            var consulta = em.createQuery(jpql + " order by l.dataPrevDevolucao, l.id", Locacao.class);

            if (status != null)
            	consulta.setParameter("status", status);

            if (agenciaId != null)
            	consulta.setParameter("agenciaId", agenciaId);

            List<LocacaoDTO> lista = new ArrayList<>();

            for (Locacao l : consulta.getResultList())
            	lista.add(LocacaoDTO.de(l));

            return lista;
        }
        finally {
        	em.close();
        }
    }

    /**
     * Busca uma locação pelo identificador, já com cliente, veículo e agências.
     *
     * @param id identificador da locação.
     * @return a locação, ou null se não existir.
     */
    @Override
    public LocacaoDTO buscarLocacao(Long id) {
        if (id == null)
        	return null;

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	List<Locacao> encontradas = em.createQuery(SELECT_LOCACAO_COMPLETA + "where l.id = :id", Locacao.class)
        			.setParameter("id", id).getResultList();

        	return encontradas.isEmpty() ? null : LocacaoDTO.de(encontradas.get(0));
        }
        finally {
        	em.close();
        }
    }

    /**
     * Lista as locações de um cliente, com cliente, veículo e agências já carregados.
     *
     * @param clienteId identificador do cliente.
     * @param status filtro opcional de status (null = todas).
     * @return lista de locações do cliente (vazia se não houver).
     */
    @Override
    public List<LocacaoDTO> consultarLocacoesCliente(Long clienteId, StatusLocacao status) {
        if (clienteId == null)
        	return List.of();

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	String jpql = SELECT_LOCACAO_COMPLETA + "where c.id = :clienteId";

        	if (status != null)
        		jpql += " and l.status = :status";

        	var consulta = em.createQuery(jpql + " order by l.dataRetirada desc, l.id desc", Locacao.class)
        			.setParameter("clienteId", clienteId);

        	if (status != null)
        		consulta.setParameter("status", status);

        	List<LocacaoDTO> lista = new ArrayList<>();

        	for (Locacao l : consulta.getResultList())
        		lista.add(LocacaoDTO.de(l));

        	return lista;
        }
        finally {
        	em.close();
        }
    }
}