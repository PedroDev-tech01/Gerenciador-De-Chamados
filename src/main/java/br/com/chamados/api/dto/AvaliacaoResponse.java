package br.com.chamados.api.dto;

import br.com.chamados.dominio.modelo.Avaliacao;

import java.time.LocalDateTime;

public record AvaliacaoResponse(String id, String chamadoId, int nota, String comentario,
                                boolean problemaResolvido, LocalDateTime dataAvaliacao) {

    public static AvaliacaoResponse de(Avaliacao avaliacao) {
        return new AvaliacaoResponse(avaliacao.getId(), avaliacao.getChamadoId(), avaliacao.getNota().valor(),
                avaliacao.getComentario(), avaliacao.isProblemaResolvido(), avaliacao.getDataAvaliacao());
    }
}
