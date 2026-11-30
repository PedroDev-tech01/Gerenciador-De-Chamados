package umc.devapp.gerenciadorChamados.dto;

import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;

import java.time.LocalDateTime;

public record AtendenteResponse(String id, String nome, String email, String matricula,
                                TipoChamado especialidade, boolean ativo, LocalDateTime dataCadastro) {

    public static AtendenteResponse de(Atendente atendente) {
        return new AtendenteResponse(atendente.getId(), atendente.getNome(), atendente.getEmail().endereco(),
                atendente.getMatricula(), atendente.getEspecialidade(), atendente.isAtivo(),
                atendente.getDataCadastro());
    }
}
