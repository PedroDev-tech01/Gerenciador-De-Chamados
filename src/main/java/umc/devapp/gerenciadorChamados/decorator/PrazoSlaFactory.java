package umc.devapp.gerenciadorChamados.decorator;

import java.time.Duration;

/**
 * Monta, sem framework, a pilha de decorators do SLA.
 *
 * <pre>
 * PrazoMinimo( FimDeSemana( ClienteVip( VendasPrioritarias( PrazoPorPrioridade ))))
 * </pre>
 *
 * A ordem importa: primeiro as reduções percentuais, depois os dias extras do fim de semana
 * e por último o piso de 2 horas.
 */
public final class PrazoSlaFactory {

    public static final Duration PRAZO_MINIMO = Duration.ofHours(2);

    private PrazoSlaFactory() {
    }

    public static PrazoSla padrao() {  // Padrão Decorator: montado aqui com new, sem framework
        PrazoSla prazo = new PrazoPorPrioridade();
        prazo = new VendasPrioritariasDecorator(prazo);
        prazo = new ClienteVipDecorator(prazo);
        prazo = new FimDeSemanaDecorator(prazo);
        return new PrazoMinimoDecorator(prazo, PRAZO_MINIMO);
    }
}
