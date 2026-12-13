package br.autorent.rest.exception;

import java.util.NoSuchElementException;

import br.autorent.rest.dto.ErroDTO;
import jakarta.ejb.EJBException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Converte exceções em respostas HTTP padronizadas (400, 404, 409 e 500).
 *
 * - ApiException: usa o código definido na própria exceção.
 * - EJBException: desembrulha a causa vinda dos EJBs de negócio e traduz o tipo
 *   (IllegalArgumentException -> 400, NoSuchElementException -> 404, IllegalStateException -> 409).
 */
@Provider
public class ApiExceptionMapper implements ExceptionMapper<RuntimeException> {

	@Override
	public Response toResponse(RuntimeException exception) {
		// Erros do próprio JAX-RS (rota inexistente, método não permitido, etc.) mantêm sua resposta original.
		if (exception instanceof WebApplicationException)
			return ((WebApplicationException) exception).getResponse();

		Throwable causa = exception;

		if (exception instanceof EJBException && exception.getCause() != null)
			causa = exception.getCause();

		return build(statusDe(causa), causa);
	}

	private int statusDe(Throwable cause) {
		if (cause instanceof ApiException)
			return ((ApiException) cause).getStatus();
		if (cause instanceof NoSuchElementException)
			return 404;
		if (cause instanceof IllegalArgumentException)
			return 400;
		if (cause instanceof IllegalStateException)
			return 409;
		return 500;
	}

	private Response build(int status, Throwable cause) {
		String mensagem = (status == 500 || cause.getMessage() == null)
				? "Erro inesperado ao processar a requisição."
				: cause.getMessage();

		return Response.status(status).entity(new ErroDTO(status, mensagem)).type(MediaType.APPLICATION_JSON).build();
	}
}
