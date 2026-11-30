package br.com.chamados.api.dto;

import br.com.chamados.dominio.modelo.StatusChamado;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AlterarStatusRequest(@NotNull StatusChamado status, @Size(max = 2000) String observacao) {
}
