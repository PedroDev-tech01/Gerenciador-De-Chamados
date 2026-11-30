package br.com.chamados.api.dto;

import br.com.chamados.dominio.modelo.Categoria;
import br.com.chamados.dominio.modelo.DadosAbertura;
import br.com.chamados.dominio.modelo.Prioridade;
import br.com.chamados.dominio.modelo.TipoChamado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AbrirChamadoRequest(
        @NotBlank String clienteId,
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 4000) String descricao,
        @NotNull TipoChamado tipo,
        @NotNull Categoria categoria,
        @NotNull Prioridade prioridade,
        @Size(max = 200) String localAtendimento,
        @PositiveOrZero BigDecimal valorEstimado) {

    public DadosAbertura paraDados() {
        return new DadosAbertura(titulo, descricao, tipo, categoria, prioridade, localAtendimento, valorEstimado);
    }
}
