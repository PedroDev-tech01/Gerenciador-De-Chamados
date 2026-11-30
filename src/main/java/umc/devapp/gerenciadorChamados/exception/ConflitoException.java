package umc.devapp.gerenciadorChamados.exception;

/**
 * O recurso já existe ou conflita com o estado atual (resposta HTTP 409).
 */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }

    public static void seVerdadeiro(boolean condicao, String mensagem) {
        if (!condicao) {
            return;
        }
        throw new ConflitoException(mensagem);
    }
}
