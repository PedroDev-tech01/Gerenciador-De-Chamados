package br.com.chamados.dominio.atribuicao;

import br.com.chamados.dominio.modelo.Atendente;

/**
 * Um atendente e a quantidade de chamados ativos sob sua responsabilidade.
 */
public record CargaAtendente(Atendente atendente, long chamadosAtivos) {
}
