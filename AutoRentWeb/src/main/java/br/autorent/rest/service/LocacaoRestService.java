package br.autorent.rest.service;

import java.util.List;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import br.autorent.dto.LocacaoDTO;
import br.autorent.modelo.Usuario;
import br.autorent.modelo.enums.TipoUsuario;
import br.autorent.rest.dto.LocacaoRequestDTO;
import br.autorent.rest.exception.ApiException;
import br.autorent.rest.exception.NegocioExceptionTranslator;
import br.autorent.sessionbeans.ICliente;
import br.autorent.sessionbeans.IConsultaFrota;
import br.autorent.sessionbeans.ILocacao;
import br.autorent.sessionbeans.IOperacaoLocacao;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/**
 * Service REST de locações: orquestra as chamadas aos EJBs de negócio sem acessar JPA.
 */
@Stateless
public class LocacaoRestService {

	private static final String JNDI_OPERACAO_LOCACAO = "java:app/AutoRent/OperacaoLocacaoSB!br.autorent.sessionbeans.IOperacaoLocacao";

	@EJB
	private IConsultaFrota consultaFrota;

	@EJB
	private ILocacao locacaoEJB;

	@EJB
	private ICliente clienteEJB;

	public LocacaoDTO buscarPorId(Long id) {
		LocacaoDTO locacao = consultaFrota.buscarLocacao(id);

		if (locacao == null)
			throw new ApiException.NaoEncontrado("Locação não encontrada: " + id);

		return locacao;
	}

	public List<LocacaoDTO> listarPorCliente(Long clienteId) {
		Usuario cliente = clienteEJB.buscarPorId(clienteId);

		if (cliente == null || cliente.getTipo() != TipoUsuario.CLIENTE)
			throw new ApiException.NaoEncontrado("Cliente não encontrado: " + clienteId);

		return consultaFrota.consultarLocacoesCliente(clienteId, null);
	}

	public LocacaoDTO criar(LocacaoRequestDTO req) {
		if (req == null)
			throw new ApiException.RequisicaoInvalida("Corpo da requisição ausente.");

		IOperacaoLocacao operacao = null;
		try {
			operacao = novaOperacaoLocacao();
			operacao.prepararLocacaoAtendimento(req.getClienteId(), req.getAgenciaRetiradaId(),
					req.getAgenciaDevolucaoId(), req.getVeiculoId(), req.getDataRetirada(), req.getDataPrevDevolucao());
			return operacao.confirmarLocacaoAtendimento();
		}
		catch (Exception e) {
			throw NegocioExceptionTranslator.traduzir(e);
		}
		finally {
			if (operacao != null) {
				try {
					operacao.encerrar();
				}
				catch (Exception ignorada) {
				}
			}
		}
	}

	public LocacaoDTO retirada(Long id) {
		try {
			return locacaoEJB.registrarRetiradaAtendimento(id);
		}
		catch (Exception e) {
			throw NegocioExceptionTranslator.traduzir(e);
		}
	}

	public LocacaoDTO devolucao(Long id, Long agenciaDevolucaoId) {
		try {
			return locacaoEJB.registrarDevolucaoAtendimento(id, agenciaDevolucaoId);
		}
		catch (Exception e) {
			throw NegocioExceptionTranslator.traduzir(e);
		}
	}

	public int verificarAtrasos() {
		return locacaoEJB.verificarAtrasos();
	}

	private IOperacaoLocacao novaOperacaoLocacao() throws NamingException {
		InitialContext ctx = new InitialContext();
		try {
			return (IOperacaoLocacao) ctx.lookup(JNDI_OPERACAO_LOCACAO);
		}
		finally {
			ctx.close();
		}
	}
}