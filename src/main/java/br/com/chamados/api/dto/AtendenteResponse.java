package br.com.chamados.api.dto;

import br.com.chamados.dominio.modelo.Atendente;
import br.com.chamados.dominio.modelo.TipoChamado;

import java.time.LocalDateTime;

public record AtendenteResponse(String id, String nome, String email, String matricula,
                                TipoChamado especialidade, boolean ativo, LocalDateTime dataCadastro) {

    public static AtendenteResponse de(Atendente atendente) {
        return new AtendenteResponse(atendente.getId(), atendente.getNome(), atendente.getEmail().endereco(),
                atendente.getMatricula(), atendente.getEspecialidade(), atendente.isAtivo(),
                atendente.getDataCadastro());
    }
}
