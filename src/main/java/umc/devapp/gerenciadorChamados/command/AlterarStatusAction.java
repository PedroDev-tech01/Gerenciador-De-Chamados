package umc.devapp.gerenciadorChamados.command;

import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.Interacao;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoAutor;
import umc.devapp.gerenciadorChamados.exception.TransicaoStatusInvalidaException;

/**
 * Base dos comandos que mudam o status do chamado (Template Method):
 * registra a observação do atendente no histórico e leva o chamado ao status de destino.
 */
public abstract class AlterarStatusAction implements ICommand {

    private final StatusChamado destino;

    protected AlterarStatusAction(StatusChamado destino) {
        this.destino = destino;
    }

    @Override
    public final void executar(Chamado chamado, DadosAcao dados) {  // Padrão Command: a ação executada
        if (!podeExecutar(chamado)) {
            throw new TransicaoStatusInvalidaException(chamado.getStatus(), destino);
        }
        registrarObservacao(chamado, dados);
        chamado.alterarStatus(destino, dados.momento());
    }

    @Override
    public boolean podeExecutar(Chamado chamado) {
        return chamado.getStatus().podeIrPara(destino);
    }

    public StatusChamado destino() {
        return destino;
    }

    private static void registrarObservacao(Chamado chamado, DadosAcao dados) {
        if (!dados.temObservacao()) {
            return;
        }
        chamado.registrarInteracao(new Interacao(dados.autor(), TipoAutor.ATENDENTE, dados.observacao(), dados.momento()));
    }
}
