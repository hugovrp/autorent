package br.autorent.sessionbeans;

import java.time.LocalDate;
import java.util.List;

import br.autorent.modelo.Agencia;
import br.autorent.modelo.InteresseDisponibilidade;
import br.autorent.modelo.Usuario;
import br.autorent.modelo.enums.CategoriaVeiculo;
import br.autorent.modelo.enums.StatusVeiculo;
import br.autorent.modelo.enums.TipoUsuario;
import jakarta.ejb.Remote;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;

/**
 * Gerencia o cadastro e a consulta de interesses por disponibilidade de veículos.
 */
@Stateless
@Remote(IInteresse.class)
public class InteresseSB extends CrudBean<InteresseDisponibilidade, Long> implements IInteresse {

	public InteresseSB() {
		super(InteresseDisponibilidade.class);
	}

	@Override
	public InteresseDisponibilidade cadastrarInteresse(Long usuarioId, Long agenciaId, CategoriaVeiculo categoria,
			LocalDate dataRetirada, LocalDate dataPrevDevolucao) throws Exception {
		if (usuarioId == null)
			throw new Exception("Informe o cliente interessado.");

		if (agenciaId == null)
			throw new Exception("Informe a agência desejada.");

		if (categoria == null)
			throw new Exception("Informe a categoria desejada.");

		if (dataRetirada == null || dataPrevDevolucao == null || !dataPrevDevolucao.isAfter(dataRetirada))
			throw new Exception("Informe datas válidas; a devolução prevista deve ser posterior à retirada.");

		LocalDate hoje = LocalDate.now();
		if (dataRetirada.isBefore(hoje))
			throw new Exception("A data de retirada não pode estar no passado.");

		EntityManager em = JPAUtil.createEntityManager();

		try {
			em.getTransaction().begin();

			Usuario cliente = em.find(Usuario.class, usuarioId);
			if (cliente == null || cliente.getTipo() != TipoUsuario.CLIENTE)
				throw new Exception("Cliente não encontrado: " + usuarioId);

			Agencia agencia = em.find(Agencia.class, agenciaId);
			if (agencia == null)
				throw new Exception("Agência não encontrada: " + agenciaId);

			Long disponiveis = em.createQuery(
					"select count(v) from Veiculo v where v.agencia.id = :agenciaId and v.categoria = :categoria and v.status = :status",
					Long.class)
					.setParameter("agenciaId", agenciaId)
					.setParameter("categoria", categoria)
					.setParameter("status", StatusVeiculo.DISPONIVEL)
					.getSingleResult();

			if (disponiveis > 0)
				throw new Exception("Já existem veículos disponíveis desta categoria nesta agência.");

			Long duplicados = em.createQuery(
					"select count(i) from InteresseDisponibilidade i where i.usuarioId = :usuarioId "
							+ "and i.agenciaId = :agenciaId and i.categoria = :categoria and i.dataPrevDevolucao >= :hoje",
					Long.class)
					.setParameter("usuarioId", usuarioId)
					.setParameter("agenciaId", agenciaId)
					.setParameter("categoria", categoria)
					.setParameter("hoje", hoje)
					.getSingleResult();

			if (duplicados > 0)
				throw new Exception("Já existe um interesse ativo cadastrado para esta agência e categoria.");

			InteresseDisponibilidade interesse = new InteresseDisponibilidade(
					usuarioId, agenciaId, categoria, dataRetirada, dataPrevDevolucao, hoje);
			em.persist(interesse);
			em.getTransaction().commit();
			return interesse;
		}
		finally {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			em.close();
		}
	}

	@Override
	public List<InteresseDisponibilidade> buscarPorAgenciaECategoria(Long agenciaId, CategoriaVeiculo categoria) {
		if (agenciaId == null || categoria == null)
			return List.of();

		EntityManager em = JPAUtil.createEntityManager();

		try {
			return em.createQuery(
					"select i from InteresseDisponibilidade i where i.agenciaId = :agenciaId "
							+ "and i.categoria = :categoria and i.dataPrevDevolucao >= :hoje order by i.dataInscricao, i.id",
					InteresseDisponibilidade.class)
					.setParameter("agenciaId", agenciaId)
					.setParameter("categoria", categoria)
					.setParameter("hoje", LocalDate.now())
					.getResultList();
		}
		finally {
			em.close();
		}
	}

	@Override
	public boolean existeInteressado(Long agenciaId, CategoriaVeiculo categoria) {
		if (agenciaId == null || categoria == null)
			return false;

		EntityManager em = JPAUtil.createEntityManager();

		try {
			Long total = em.createQuery(
					"select count(i) from InteresseDisponibilidade i where i.agenciaId = :agenciaId "
							+ "and i.categoria = :categoria and i.dataPrevDevolucao >= :hoje",
					Long.class)
					.setParameter("agenciaId", agenciaId)
					.setParameter("categoria", categoria)
					.setParameter("hoje", LocalDate.now())
					.getSingleResult();
			return total > 0;
		}
		finally {
			em.close();
		}
	}
}