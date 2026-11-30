package umc.devapp.gerenciadorChamados.decorator;

import umc.devapp.gerenciadorChamados.entity.TipoChamado;

import java.time.Duration;

/**
 * Decorator concreto: chamados de VENDAS têm o prazo reduzido em 25%
 * (uma oportunidade de venda esfria rápido).
 */
public class VendasPrioritariasDecorator extends PrazoSlaDecorator {

    public VendasPrioritariasDecorator(PrazoSla envolvido) {
        super(envolvido);
    }

    @Override
    protected Duration ajustar(Duration prazoAtual, ContextoSla contexto) {
        if (contexto.tipo() != TipoChamado.VENDAS) {
            return prazoAtual;
        }
        return prazoAtual.multipliedBy(3).dividedBy(4);
    }
}
