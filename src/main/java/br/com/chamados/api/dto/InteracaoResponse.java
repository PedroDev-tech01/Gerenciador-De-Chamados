package br.com.chamados.api.dto;

import br.com.chamados.dominio.modelo.Interacao;
import br.com.chamados.dominio.modelo.TipoAutor;

import java.time.LocalDateTime;

public record InteracaoResponse(String autor, TipoAutor tipoAutor, String mensagem, LocalDateTime dataHora) {

    public static InteracaoResponse de(Interacao interacao) {
        return new InteracaoResponse(interacao.autor(), interacao.tipoAutor(), interacao.mensagem(),
                interacao.dataHora());
    }
}
