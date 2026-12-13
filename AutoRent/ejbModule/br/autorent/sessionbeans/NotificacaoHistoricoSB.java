package br.autorent.sessionbeans;

import java.util.List;

import br.autorent.modelo.NotificacaoHistorico;
import jakarta.ejb.Remote;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;

/**
 * Consulta o histórico de notificações gravado pelo consumidor JMS.
 */
@Stateless
@Remote(INotificacaoHistorico.class)
public class NotificacaoHistoricoSB implements INotificacaoHistorico {

	@Override
	public List<NotificacaoHistorico> listarTodas() {
		EntityManager em = JPAUtil.createEntityManager();
		try {
			return em.createQuery(
					"select n from NotificacaoHistorico n order by n.dataRecebimento desc, n.id desc",
					NotificacaoHistorico.class)
					.getResultList();
		}
		finally {
			em.close();
		}
	}

	@Override
	public List<NotificacaoHistorico> listarPorTipo(String tipoEvento) {
		if (tipoEvento == null || tipoEvento.isBlank())
			return listarTodas();

		EntityManager em = JPAUtil.createEntityManager();
		try {
			return em.createQuery(
					"select n from NotificacaoHistorico n where upper(n.tipoEvento) = upper(:tipo) "
							+ "order by n.dataRecebimento desc, n.id desc",
					NotificacaoHistorico.class)
					.setParameter("tipo", tipoEvento.trim())
					.getResultList();
		}
		finally {
			em.close();
		}
	}
}