package umc.devapp.gerenciadorChamados.command;

import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;

/**
 * Comando concreto: começa (ou retoma) o atendimento de um chamado que já tem atendente.
 */
public class IniciarAtendimentoAction extends AlterarStatusAction {

    public IniciarAtendimentoAction() {
        super(StatusChamado.EM_ATENDIMENTO);
    }

    @Override
    public boolean podeExecutar(Chamado chamado) {
        return chamado.getStatus() != StatusChamado.RESOLVIDO
                && chamado.getAtendente().isPresent()
                && super.podeExecutar(chamado);
    }
}
