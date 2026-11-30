package br.com.chamados.dominio.valor;

import static br.com.chamados.dominio.excecao.RegraNegocioException.exigir;

/**
 * Nota de satisfação do atendimento (1 a 5).
 */
public record Nota(int valor) {

    private static final int MINIMA = 1;
    private static final int MAXIMA = 5;
    private static final int SATISFATORIA = 4;

    public Nota {
        exigir(valor >= MINIMA && valor <= MAXIMA, "A nota deve estar entre 1 e 5.");
    }

    public boolean satisfatoria() {
        return valor >= SATISFATORIA;
    }
}
