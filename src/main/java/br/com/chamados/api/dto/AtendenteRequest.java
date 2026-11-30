package br.com.chamados.api.dto;

import br.com.chamados.dominio.modelo.TipoChamado;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AtendenteRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Email String email,
        @NotBlank @Size(max = 30) String matricula,
        @NotNull TipoChamado especialidade) {
}
