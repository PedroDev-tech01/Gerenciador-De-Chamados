package umc.devapp.gerenciadorChamados.decorator;

import java.time.Duration;
import java.util.Objects;

/**
 * Decorator abstrato: guarda o {@link PrazoSla} "envolvido", delega o cálculo para ele
 * e depois aplica o seu próprio ajuste. Cada nova regra de SLA é uma nova subclasse,
 * sem alterar as existentes (Princípio Aberto/Fechado).
 */
public abstract class PrazoSlaDecorator implements PrazoSla {

    private final PrazoSla envolvido;

    protected PrazoSlaDecorator(PrazoSla envolvido) {
        this.envolvido = Objects.requireNonNull(envolvido, "envolvido");
    }

    @Override
    public final Duration calcular(ContextoSla contexto) {  // Padrão Decorator: chama o prazo envolvido e ajusta
        Duration prazoAtual = envolvido.calcular(contexto);
        return ajustar(prazoAtual, contexto);
    }

    protected abstract Duration ajustar(Duration prazoAtual, ContextoSla contexto);
}
