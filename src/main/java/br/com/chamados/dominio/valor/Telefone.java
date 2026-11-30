package br.com.chamados.dominio.valor;

import static br.com.chamados.dominio.excecao.RegraNegocioException.exigir;

/**
 * Telefone brasileiro com DDD (10 ou 11 dígitos).
 */
public record Telefone(String numero) {

    public Telefone {
        String digitos = numero == null ? "" : numero.replaceAll("\\D", "");
        exigir(digitos.length() == 10 || digitos.length() == 11, "Telefone inválido: informe DDD + número.");
        numero = digitos;
    }

    @Override
    public String toString() {
        return numero;
    }
}
