package umc.devapp.gerenciadorChamados.command;

import umc.devapp.gerenciadorChamados.entity.StatusChamado;

/**
 * Comando concreto: marca o chamado como resolvido (fica liberado para a avaliação do cliente).
 */
public class ResolverChamadoAction extends AlterarStatusAction {

    public ResolverChamadoAction() {
        super(StatusChamado.RESOLVIDO);
    }
}
