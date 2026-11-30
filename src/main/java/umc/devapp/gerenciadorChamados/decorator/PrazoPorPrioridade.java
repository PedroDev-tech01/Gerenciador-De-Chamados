package umc.devapp.gerenciadorChamados.decorator;

import java.time.Duration;

/**
 * Componente concreto do Decorator: prazo base definido pela prioridade.
 * BAIXA = 72h, MEDIA = 48h, ALTA = 24h, CRITICA = 4h.
 */
public class PrazoPorPrioridade implements PrazoSla {

    @Override
    public Duration calcular(ContextoSla contexto) {
        return contexto.prioridade().prazoBase();
    }
}
