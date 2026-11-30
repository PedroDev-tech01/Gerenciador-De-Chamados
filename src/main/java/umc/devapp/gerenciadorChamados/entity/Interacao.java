package umc.devapp.gerenciadorChamados.entity;

import umc.devapp.gerenciadorChamados.entity.valor.Texto;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Uma mensagem do histórico do chamado (lado "n" do relacionamento Chamado 1:n Interacao).
 */
public record Interacao(String autor, TipoAutor tipoAutor, String mensagem, LocalDateTime dataHora) {

    public Interacao {
        autor = Texto.obrigatorio(autor, "autor", 100);
        mensagem = Texto.obrigatorio(mensagem, "mensagem", 2000);
        Objects.requireNonNull(tipoAutor, "tipoAutor");
        Objects.requireNonNull(dataHora, "dataHora");
    }

    public static Interacao doSistema(String mensagem, LocalDateTime dataHora) {
        return new Interacao("sistema", TipoAutor.SISTEMA, mensagem, dataHora);
    }
}
