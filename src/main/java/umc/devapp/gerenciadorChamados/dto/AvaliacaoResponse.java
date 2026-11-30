package umc.devapp.gerenciadorChamados.dto;

import umc.devapp.gerenciadorChamados.entity.Avaliacao;

import java.time.LocalDateTime;

public record AvaliacaoResponse(String chamadoId, int nota, String comentario, boolean problemaResolvido,
                                LocalDateTime dataAvaliacao) {

    public static AvaliacaoResponse de(String chamadoId, Avaliacao avaliacao) {
        return new AvaliacaoResponse(chamadoId, avaliacao.nota().valor(), avaliacao.comentario(),
                avaliacao.problemaResolvido(), avaliacao.dataAvaliacao());
    }
}
