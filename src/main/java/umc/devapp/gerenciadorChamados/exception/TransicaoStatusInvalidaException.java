package umc.devapp.gerenciadorChamados.exception;

import umc.devapp.gerenciadorChamados.entity.StatusChamado;

public class TransicaoStatusInvalidaException extends RegraNegocioException {

    public TransicaoStatusInvalidaException(StatusChamado atual, StatusChamado destino) {
        super("Não é permitido mudar o chamado de " + atual + " para " + destino + ".");
    }
}
