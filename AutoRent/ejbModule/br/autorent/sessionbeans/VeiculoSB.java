package br.autorent.sessionbeans;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

import br.autorent.dto.VeiculoDTO;
import br.autorent.dto.VeiculoDisponivelMessage;
import br.autorent.modelo.Agencia;
import br.autorent.modelo.Veiculo;
import br.autorent.modelo.enums.CategoriaVeiculo;
import br.autorent.modelo.enums.StatusVeiculo;
import jakarta.ejb.EJB;
import jakarta.ejb.Remote;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;

/**
 * Serviço de cadastro, consulta e gerenciamento dos veículos.
 */
@Stateless
@Remote(IVeiculo.class)
public class VeiculoSB extends CrudBean<Veiculo, Long> implements IVeiculo {

	private static final Logger LOG = Logger.getLogger(VeiculoSB.class.getName());

	@EJB
	private IStatusFrota statusFrota;

	@EJB
	private NotificacaoProdutorSB notificacaoProdutor;
	
    public VeiculoSB() { 
    	super(Veiculo.class); 
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param agenciaId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override 
    public List<Veiculo> buscarPorAgencia(Long agenciaId) {
        if (agenciaId == null) 
        	return List.of();
        
        return consultar("select v from Veiculo v where v.agencia.id = :valor order by v.modelo", "valor", agenciaId);
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param status parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override 
    public List<Veiculo> buscarPorStatus(StatusVeiculo status) {
        if (status == null) 
        	return List.of();
        
        return consultar("select v from Veiculo v where v.status = :valor order by v.modelo", "valor", status);
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param categoria parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override 
    public List<Veiculo> buscarPorCategoria(CategoriaVeiculo categoria) {
        if (categoria == null) 
        	return List.of();
        
        return consultar("select v from Veiculo v where v.categoria = :valor order by v.modelo", "valor", categoria);
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param placa parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override 
    public Veiculo buscarPorPlaca(String placa) {
        if (placa == null || placa.isBlank()) 
        	return null;
        
        EntityManager em = JPAUtil.createEntityManager();
        
        try {
            List<Veiculo> lista = em.createQuery("select v from Veiculo v where upper(v.placa) = upper(:placa)", Veiculo.class)
                    .setParameter("placa", placa.trim()).setMaxResults(1).getResultList();
            
            return lista.isEmpty() ? null : lista.get(0);
        } 
        finally { 
        	em.close(); 
        }
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param agenciaId parâmetro utilizado na operação.
     * @param categoria parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override 
    public List<Veiculo> buscarDisponiveis(Long agenciaId, CategoriaVeiculo categoria) {
        EntityManager em = JPAUtil.createEntityManager();
        
        try {
            String jpql = "select v from Veiculo v where v.status = :status";
            
            if (agenciaId != null) 
            	jpql += " and v.agencia.id = :agenciaId";
            
            if (categoria != null) 
            	jpql += " and v.categoria = :categoria";
            
            jpql += " order by v.modelo";
            var query = em.createQuery(jpql, Veiculo.class).setParameter("status", StatusVeiculo.DISPONIVEL);
            
            if (agenciaId != null) 
            	query.setParameter("agenciaId", agenciaId);
            
            if (categoria != null) 
            	query.setParameter("categoria", categoria);
            
            return query.getResultList();
        } 
        finally { 
        	em.close(); 
        }
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @param agenciaId parâmetro utilizado na operação.
     * @return resultado da operação.
     */
    @Override
    public List<Veiculo> buscarDisponiveisPorAgencia(Long agenciaId) {
        if (agenciaId == null)
        	return List.of();

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	return em.createQuery("select v from Veiculo v join fetch v.agencia a "
        			+ "where a.id = :agenciaId and v.status = :status order by v.modelo", Veiculo.class)
        			.setParameter("agenciaId", agenciaId).setParameter("status", StatusVeiculo.DISPONIVEL)
        			.getResultList();
        }
        finally {
        	em.close();
        }
    }
    
    /**
     * Busca registros que correspondam aos critérios informados.
     * 
     * @return resultado da operação.
     */
    @Override
    public List<Veiculo> buscarAlugados() {
        EntityManager em = JPAUtil.createEntityManager();

        try {
        	return em.createQuery("select v from Veiculo v join fetch v.agencia "
        			+ "where v.status = :status order by v.modelo", Veiculo.class)
        			.setParameter("status", StatusVeiculo.LOCADO).getResultList();
        }
        finally {
        	em.close();
        }
    }
    
    /**
     * Valida os dados e cadastra um novo registro (status inicial DISPONIVEL).
     */
    @Override
    public VeiculoDTO cadastrarVeiculo(String placa, String marca, String modelo, Integer ano, CategoriaVeiculo categoria, Double valorDiaria, Long agenciaId) throws Exception {
        String placaNormalizada = validarDados(null, placa, marca, modelo, ano, categoria, valorDiaria, agenciaId);

        EntityManager em = JPAUtil.createEntityManager();
        VeiculoDTO resultado;
        boolean haviaDisponivelAntes;

        try {
        	em.getTransaction().begin();
        	Agencia agencia = em.find(Agencia.class, agenciaId);

        	if (agencia == null)
        		throw new Exception("Agência não encontrada.");

        	haviaDisponivelAntes = existeDisponivelNaAgencia(em, agenciaId, categoria);

        	Veiculo veiculo = new Veiculo(placaNormalizada, marca.trim(), modelo.trim(), ano, categoria, valorDiaria, agencia);
        	em.persist(veiculo);
        	em.getTransaction().commit();

        	resultado = new VeiculoDTO(veiculo.getId(), veiculo.getPlaca(), veiculo.getMarca(), veiculo.getModelo(), veiculo.getAno(),
        			veiculo.getCategoria(), veiculo.getValorDiaria(), veiculo.getStatus(), agencia.getId(), agencia.getNome(),
        			true, null);
        }
        finally {
        	if (em.getTransaction().isActive())
        		em.getTransaction().rollback();
        	
        	em.close();
        }

        atualizarIndicadores();
        notificarDisponibilidade(resultado, haviaDisponivelAntes);
        return resultado;
    }
    
    /**
     * Valida os dados de um veículo e devolve a placa normalizada.
     */
    private String validarDados(Long idIgnorado, String placa, String marca, String modelo, Integer ano, CategoriaVeiculo categoria, Double valorDiaria, Long agenciaId) throws Exception {
        String placaNormalizada = placa == null ? "" : placa.replaceAll("[\\s-]", "").toUpperCase();
        
        if (!placaNormalizada.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}"))
        	throw new Exception("Placa inválida. Use o formato ABC1234 ou ABC1D23.");

        if (marca == null || marca.isBlank())
        	throw new Exception("Informe a marca do veículo.");

        if (marca.trim().length() > 50)
        	throw new Exception("A marca deve ter no máximo 50 caracteres.");

        if (modelo == null || modelo.isBlank())
        	throw new Exception("Informe o modelo do veículo.");

        if (modelo.trim().length() > 80)
        	throw new Exception("O modelo deve ter no máximo 80 caracteres.");

        int anoMaximo = LocalDate.now().getYear() + 1;
        if (ano == null || ano < 1980 || ano > anoMaximo)
        	throw new Exception("Informe um ano entre 1980 e " + anoMaximo + ".");

        if (categoria == null)
        	throw new Exception("Selecione a categoria do veículo.");

        if (valorDiaria == null || valorDiaria <= 0)
        	throw new Exception("O valor da diária deve ser maior que zero.");

        if (agenciaId == null)
        	throw new Exception("Selecione a agência do veículo.");

        Veiculo existente = buscarPorPlaca(placaNormalizada);

        if (existente != null && !existente.getId().equals(idIgnorado))
        	throw new Exception("Já existe um veículo cadastrado com esta placa.");

        return placaNormalizada;
    }

    /**
     * Valida e atualiza os dados cadastrais de um veículo (o status não é alterado aqui).
     */
    @Override
    public VeiculoDTO atualizarVeiculo(Long id, String placa, String marca, String modelo, Integer ano, CategoriaVeiculo categoria, Double valorDiaria, Long agenciaId) throws Exception {
        if (id == null)
        	throw new Exception("Informe o veículo.");

        EntityManager em = JPAUtil.createEntityManager();

        try {
        	if (em.find(Veiculo.class, id) == null)
        		throw new Exception("Veículo não encontrado: " + id);
        }
        finally {
        	em.close();
        }

        String placaNormalizada = validarDados(id, placa, marca, modelo, ano, categoria, valorDiaria, agenciaId);

        em = JPAUtil.createEntityManager();
        VeiculoDTO resultado;

        try {
        	em.getTransaction().begin();
        	Veiculo veiculo = em.find(Veiculo.class, id);
        	Agencia agencia = em.find(Agencia.class, agenciaId);

        	if (veiculo == null)
        		throw new Exception("Veículo não encontrado: " + id);

        	if (agencia == null)
        		throw new Exception("Agência não encontrada.");

        	veiculo.setPlaca(placaNormalizada);
        	veiculo.setMarca(marca.trim());
        	veiculo.setModelo(modelo.trim());
        	veiculo.setAno(ano);
        	veiculo.setCategoria(categoria);
        	veiculo.setValorDiaria(valorDiaria);
        	veiculo.setAgencia(agencia);
        	em.getTransaction().commit();

        	resultado = new VeiculoDTO(veiculo.getId(), veiculo.getPlaca(), veiculo.getMarca(), veiculo.getModelo(), veiculo.getAno(),
        			veiculo.getCategoria(), veiculo.getValorDiaria(), veiculo.getStatus(), agencia.getId(), agencia.getNome(),
        			veiculo.getStatus() == StatusVeiculo.DISPONIVEL, null);
        }
        finally {
        	if (em.getTransaction().isActive())
        		em.getTransaction().rollback();

        	em.close();
        }

        atualizarIndicadores();
        return resultado;
    }

    /**
     * Altera o status operacional de um veículo respeitando as regras de transição:
     * apenas {@code DISPONIVEL <-> MANUTENCAO}.
     * Quando o veículo passa para {@code DISPONIVEL}, aciona o produtor JMS se aplicável.
     */
    @Override
    public VeiculoDTO alterarStatus(Long veiculoId, StatusVeiculo novoStatus) throws Exception {
        if (veiculoId == null)
        	throw new Exception("Informe o veículo.");

        if (novoStatus == null)
        	throw new Exception("Informe o novo status do veículo.");

        EntityManager em = JPAUtil.createEntityManager();
        VeiculoDTO resultado;
        boolean haviaDisponivelAntes = true;

        try {
        	em.getTransaction().begin();
        	List<Veiculo> encontrados = em.createQuery("select v from Veiculo v join fetch v.agencia where v.id = :id", Veiculo.class)
        			.setParameter("id", veiculoId).getResultList();

        	if (encontrados.isEmpty())
        		throw new Exception("Veículo não encontrado: " + veiculoId);

        	Veiculo veiculo = encontrados.get(0);
        	StatusVeiculo atual = veiculo.getStatus();

        	if (atual == novoStatus)
        		throw new Exception("O veículo já está com o status " + atual + ".");

        	if (atual == StatusVeiculo.LOCADO)
        		throw new Exception("Veículo alugado não pode ter o status alterado diretamente; use a devolução da locação.");

        	if (novoStatus == StatusVeiculo.LOCADO)
        		throw new Exception("O status LOCADO só pode ser definido pela retirada de uma locação.");

        	if (!((atual == StatusVeiculo.DISPONIVEL && novoStatus == StatusVeiculo.MANUTENCAO)
        			|| (atual == StatusVeiculo.MANUTENCAO && novoStatus == StatusVeiculo.DISPONIVEL)))
        		throw new Exception("Transição de status inválida: " + atual + " -> " + novoStatus + ".");

        	Agencia agencia = veiculo.getAgencia();
        	if (novoStatus == StatusVeiculo.DISPONIVEL)
        		haviaDisponivelAntes = existeDisponivelNaAgencia(em, agencia.getId(), veiculo.getCategoria());

        	veiculo.setStatus(novoStatus);
        	em.getTransaction().commit();

        	resultado = new VeiculoDTO(veiculo.getId(), veiculo.getPlaca(), veiculo.getMarca(), veiculo.getModelo(), veiculo.getAno(),
        			veiculo.getCategoria(), veiculo.getValorDiaria(), veiculo.getStatus(), agencia.getId(), agencia.getNome(),
        			veiculo.getStatus() == StatusVeiculo.DISPONIVEL, null);
        }
        finally {
        	if (em.getTransaction().isActive())
        		em.getTransaction().rollback();

        	em.close();
        }

        atualizarIndicadores();
        if (novoStatus == StatusVeiculo.DISPONIVEL)
        	notificarDisponibilidade(resultado, haviaDisponivelAntes);

        return resultado;
    }

    private boolean existeDisponivelNaAgencia(EntityManager em, Long agenciaId, CategoriaVeiculo categoria) {
        Long total = em.createQuery(
        		"select count(v) from Veiculo v where v.agencia.id = :agenciaId and v.categoria = :categoria and v.status = :status",
        		Long.class)
        		.setParameter("agenciaId", agenciaId)
        		.setParameter("categoria", categoria)
        		.setParameter("status", StatusVeiculo.DISPONIVEL)
        		.getSingleResult();
        return total > 0;
    }

    private void notificarDisponibilidade(VeiculoDTO veiculo, boolean haviaDisponivelAntes) {
        try {
        	VeiculoDisponivelMessage msg = new VeiculoDisponivelMessage(
        			VeiculoDisponivelMessage.TIPO_EVENTO,
        			veiculo.getId(),
        			veiculo.getPlaca(),
        			veiculo.getMarca(),
        			veiculo.getModelo(),
        			veiculo.getCategoria().name(),
        			veiculo.getAgenciaId(),
        			LocalDateTime.now().toString());
        	notificacaoProdutor.publicarDisponibilidadeSeNecessario(msg, haviaDisponivelAntes, veiculo.getCategoria());
        }
        catch (Exception e) {
        	LOG.warning("Não foi possível disparar notificação de disponibilidade: " + e.getMessage());
        }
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
     * Consulta informações relacionadas aos critérios informados.
     */
    private List<Veiculo> consultar(String jpql, String parametro, Object valor) {
        EntityManager em = JPAUtil.createEntityManager();
        
        try { 
        	return em.createQuery(jpql, Veiculo.class).setParameter(parametro, valor).getResultList(); 
        }
        finally { 
        	em.close(); 
        }
    }
}