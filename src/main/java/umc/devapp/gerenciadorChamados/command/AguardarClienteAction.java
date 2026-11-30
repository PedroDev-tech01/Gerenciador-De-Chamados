package umc.devapp.gerenciadorChamados.command;

import umc.devapp.gerenciadorChamados.entity.StatusChamado;

/**
 * Comando concreto: pausa o atendimento enquanto espera uma resposta do cliente.
 */
public class AguardarClienteAction extends AlterarStatusAction {

    public AguardarClienteAction() {
        super(StatusChamado.AGUARDANDO_CLIENTE);
    }
}
