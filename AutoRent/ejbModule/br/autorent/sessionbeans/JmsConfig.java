package br.autorent.sessionbeans;

import jakarta.ejb.Singleton;
import jakarta.jms.JMSDestinationDefinition;

/**
 * Declara a fila JMS usada para notificações assíncronas do AutoRent.
 * O WildFly (com perfil {@code standalone-full.xml}) cria a fila automaticamente no deploy.
 */
@Singleton
@JMSDestinationDefinition(
		name = "java:/jms/queue/NotificacoesAutoRent",
		interfaceName = "jakarta.jms.Queue",
		destinationName = "NotificacoesAutoRentQueue"
)
public class JmsConfig {
	public static final String FILA_NOTIFICACOES = "java:/jms/queue/NotificacoesAutoRent";
	public static final String CONNECTION_FACTORY = "java:/ConnectionFactory";
}