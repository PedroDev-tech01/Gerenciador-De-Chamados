package umc.devapp.gerenciadorChamados.entity;

import java.time.Duration;

/**
 * Prioridade do chamado e o prazo base de atendimento (SLA) de cada uma.
 */
public enum Prioridade {
    BAIXA(Duration.ofHours(72)),
    MEDIA(Duration.ofHours(48)),
    ALTA(Duration.ofHours(24)),
    CRITICA(Duration.ofHours(4));

    private final Duration prazoBase;

    Prioridade(Duration prazoBase) {
        this.prazoBase = prazoBase;
    }

    public Duration prazoBase() {
        return prazoBase;
    }
}
