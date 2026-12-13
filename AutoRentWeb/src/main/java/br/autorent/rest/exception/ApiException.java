package br.autorent.rest.exception;

import jakarta.ejb.ApplicationException;

/**
 * Erro de negócio da API REST, com o código HTTP correspondente.
 *
 * Marcada como ApplicationException para atravessar os Service REST (EJBs Stateless)
 * sem ser embrulhada em EJBException.
 */
@ApplicationException(rollback = false)
public class ApiException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final int status;

	public ApiException(int status, String mensagem) {
		super(mensagem);
		this.status = status;
	}

	public int getStatus() {
		return status;
	}

	/** 404 Not Found. */
	public static class NaoEncontrado extends ApiException {
		private static final long serialVersionUID = 1L;

		public NaoEncontrado(String mensagem) {
			super(404, mensagem);
		}
	}

	/** 400 Bad Request. */
	public static class RequisicaoInvalida extends ApiException {
		private static final long serialVersionUID = 1L;

		public RequisicaoInvalida(String mensagem) {
			super(400, mensagem);
		}
	}

	/** 409 Conflict. */
	public static class Conflito extends ApiException {
		private static final long serialVersionUID = 1L;

		public Conflito(String mensagem) {
			super(409, mensagem);
		}
	}
}
