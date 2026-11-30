package umc.devapp.gerenciadorChamados.decorator;

import java.time.Duration;

/**
 * Decorator concreto: clientes VIP têm o prazo reduzido pela metade.
 */
public class ClienteVipDecorator extends PrazoSlaDecorator {

    public ClienteVipDecorator(PrazoSla envolvido) {
        super(envolvido);
    }

    @Override
    protected Duration ajustar(Duration prazoAtual, ContextoSla contexto) {
        if (!contexto.clienteVip()) {
            return prazoAtual;
        }
        return prazoAtual.dividedBy(2);
    }
}
