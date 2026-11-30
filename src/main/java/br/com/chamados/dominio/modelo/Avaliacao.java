package br.com.chamados.dominio.modelo;

import br.com.chamados.dominio.valor.Nota;
import br.com.chamados.dominio.valor.Texto;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Avaliação do atendimento. Relacionamento Chamado 1:1 Avaliacao:
 * o índice único em {@code chamadoId} garante, no banco, no máximo uma avaliação por chamado.
 */
@Document("avaliacoes")
public class Avaliacao {

    @Id
    private String id;
    @Indexed(unique = true)
    private String chamadoId;
    private Nota nota;
    private String comentario;
    private boolean problemaResolvido;
    private LocalDateTime dataAvaliacao;

    protected Avaliacao() {
        // usado pelo Spring Data
    }

    public Avaliacao(String chamadoId, Nota nota, String comentario, boolean problemaResolvido,
                     LocalDateTime dataAvaliacao) {
        this.id = UUID.randomUUID().toString();
        this.chamadoId = Texto.obrigatorio(chamadoId, "chamadoId", 64);
        this.nota = Objects.requireNonNull(nota, "nota");
        this.comentario = Texto.opcional(comentario, "comentario", 1000);
        this.problemaResolvido = problemaResolvido;
        this.dataAvaliacao = Objects.requireNonNull(dataAvaliacao, "dataAvaliacao");
    }

    public String getId() {
        return id;
    }

    public String getChamadoId() {
        return chamadoId;
    }

    public Nota getNota() {
        return nota;
    }

    public String getComentario() {
        return comentario;
    }

    public boolean isProblemaResolvido() {
        return problemaResolvido;
    }

    public LocalDateTime getDataAvaliacao() {
        return dataAvaliacao;
    }
}
