package umc.devapp.gerenciadorChamados.dto;

import umc.devapp.gerenciadorChamados.entity.StatusChamado;

import java.util.Map;

/**
 * Números do painel: quantidade de chamados por status e quantos estão atrasados.
 */
public record IndicadoresChamados(Map<StatusChamado, Long> porStatus, long atrasados, long total) {
}
