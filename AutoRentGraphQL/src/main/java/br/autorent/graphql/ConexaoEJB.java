package br.autorent.graphql;

import java.util.Properties;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import org.springframework.stereotype.Component;

import br.autorent.sessionbeans.IAgencia;
import br.autorent.sessionbeans.IConsultaFrota;
import br.autorent.sessionbeans.ILocacao;
import br.autorent.sessionbeans.IStatusFrota;
import br.autorent.sessionbeans.IVeiculo;

/**
 * Centraliza o lookup JNDI remoto dos EJBs do AutoRent no WildFly.
 */
@Component
public class ConexaoEJB {

	private static final String HOST = "localhost";
	private static final int PORTA = 8080;
	private static final String EAR = "AutoRent-EAR";
	private static final String MODULO_EJB = "AutoRent";

	private Context context;

	private synchronized Context getContext() throws NamingException {
		if (context == null) {
			Properties props = new Properties();
			props.put(Context.INITIAL_CONTEXT_FACTORY, "org.wildfly.naming.client.WildFlyInitialContextFactory");
			props.put(Context.PROVIDER_URL, "remote+http://" + HOST + ":" + PORTA);
			props.put("jboss.naming.client.ejb.context", true);
			context = new InitialContext(props);
		}
		return context;
	}

	private <T> T lookup(String bean, Class<T> interfaceRemota, boolean stateful) throws NamingException {
		String jndi = "ejb:" + EAR + "/" + MODULO_EJB + "//" + bean + "!" + interfaceRemota.getName()
				+ (stateful ? "?stateful" : "");
		return interfaceRemota.cast(getContext().lookup(jndi));
	}

	public IVeiculo getVeiculoService() throws NamingException {
		return lookup("VeiculoSB", IVeiculo.class, false);
	}

	public IAgencia getAgenciaService() throws NamingException {
		return lookup("AgenciaSB", IAgencia.class, false);
	}

	public ILocacao getLocacaoService() throws NamingException {
		return lookup("LocacaoSB", ILocacao.class, false);
	}

	public IConsultaFrota getConsultaFrotaService() throws NamingException {
		return lookup("ConsultaFrotaSB", IConsultaFrota.class, false);
	}

	public IStatusFrota getStatusFrotaService() throws NamingException {
		return lookup("StatusFrotaSB", IStatusFrota.class, false);
	}
}