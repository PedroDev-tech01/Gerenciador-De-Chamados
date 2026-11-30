package umc.devapp.gerenciadorChamados.dto;

import umc.devapp.gerenciadorChamados.entity.TipoAutor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * O autor da interação é o usuário autenticado (vem do token, não do corpo).
 * {@code tipoAutor} indica se a mensagem é do atendente ou foi passada pelo cliente.
 */
public record InteracaoRequest(@NotNull TipoAutor tipoAutor, @NotBlank @Size(max = 2000) String mensagem) {
}
