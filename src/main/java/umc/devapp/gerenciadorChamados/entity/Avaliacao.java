package umc.devapp.gerenciadorChamados.entity;

import umc.devapp.gerenciadorChamados.entity.valor.Nota;
import umc.devapp.gerenciadorChamados.entity.valor.Texto;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Avaliação do atendimento. Relacionamento <b>Chamado 1 : 1 Avaliacao</b>
 * (como Funcionario 1 : 1 Endereco, Aula09): o chamado guarda no máximo uma avaliação.
 */
public record Avaliacao(Nota nota, String comentario, boolean problemaResolvido, LocalDateTime dataAvaliacao) {

    public Avaliacao {
        Objects.requireNonNull(nota, "nota");
        comentario = Texto.opcional(comentario, "comentario", 1000);
        Objects.requireNonNull(dataAvaliacao, "dataAvaliacao");
    }
}
