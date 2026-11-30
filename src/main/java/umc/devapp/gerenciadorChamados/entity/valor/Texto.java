package umc.devapp.gerenciadorChamados.entity.valor;

import static umc.devapp.gerenciadorChamados.exception.RegraNegocioException.exigir;

/**
 * Utilitário para validar textos obrigatórios do domínio.
 */
public final class Texto {

    private Texto() {
    }

    public static String obrigatorio(String valor, String campo, int tamanhoMaximo) {
        exigir(valor != null && !valor.isBlank(), "O campo " + campo + " é obrigatório.");
        return opcional(valor, campo, tamanhoMaximo);
    }

    public static String opcional(String valor, String campo, int tamanhoMaximo) {
        String limpo = valor == null ? null : valor.strip();
        exigir(limpo == null || limpo.length() <= tamanhoMaximo,
                "O campo " + campo + " aceita no máximo " + tamanhoMaximo + " caracteres.");
        return limpo;
    }
}
