package br.autorent.sessionbeans;

import java.util.logging.Logger;

import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

/**
 * Executa periodicamente a verificação de locações em atraso.
 */
@Singleton
@Startup
public class VerificadorAtrasosSB {

	private static final Logger LOG = Logger.getLogger(VerificadorAtrasosSB.class.getName());

	@EJB
	private ILocacao locacaoEJB;

	@Schedule(hour = "*", minute = "*/5", second = "0", persistent = false)
	public void executar() {
		try {
			int notificados = locacaoEJB.verificarAtrasos();
			if (notificados > 0)
				LOG.info("Verificação automática de atrasos: " + notificados + " notificação(ões) disparada(s).");
		}
		catch (Exception e) {
			LOG.warning("Falha na verificação automática de atrasos: " + e.getMessage());
		}
	}
}