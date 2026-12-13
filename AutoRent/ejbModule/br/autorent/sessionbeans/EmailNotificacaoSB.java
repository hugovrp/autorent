package br.autorent.sessionbeans;

import java.util.logging.Logger;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/**
 * Serviço de envio de e-mails via Jakarta Mail, acionado exclusivamente pelo consumidor JMS.
 */
@Stateless
public class EmailNotificacaoSB {

	private static final Logger LOG = Logger.getLogger(EmailNotificacaoSB.class.getName());
	private static final String REMETENTE = "nao-responder@autorent.local";

	@Resource(lookup = "java:jboss/mail/Default")
	private Session mailSession;

	/**
	 * Tenta enviar o e-mail pela sessão Jakarta Mail do WildFly.
	 * Se não houver servidor SMTP disponível, registra o envio simulado no log sem propagar erro.
	 *
	 * @return {@code "EMAIL_ENVIADO"} ou {@code "EMAIL_SIMULADO"}.
	 */
	public String enviar(String destinatario, String assunto, String corpo) {
		if (destinatario == null || destinatario.isBlank())
			return "SEM_DESTINATARIO";

		try {
			MimeMessage email = new MimeMessage(mailSession);
			email.setFrom(new InternetAddress(REMETENTE));
			email.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
			email.setSubject(assunto, "UTF-8");
			email.setText(corpo, "UTF-8");
			Transport.send(email);

			LOG.info("[EMAIL ENVIADO] Para: " + destinatario + " | Assunto: " + assunto);
			return "EMAIL_ENVIADO";
		}
		catch (Exception e) {
			LOG.info("[EMAIL SIMULADO - SMTP indisponível] Para: " + destinatario
					+ " | Assunto: " + assunto + " | Corpo: " + corpo);
			return "EMAIL_SIMULADO";
		}
	}
}