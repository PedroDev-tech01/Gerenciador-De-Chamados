package umc.devapp.gerenciadorChamados.decorator;

import java.time.Duration;

/**
 * Componente do padrão Decorator: calcula o prazo de atendimento (SLA) de um chamado.
 *
 * <p>Implementado em Java puro, sem framework: as regras são empilhadas com {@code new}
 * em {@link PrazoSlaFactory}.
 */
public interface PrazoSla {

    Duration calcular(ContextoSla contexto);
}
