package br.autorent.rest.exception;

import java.util.NoSuchElementException;

import javax.naming.NamingException;

import jakarta.ejb.EJBException;

/**
 * Traduz exceções lançadas pelos EJBs de negócio em {@link ApiException} com o status HTTP adequado.
 */
public final class NegocioExceptionTranslator {

	private NegocioExceptionTranslator() {
	}

	/**
	 * Converte uma exceção de negócio em {@link RuntimeException} compatível com o {@link ApiExceptionMapper}:
	 * "não encontrad" -> 404; conflitos de estado/duplicidade -> 409; falha de lookup JNDI -> 500; demais validações -> 400.
	 */
	public static RuntimeException traduzir(Throwable e) {
		Throwable causa = (e instanceof EJBException && e.getCause() != null) ? e.getCause() : e;

		if (causa instanceof ApiException)
			return (ApiException) causa;

		if (causa instanceof NamingException)
			return new RuntimeException("Falha ao localizar EJB de negócio.", causa);

		String mensagem = (causa.getMessage() == null || causa.getMessage().isBlank())
				? "Requisição inválida."
				: causa.getMessage();
		String texto = mensagem.toLowerCase();

		if (causa instanceof NoSuchElementException || texto.contains("não encontrad"))
			return new ApiException.NaoEncontrado(mensagem);

		if (causa instanceof IllegalStateException
				|| texto.contains("já existe")
				|| texto.contains("já possui")
				|| texto.contains("não está disponível")
				|| texto.contains("precisa estar com status"))
			return new ApiException.Conflito(mensagem);

		return new ApiException.RequisicaoInvalida(mensagem);
	}
}