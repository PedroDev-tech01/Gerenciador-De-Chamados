package umc.devapp.gerenciadorChamados.decorator;

import umc.devapp.gerenciadorChamados.entity.Prioridade;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;

import java.time.LocalDateTime;

/**
 * Informações que as regras de SLA precisam para calcular o prazo de atendimento.
 */
public record ContextoSla(Prioridade prioridade, TipoChamado tipo, LocalDateTime abertura, boolean clienteVip) {
}
