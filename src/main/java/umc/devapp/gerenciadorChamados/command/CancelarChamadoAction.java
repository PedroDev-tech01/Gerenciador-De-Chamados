package umc.devapp.gerenciadorChamados.command;

import umc.devapp.gerenciadorChamados.entity.StatusChamado;

/**
 * Comando concreto: cancela o chamado.
 */
public class CancelarChamadoAction extends AlterarStatusAction {

    public CancelarChamadoAction() {
        super(StatusChamado.CANCELADO);
    }
}
