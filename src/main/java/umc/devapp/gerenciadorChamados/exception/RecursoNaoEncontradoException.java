package umc.devapp.gerenciadorChamados.exception;

/**
 * O recurso pedido não existe (resposta HTTP 404).
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, String identificador) {
        super(recurso + " não encontrado(a): " + identificador);
    }
}
