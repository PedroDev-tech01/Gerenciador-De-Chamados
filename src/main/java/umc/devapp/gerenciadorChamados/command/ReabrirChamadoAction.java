package umc.devapp.gerenciadorChamados.command;

import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;

/**
 * Comando concreto: reabre um chamado resolvido que voltou a dar problema.
 */
public class ReabrirChamadoAction extends AlterarStatusAction {

    public ReabrirChamadoAction() {
        super(StatusChamado.EM_ATENDIMENTO);
    }

    @Override
    public boolean podeExecutar(Chamado chamado) {
        return chamado.getStatus() == StatusChamado.RESOLVIDO;
    }
}
