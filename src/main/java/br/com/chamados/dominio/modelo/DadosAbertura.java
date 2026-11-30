package br.com.chamados.dominio.modelo;

import java.math.BigDecimal;

/**
 * Dados informados para abrir um chamado.
 */
public record DadosAbertura(String titulo, String descricao, TipoChamado tipo, Categoria categoria,
                            Prioridade prioridade, String localAtendimento, BigDecimal valorEstimado) {
}
