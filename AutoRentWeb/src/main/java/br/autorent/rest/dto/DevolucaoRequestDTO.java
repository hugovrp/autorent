package br.autorent.rest.dto;

/**
 * Corpo JSON opcional aceito em PATCH /api/locacoes/{id}/devolucao.
 */
public class DevolucaoRequestDTO {

	private Long agenciaDevolucaoId;

	public DevolucaoRequestDTO() {
	}

	public Long getAgenciaDevolucaoId() {
		return agenciaDevolucaoId;
	}

	public void setAgenciaDevolucaoId(Long agenciaDevolucaoId) {
		this.agenciaDevolucaoId = agenciaDevolucaoId;
	}
}