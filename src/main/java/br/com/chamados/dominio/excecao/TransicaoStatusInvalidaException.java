package br.com.chamados.dominio.excecao;

import br.com.chamados.dominio.modelo.StatusChamado;

public class TransicaoStatusInvalidaException extends RegraNegocioException {

    public TransicaoStatusInvalidaException(StatusChamado atual, StatusChamado destino) {
        super("Não é permitido mudar o chamado de " + atual + " para " + destino + ".");
    }
}
