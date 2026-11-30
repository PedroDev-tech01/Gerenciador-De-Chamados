package umc.devapp.gerenciadorChamados.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import umc.devapp.gerenciadorChamados.entity.Categoria;
import umc.devapp.gerenciadorChamados.entity.Prioridade;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;

import java.math.BigDecimal;

/**
 * DTO (record) de entrada para abrir um chamado.
 */
public record AbrirChamadoRequest(
        @NotBlank String clienteId,
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 4000) String descricao,
        @NotNull TipoChamado tipo,
        @NotNull Categoria categoria,
        @NotNull Prioridade prioridade,
        @Size(max = 200) String localAtendimento,
        @PositiveOrZero BigDecimal valorEstimado) {
}
