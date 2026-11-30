package umc.devapp.gerenciadorChamados.strategy;

import umc.devapp.gerenciadorChamados.entity.Atendente;

/**
 * Um atendente e a quantidade de chamados ativos sob sua responsabilidade.
 */
public record CargaAtendente(Atendente atendente, long chamadosAtivos) {
}
