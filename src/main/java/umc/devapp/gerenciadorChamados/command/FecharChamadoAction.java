package umc.devapp.gerenciadorChamados.command;

import umc.devapp.gerenciadorChamados.entity.StatusChamado;

/**
 * Comando concreto: encerra um chamado resolvido sem esperar a avaliação.
 */
public class FecharChamadoAction extends AlterarStatusAction {

    public FecharChamadoAction() {
        super(StatusChamado.FECHADO);
    }
}
