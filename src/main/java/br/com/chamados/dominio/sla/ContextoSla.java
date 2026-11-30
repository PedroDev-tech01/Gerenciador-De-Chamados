package br.com.chamados.dominio.sla;

import br.com.chamados.dominio.modelo.Prioridade;
import br.com.chamados.dominio.modelo.TipoChamado;

import java.time.LocalDateTime;

/**
 * Informações que as regras de SLA precisam para calcular o prazo de atendimento.
 */
public record ContextoSla(Prioridade prioridade, TipoChamado tipo, LocalDateTime abertura, boolean clienteVip) {
}
