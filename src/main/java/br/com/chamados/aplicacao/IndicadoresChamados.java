package br.com.chamados.aplicacao;

import br.com.chamados.dominio.modelo.StatusChamado;

import java.util.Map;

/**
 * Números do painel: quantidade de chamados por status e quantos estão atrasados.
 */
public record IndicadoresChamados(Map<StatusChamado, Long> porStatus, long atrasados, long total) {
}
