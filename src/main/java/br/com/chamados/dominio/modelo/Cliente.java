package br.com.chamados.dominio.modelo;

import br.com.chamados.dominio.excecao.RegraNegocioException;
import br.com.chamados.dominio.valor.Documento;
import br.com.chamados.dominio.valor.Email;
import br.com.chamados.dominio.valor.Telefone;
import br.com.chamados.dominio.valor.Texto;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Cliente que solicita chamados (lado "1" do relacionamento Cliente 1:n Chamado).
 */
@Document("clientes")
@CompoundIndexes({
        @CompoundIndex(name = "email_unico", def = "{'email.endereco': 1}", unique = true),
        @CompoundIndex(name = "documento_unico", def = "{'documento.numero': 1}", unique = true)
})
public class Cliente {

    @Id
    private String id;
    private String nome;
    private Email email;
    private Telefone telefone;
    private Documento documento;
    private String empresa;
    private boolean vip;
    private boolean ativo;
    private LocalDateTime dataCadastro;

    protected Cliente() {
        // usado pelo Spring Data
    }

    public Cliente(DadosCliente dados, LocalDateTime dataCadastro) {
        this.id = UUID.randomUUID().toString();
        atualizar(dados);
        this.ativo = true;
        this.dataCadastro = Objects.requireNonNull(dataCadastro);
    }

    public final void atualizar(DadosCliente dados) {
        this.nome = Texto.obrigatorio(dados.nome(), "nome", 120);
        this.email = Objects.requireNonNull(dados.email(), "email");
        this.telefone = Objects.requireNonNull(dados.telefone(), "telefone");
        this.documento = Objects.requireNonNull(dados.documento(), "documento");
        this.empresa = Texto.opcional(dados.empresa(), "empresa", 120);
        this.vip = dados.vip();
    }

    public void desativar() {
        this.ativo = false;
    }

    public void exigirAtivo() {
        RegraNegocioException.exigir(ativo, "O cliente " + nome + " está inativo.");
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

    public Telefone getTelefone() {
        return telefone;
    }

    public Documento getDocumento() {
        return documento;
    }

    public String getEmpresa() {
        return empresa;
    }

    public boolean isVip() {
        return vip;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }
}
