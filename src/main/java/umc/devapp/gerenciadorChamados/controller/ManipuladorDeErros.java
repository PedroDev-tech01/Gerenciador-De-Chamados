package umc.devapp.gerenciadorChamados.controller;

import umc.devapp.gerenciadorChamados.exception.ConflitoException;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.exception.RegraNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Traduz exceções em respostas padronizadas no formato RFC 7807 (application/problem+json).
 * Nunca expõe stack trace nem detalhes internos ao cliente.
 */
@RestControllerAdvice
public class ManipuladorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ManipuladorDeErros.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)  // REST: id inexistente devolve 404
    public ProblemDetail naoEncontrado(RecursoNaoEncontradoException erro) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", erro.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    public ProblemDetail conflito(ConflitoException erro) {
        return problema(HttpStatus.CONFLICT, "Conflito", erro.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ProblemDetail chaveDuplicada(DuplicateKeyException erro) {
        return problema(HttpStatus.CONFLICT, "Conflito", "Já existe um registro com estes dados únicos.");
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ProblemDetail regraDeNegocio(RegraNegocioException erro) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negócio violada", erro.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail naoAutenticado(AuthenticationException erro) {
        return problema(HttpStatus.UNAUTHORIZED, "Não autenticado", "Usuário ou senha inválidos.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail acessoNegado(AccessDeniedException erro) {
        return problema(HttpStatus.FORBIDDEN, "Acesso negado", "Seu perfil não permite esta operação.");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInesperado(Exception erro) {
        LOG.error("Erro inesperado", erro);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", "Ocorreu um erro inesperado.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(@NonNull MethodArgumentNotValidException erro,
                                                                  @NonNull HttpHeaders cabecalhos,
                                                                  @NonNull HttpStatusCode status,
                                                                  @NonNull WebRequest requisicao) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "Um ou mais campos estão inválidos.");
        problema.setProperty("campos", camposInvalidos(erro));
        return ResponseEntity.badRequest().body(problema);
    }

    private static Map<String, String> camposInvalidos(MethodArgumentNotValidException erro) {
        return erro.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        campo -> Objects.requireNonNullElse(campo.getDefaultMessage(), "valor inválido"),
                        (primeira, segunda) -> primeira));
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        return problema;
    }
}
