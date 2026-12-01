package umc.devapp.gerenciadorChamados.entity;

import umc.devapp.gerenciadorChamados.entity.valor.Email;
import umc.devapp.gerenciadorChamados.entity.valor.Texto;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Técnico de manutenção ou vendedor (lado "1" do relacionamento Atendente 1:n Chamado).
 */
@Document("atendentes")
@CompoundIndex(name = "email_unico", def = "{'email.endereco': 1}", unique = true)
public class Atendente {

    @Id
    private String id;
    private String nome;
    private Email email;
    @Indexed(unique = true)
    private String matricula;
    private TipoChamado especialidade;
    private boolean ativo;
    private LocalDateTime dataCadastro;

    protected Atendente() {
        // usado pelo Spring Data
    }

    public Atendente(String nome, Email email, String matricula, TipoChamado especialidade,
                     LocalDateTime dataCadastro) {
        this.id = UUID.randomUUID().toString();
        this.nome = Texto.obrigatorio(nome, "nome", 120);
        this.email = Objects.requireNonNull(email, "email");
        this.matricula = Texto.obrigatorio(matricula, "matricula", 30);
        this.especialidade = Objects.requireNonNull(especialidade, "especialidade");
        this.ativo = true;
        this.dataCadastro = Objects.requireNonNull(dataCadastro, "dataCadastro");
    }

    public boolean podeAtender(TipoChamado tipo) {
        return ativo && especialidade == tipo;
    }

    public void desativar() {
        this.ativo = false;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Email getEmail() {
        return email;
    }

    public String getMatricula() {
        return matricula;
    }

    public TipoChamado getEspecialidade() {
        return especialidade;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }
}
