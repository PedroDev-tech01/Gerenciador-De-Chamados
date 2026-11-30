package umc.devapp.gerenciadorChamados.decorator;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.Map;

/**
 * Decorator concreto: chamados abertos no fim de semana só começam a contar na segunda-feira.
 * Sábado soma 2 dias e domingo soma 1 dia ao prazo.
 */
public class FimDeSemanaDecorator extends PrazoSlaDecorator {

    private static final Map<DayOfWeek, Long> DIAS_ATE_SEGUNDA = Map.of(
            DayOfWeek.SATURDAY, 2L,
            DayOfWeek.SUNDAY, 1L);

    public FimDeSemanaDecorator(PrazoSla envolvido) {
        super(envolvido);
    }

    @Override
    protected Duration ajustar(Duration prazoAtual, ContextoSla contexto) {
        long diasExtras = DIAS_ATE_SEGUNDA.getOrDefault(contexto.abertura().getDayOfWeek(), 0L);
        return prazoAtual.plusDays(diasExtras);
    }
}
