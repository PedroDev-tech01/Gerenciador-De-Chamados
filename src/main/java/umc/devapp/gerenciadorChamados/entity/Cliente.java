package umc.devapp.gerenciadorChamados.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import umc.devapp.gerenciadorChamados.entity.valor.Documento;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
import umc.devapp.gerenciadorChamados.entity.valor.Telefone;
import umc.devapp.gerenciadorChamados.entity.valor.Texto;
import umc.devapp.gerenciadorChamados.exception.RegraNegocioException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Cliente que solicita chamados.
 *
 * <p>Relacionamento Cliente 1 : N Chamado (como Departamento 1 : N Funcionario):
 * a lista {@code chamados} é carregada sob demanda a partir dos chamados que apontam para este cliente.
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
    private CanalNotificacao canalPreferido;
    private boolean ativo;
    private LocalDateTime dataCadastro;

    @ReadOnlyProperty
    @DocumentReference(lookup = "{ 'cliente' : ?#{#self._id} }", lazy = true)
    private List<Chamado> chamados;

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
        this.canalPreferido = Objects.requireNonNullElse(dados.canalPreferido(), CanalNotificacao.EMAIL);
    }

    public void desativar() {
        this.ativo = false;
    }

    public void exigirAtivo() {
        RegraNegocioException.exigir(ativo, "O cliente " + nome + " está inativo.");
    }

    /**
     * Lado "N" do relacionamento Cliente 1:N Chamado.
     */
    public List<Chamado> listarChamados() {  // Relacionamento 1:N: chamados do cliente
        if (chamados == null) {
            return List.of();
        }
        return List.copyOf(chamados);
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

    public CanalNotificacao getCanalPreferido() {
        return canalPreferido;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }
}
