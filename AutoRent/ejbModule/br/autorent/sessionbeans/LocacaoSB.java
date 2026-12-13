package br.autorent.sessionbeans;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import br.autorent.dto.LocacaoDTO;
import br.autorent.dto.LocacaoEmAtrasoMessage;
import br.autorent.dto.VeiculoDisponivelMessage;
import br.autorent.modelo.Agencia;
import br.autorent.modelo.Locacao;
import br.autorent.modelo.Veiculo;
import br.autorent.modelo.enums.CategoriaVeiculo;
import br.autorent.modelo.enums.StatusLocacao;
import br.autorent.modelo.enums.StatusVeiculo;
import jakarta.ejb.EJB;
import jakarta.ejb.Remote;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;

/**
 * Gerencia locações, retiradas, devoluções e cancelamentos.
 */
@Stateless
@Remote(ILocacao.class)
public class LocacaoSB extends CrudBean<Locacao, Long> implements ILocacao {
	
	private static final Logger LOG = Logger.getLogger(LocacaoSB.class.getName());
	
	@EJB
	private IStatusFrota statusFrota;

	@EJB
	private NotificacaoProdutorSB notificacaoProdutor;
	
	/**
	 * Ação executada sobre uma locação dentro da transação de {@link LocacaoSB#alterar}.
	 */
	@FunctionalInterface
	private interface AcaoLocacao {
		void executar(EntityManager em, Locacao locacao, Veiculo veiculo);
	}
	
    public LocacaoSB() { 
    	super(Locacao.class); 
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param clienteId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override 
    public List<Locacao> buscarPorCliente(Long clienteId) {
    	return executarConsultaPorId("select l from Locacao l where l.cliente.id = :id order by l.dataRetirada desc", clienteId);
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param clienteId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override
    public List<Locacao> buscarPorClienteCompleto(Long clienteId) {
    	if (clienteId == null)
        	return List.of();

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	return em.createQuery("select l from Locacao l join fetch l.veiculo join fetch l.agenciaRetirada join fetch l.agenciaDevolucao "
        			+ "where l.cliente.id = :clienteId order by l.dataRetirada desc", Locacao.class)
        			.setParameter("clienteId", clienteId).getResultList();
        }
        finally {
        	em.close();
        }
    }
    
    /**
     * Registra a retirada: exige locação RESERVADA e veículo DISPONIVEL; grava a data efetiva da retirada,
     * muda a locação para ATIVA e o veículo para LOCADO.
     * 
     * @param locacaoId parâmetro utilizado na operação.
     */
    @Override
    public void registrarRetirada(Long locacaoId) {
        alterar(locacaoId, StatusLocacao.RESERVADA, (em, l, v) -> {
            if (v.getStatus() != StatusVeiculo.DISPONIVEL)
                throw new IllegalStateException("O veículo não está disponível para retirada.");
            
            l.setStatus(StatusLocacao.ATIVA);
            l.setDataRetiradaEfetiva(LocalDate.now());
            v.setStatus(StatusVeiculo.LOCADO);
        });
    }
    
    /**
     * Registra a operação informada.
     * 
     * @param locacaoId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override
    public LocacaoDTO registrarRetiradaAtendimento(Long locacaoId) throws Exception {
        try {
            registrarRetirada(locacaoId);
        }
        catch (IllegalArgumentException | IllegalStateException e) {
            throw new Exception(e.getMessage());
        }

        return carregarDTO(locacaoId);
    }
    
    /**
     * Registra a operação informada.
     * 
     * @param locacaoId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override
    public LocacaoDTO registrarDevolucaoAtendimento(Long locacaoId) throws Exception {
        return registrarDevolucaoAtendimento(locacaoId, null);
    }
    
    /**
     * Registra a devolução informando a agência onde o veículo foi efetivamente entregue.
     * 
     * @param locacaoId identificador da locação.
     * @param agenciaDevolucaoId agência efetiva (opcional; se nula, usa a prevista na reserva).
     * @return a locação atualizada.
     */
    @Override
    public LocacaoDTO registrarDevolucaoAtendimento(Long locacaoId, Long agenciaDevolucaoId) throws Exception {
        try {
            devolver(locacaoId, agenciaDevolucaoId);
        }
        catch (IllegalArgumentException | IllegalStateException e) {
            throw new Exception(e.getMessage());
        }

        return carregarDTO(locacaoId);
    }
    
    /**
     * Converte os dados da locação para o objeto de transferência correspondente.
     * 
     * @param locacaoId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    private LocacaoDTO carregarDTO(Long locacaoId) {
        EntityManager em = JPAUtil.createEntityManager();

        try {
            Locacao l = em.createQuery("select l from Locacao l join fetch l.cliente join fetch l.veiculo "
                    + "join fetch l.agenciaRetirada join fetch l.agenciaDevolucao where l.id = :id", Locacao.class)
                    .setParameter("id", locacaoId).getSingleResult();

            return LocacaoDTO.de(l);
        }
        finally {
        	em.close();
        }
    }
    
    /**
     * Registra a devolução na agência prevista na reserva.
     * 
     * @param locacaoId parâmetro utilizado na operação.
     */
    @Override
    public void registrarDevolucao(Long locacaoId) {
        devolver(locacaoId, null);
    }
    
    /**
     * Devolução: exige locação ATIVA; finaliza a locação, grava a data efetiva da devolução,
     * deixa o veículo DISPONIVEL, transfere o veículo para a agência de devolução e, se não havia
     * nenhum veículo disponível dessa categoria na agência de destino, aciona o produtor JMS.
     * 
     * @param locacaoId identificador da locação.
     * @param agenciaDevolucaoId agência efetiva (opcional).
     */
    private void devolver(Long locacaoId, Long agenciaDevolucaoId) {
        final VeiculoDisponivelMessage[] evento = new VeiculoDisponivelMessage[1];
        final CategoriaVeiculo[] categoriaEvento = new CategoriaVeiculo[1];
        final boolean[] haviaDisponivelAntes = new boolean[1];

        alterar(locacaoId, StatusLocacao.ATIVA, (em, l, v) -> {
            if (agenciaDevolucaoId != null && !agenciaDevolucaoId.equals(l.getAgenciaDevolucao().getId())) {
                Agencia agencia = em.find(Agencia.class, agenciaDevolucaoId);

                if (agencia == null)
                    throw new IllegalArgumentException("Agência de devolução não encontrada: " + agenciaDevolucaoId);

                l.setAgenciaDevolucao(agencia);
            }

            Agencia agenciaDestino = l.getAgenciaDevolucao();
            Long disponiveisAntes = em.createQuery(
                    "select count(x) from Veiculo x where x.agencia.id = :agenciaId and x.categoria = :categoria and x.status = :status",
                    Long.class)
                    .setParameter("agenciaId", agenciaDestino.getId())
                    .setParameter("categoria", v.getCategoria())
                    .setParameter("status", StatusVeiculo.DISPONIVEL)
                    .getSingleResult();

            haviaDisponivelAntes[0] = disponiveisAntes > 0;
            categoriaEvento[0] = v.getCategoria();
            evento[0] = new VeiculoDisponivelMessage(
                    VeiculoDisponivelMessage.TIPO_EVENTO,
                    v.getId(),
                    v.getPlaca(),
                    v.getMarca(),
                    v.getModelo(),
                    v.getCategoria().name(),
                    agenciaDestino.getId(),
                    LocalDateTime.now().toString());

            l.setStatus(StatusLocacao.FINALIZADA);
            l.setDataDevolucao(LocalDate.now());
            v.setStatus(StatusVeiculo.DISPONIVEL);
            v.setAgencia(agenciaDestino); 
        });

        try {
            notificacaoProdutor.publicarDisponibilidadeSeNecessario(evento[0], haviaDisponivelAntes[0], categoriaEvento[0]);
        }
        catch (Exception e) {
            LOG.warning("Não foi possível disparar notificação de disponibilidade: " + e.getMessage());
        }
    }
    
    /**
     * Cancela a operação informada.
     * 
     * @param locacaoId parâmetro utilizado na operação.
     */
    @Override
    public void cancelar(Long locacaoId) {
        alterar(locacaoId, StatusLocacao.RESERVADA, (em, l, v) -> l.setStatus(StatusLocacao.CANCELADA));
    }

    /**
     * Verifica locações ativas com data prevista de devolução vencida (e ainda não notificadas),
     * marca-as como notificadas e publica uma mensagem JMS para cada ocorrência.
     */
    @Override
    public int verificarAtrasos() {
        EntityManager em = JPAUtil.createEntityManager();
        List<LocacaoEmAtrasoMessage> mensagens = new ArrayList<>();
        LocalDate hoje = LocalDate.now();

        try {
            em.getTransaction().begin();

            List<Locacao> atrasadas = em.createQuery(
                    "select l from Locacao l join fetch l.cliente join fetch l.veiculo "
                            + "where l.status = :status and l.dataDevolucao is null "
                            + "and l.dataPrevDevolucao < :hoje "
                            + "and (l.atrasoNotificado is null or l.atrasoNotificado = false)",
                    Locacao.class)
                    .setParameter("status", StatusLocacao.ATIVA)
                    .setParameter("hoje", hoje)
                    .getResultList();

            for (Locacao l : atrasadas) {
                long diasEmAtraso = ChronoUnit.DAYS.between(l.getDataPrevDevolucao(), hoje);
                mensagens.add(new LocacaoEmAtrasoMessage(
                        LocacaoEmAtrasoMessage.TIPO_EVENTO,
                        l.getCliente().getId(),
                        l.getId(),
                        l.getVeiculo().getId(),
                        l.getVeiculo().getPlaca(),
                        l.getDataPrevDevolucao().toString(),
                        diasEmAtraso));
                l.setAtrasoNotificado(Boolean.TRUE);
            }

            em.getTransaction().commit();
        }
        finally {
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();
            em.close();
        }

        for (LocacaoEmAtrasoMessage msg : mensagens) {
            try {
                notificacaoProdutor.publicarAtraso(msg);
            }
            catch (Exception e) {
                LOG.warning("Não foi possível disparar notificação de atraso da locação " + msg.locacaoId() + ": " + e.getMessage());
            }
        }

        return mensagens.size();
    }
    
    /**
     * Altera os dados ou o estado da locação dentro de uma transação, validando o status esperado.
     * Após o commit, atualiza os indicadores da frota (StatusFrotaSB).
     * 
     * @param id parâmetro utilizado na operação.
     * @param statusEsperado parâmetro utilizado na operação.
     * @param acao parâmetro utilizado na operação.
     */
    private void alterar(Long id, StatusLocacao statusEsperado, AcaoLocacao acao) {
        if (id == null)
        	throw new IllegalArgumentException("Informe a locação.");

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	em.getTransaction().begin();
        	Locacao l = em.find(Locacao.class, id);

        	if (l == null)
        		throw new IllegalArgumentException("Locação não encontrada.");

        	if (l.getStatus() != statusEsperado)
        		throw new IllegalStateException("A locação precisa estar com status " + statusEsperado + " para esta operação.");

        	acao.executar(em, l, l.getVeiculo());
        	em.getTransaction().commit();
        }
        finally {
        	if (em.getTransaction().isActive())
        		em.getTransaction().rollback();
        	em.close();
        }

        atualizarIndicadores();
    }
    
    /**
     * Recalcula o cache de indicadores da frota; uma falha aqui nunca interrompe a operação principal.
     */
    private void atualizarIndicadores() {
        try {
        	statusFrota.atualizarCache();
        }
        catch (Exception e) {
        	LOG.warning("Não foi possível atualizar os indicadores da frota: " + e.getMessage());
        }
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param veiculoId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override 
    public List<Locacao> buscarPorVeiculo(Long veiculoId) {
        return executarConsultaPorId("select l from Locacao l where l.veiculo.id = :id order by l.dataRetirada desc", veiculoId);
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param agenciaId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override 
    public List<Locacao> buscarPorAgencia(Long agenciaId) {
        return executarConsultaPorId("select l from Locacao l where l.agenciaRetirada.id = :id or l.agenciaDevolucao.id = :id order by l.dataRetirada desc", agenciaId);
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param status parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override 
    public List<Locacao> buscarPorStatus(StatusLocacao status) {
        if (status == null) 
        	return List.of();
        
        EntityManager em = JPAUtil.createEntityManager();
        
        try { 
        	return em.createQuery("select l from Locacao l where l.status = :status order by l.dataRetirada desc", Locacao.class)
                .setParameter("status", status).getResultList(); 
        }
        finally { 
        	em.close(); 
        }
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param clienteId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override
    public List<Locacao> buscarAtivasPorCliente(Long clienteId) {
        if (clienteId == null)
        	return List.of();

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	return em.createQuery("select l from Locacao l join fetch l.cliente c join fetch l.veiculo "
        			+ "join fetch l.agenciaRetirada join fetch l.agenciaDevolucao where c.id = :clienteId and l.status = :status "
        			+ "order by l.dataRetirada desc", Locacao.class)
        			.setParameter("clienteId", clienteId).setParameter("status", StatusLocacao.ATIVA).getResultList();
        }
        finally {
        	em.close();
        }
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param categoria parâmetro utilizado na operação.
     * @param status parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override
    public List<Locacao> buscarPorCategoriaEStatus(CategoriaVeiculo categoria, StatusLocacao status) {
        if (categoria == null || status == null)
        	return List.of();

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	return em.createQuery("select l from Locacao l join fetch l.veiculo v join fetch l.cliente "
        			+ "join fetch l.agenciaRetirada join fetch l.agenciaDevolucao where v.categoria = :categoria and l.status = :status "
        			+ "order by l.dataRetirada desc", Locacao.class)
        			.setParameter("categoria", categoria).setParameter("status", status).getResultList();
        }
        finally {
        	em.close();
        }
    }
    
    /**
     * Executa a consulta da locação identificada pelo código informado.
     * 
     * @param jpql parâmetro utilizado na operação.
     * @param id parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    private List<Locacao> executarConsultaPorId(String jpql, Long id) {
        if (id == null) 
        	return List.of();
        
        EntityManager em = JPAUtil.createEntityManager();
        
        try { 
        	return em.createQuery(jpql, Locacao.class).setParameter("id", id).getResultList(); 
        }
        finally { 
        	em.close(); 
        }
    }
}