package br.autorent.rest.dto;

/**
 * Corpo padrão das respostas de erro da API REST.
 */
public class ErroDTO {

	private int status;
	private String mensagem;

	public ErroDTO() { }

	public ErroDTO(int status, String mensagem) {
		this.status = status;
		this.mensagem = mensagem;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}
}
