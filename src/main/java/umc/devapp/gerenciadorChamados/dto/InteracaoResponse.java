package umc.devapp.gerenciadorChamados.dto;

import umc.devapp.gerenciadorChamados.entity.Interacao;
import umc.devapp.gerenciadorChamados.entity.TipoAutor;

import java.time.LocalDateTime;

public record InteracaoResponse(String autor, TipoAutor tipoAutor, String mensagem, LocalDateTime dataHora) {

    public static InteracaoResponse de(Interacao interacao) {
        return new InteracaoResponse(interacao.autor(), interacao.tipoAutor(), interacao.mensagem(),
                interacao.dataHora());
    }
}
