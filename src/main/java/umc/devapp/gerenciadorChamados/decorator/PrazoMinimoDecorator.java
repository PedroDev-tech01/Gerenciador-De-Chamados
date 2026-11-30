package umc.devapp.gerenciadorChamados.decorator;

import java.time.Duration;
import java.util.Objects;

/**
 * Decorator concreto: garante um prazo mínimo realista, mesmo após todas as reduções.
 */
public class PrazoMinimoDecorator extends PrazoSlaDecorator {

    private final Duration minimo;

    public PrazoMinimoDecorator(PrazoSla envolvido, Duration minimo) {
        super(envolvido);
        this.minimo = Objects.requireNonNull(minimo, "minimo");
    }

    @Override
    protected Duration ajustar(Duration prazoAtual, ContextoSla contexto) {
        if (prazoAtual.compareTo(minimo) >= 0) {
            return prazoAtual;
        }
        return minimo;
    }
}
