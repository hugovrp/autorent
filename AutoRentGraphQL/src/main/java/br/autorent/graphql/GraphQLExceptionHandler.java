package br.autorent.graphql;

import java.util.NoSuchElementException;

import javax.naming.NamingException;

import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.ejb.EJBException;

/**
 * Converte exceções de negócio vindas dos EJBs em erros GraphQL apropriados.
 */
@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {

	@Override
	protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
		Throwable causa = (ex instanceof EJBException && ex.getCause() != null) ? ex.getCause() : ex;

		if (causa instanceof NamingException) {
			return GraphqlErrorBuilder.newError(env)
					.errorType(ErrorType.INTERNAL_ERROR)
					.message("Não foi possível comunicar com o servidor AutoRent.")
					.build();
		}

		String mensagem = (causa.getMessage() == null || causa.getMessage().isBlank())
				? "Erro ao processar a operação."
				: causa.getMessage();
		String texto = mensagem.toLowerCase();

		ErrorType tipo = (causa instanceof NoSuchElementException || texto.contains("não encontrad"))
				? ErrorType.NOT_FOUND
				: ErrorType.BAD_REQUEST;

		return GraphqlErrorBuilder.newError(env)
				.errorType(tipo)
				.message(mensagem)
				.build();
	}
}