package umc.devapp.gerenciadorChamados.exception;

/**
 * Violação de uma regra de negócio do domínio (resposta HTTP 422).
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }

    /**
     * Guard clause usada no lugar de if/else (Calistenia: "não use else").
     */
    public static void exigir(boolean condicao, String mensagem) {
        if (condicao) {
            return;
        }
        throw new RegraNegocioException(mensagem);
    }
}
