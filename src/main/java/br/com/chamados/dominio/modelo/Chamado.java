package br.com.chamados.dominio.modelo;

import br.com.chamados.dominio.valor.Protocolo;
import br.com.chamados.dominio.valor.Texto;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static br.com.chamados.dominio.excecao.RegraNegocioException.exigir;

/**
 * Entidade principal do sistema: um chamado de manutenção ou de vendas.
 *
 * <p>Relacionamentos:
 * <ul>
 *   <li>Cliente 1:n Chamado — referência por {@code clienteId}</li>
 *   <li>Atendente 1:n Chamado — referência por {@code atendenteId}</li>
 *   <li>Chamado 1:n Interacao — documentos embutidos ({@link Interacoes})</li>
 *   <li>Chamado 1:1 Avaliacao — coleção própria com {@code chamadoId} único</li>
 * </ul>
 *
 * <p>Não há setters: o estado só muda por métodos com intenção de negócio
 * (atribuirA, alterarStatus, registrarInteracao...).
 */
@Document("chamados")
@CompoundIndexes({
        @CompoundIndex(name = "protocolo_unico", def = "{'protocolo.valor': 1}", unique = true),
        @CompoundIndex(name = "status_tipo", def = "{'status': 1, 'tipo': 1}")
})
public class Chamado {

    @Id
    private String id;
    private Protocolo protocolo;
    private String titulo;
    private String descricao;
    private TipoChamado tipo;
    private Categoria categoria;
    private Prioridade prioridade;
    private StatusChamado status;
    @Indexed
    private String clienteId;
    @Indexed
    private String atendenteId;
    private String localAtendimento;
    private BigDecimal valorEstimado;
    private LocalDateTime dataAbertura;
    private LocalDateTime prazoAtendimento;
    private LocalDateTime dataAtualizacao;
    private LocalDateTime dataFechamento;
    private Interacoes interacoes;

    protected Chamado() {
        // usado pelo Spring Data
    }

    /**
     * Use {@link ChamadoFactory} para criar chamados: ela valida as regras de abertura e calcula o SLA.
     */
    Chamado(Protocolo protocolo, DadosAbertura dados, String clienteId,
            LocalDateTime dataAbertura, LocalDateTime prazoAtendimento) {
        this.id = UUID.randomUUID().toString();
        this.protocolo = Objects.requireNonNull(protocolo, "protocolo");
        this.titulo = Texto.obrigatorio(dados.titulo(), "titulo", 120);
        this.descricao = Texto.obrigatorio(dados.descricao(), "descricao", 4000);
        this.tipo = Objects.requireNonNull(dados.tipo(), "tipo");
        this.categoria = Objects.requireNonNull(dados.categoria(), "categoria");
        this.prioridade = Objects.requireNonNull(dados.prioridade(), "prioridade");
        this.clienteId = Texto.obrigatorio(clienteId, "clienteId", 64);
        this.localAtendimento = Texto.opcional(dados.localAtendimento(), "localAtendimento", 200);
        exigir(dados.valorEstimado() == null || dados.valorEstimado().signum() >= 0,
                "O valor estimado não pode ser negativo.");
        this.valorEstimado = dados.valorEstimado();
        this.status = StatusChamado.ABERTO;
        this.dataAbertura = dataAbertura;
        this.prazoAtendimento = prazoAtendimento;
        this.dataAtualizacao = dataAbertura;
        this.interacoes = Interacoes.vazia().com(Interacao.doSistema("Chamado aberto com protocolo " + protocolo, dataAbertura));
    }

    public void atribuirA(Atendente atendente, LocalDateTime agora) {
        exigir(!status.finalizado(), "Chamado finalizado não pode ser atribuído.");
        exigir(atendente.podeAtender(tipo), "O atendente " + atendente.getNome() + " não atende chamados de " + tipo + ".");
        this.atendenteId = atendente.getId();
        registrar(Interacao.doSistema("Chamado atribuído a " + atendente.getNome() + ".", agora));
        iniciarAtendimentoSeAberto(agora);
    }

    public void alterarStatus(StatusChamado novoStatus, LocalDateTime agora) {
        exigir(novoStatus != StatusChamado.EM_ATENDIMENTO || atendenteId != null,
                "Atribua um atendente antes de iniciar o atendimento.");
        StatusChamado anterior = status;
        this.status = status.irPara(novoStatus);
        this.dataFechamento = status.finalizado() ? agora : null;
        registrar(Interacao.doSistema("Status alterado de " + anterior + " para " + novoStatus + ".", agora));
    }

    public void registrarInteracao(Interacao interacao) {
        exigir(!status.finalizado(), "Não é possível registrar interações em um chamado " + status + ".");
        registrar(interacao);
    }

    /**
     * Regra do relacionamento 1:1: somente chamados resolvidos podem ser avaliados.
     */
    public void exigirAvaliavel() {
        exigir(status == StatusChamado.RESOLVIDO, "Somente chamados RESOLVIDOS podem ser avaliados.");
    }

    /**
     * Atrasado = ainda em andamento (aberto, em atendimento ou aguardando cliente) e já passou do prazo.
     */
    public boolean atrasado(LocalDateTime agora) {
        return StatusChamado.ativos().contains(status) && agora.isAfter(prazoAtendimento);
    }

    private void iniciarAtendimentoSeAberto(LocalDateTime agora) {
        if (status != StatusChamado.ABERTO) {
            return;
        }
        alterarStatus(StatusChamado.EM_ATENDIMENTO, agora);
    }

    private void registrar(Interacao interacao) {
        this.interacoes = interacoes.com(interacao);
        this.dataAtualizacao = interacao.dataHora();
    }

    public String getId() {
        return id;
    }

    public Protocolo getProtocolo() {
        return protocolo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public TipoChamado getTipo() {
        return tipo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public StatusChamado getStatus() {
        return status;
    }

    public String getClienteId() {
        return clienteId;
    }

    public String getAtendenteId() {
        return atendenteId;
    }

    public String getLocalAtendimento() {
        return localAtendimento;
    }

    public BigDecimal getValorEstimado() {
        return valorEstimado;
    }

    public LocalDateTime getDataAbertura() {
        return dataAbertura;
    }

    public LocalDateTime getPrazoAtendimento() {
        return prazoAtendimento;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public LocalDateTime getDataFechamento() {
        return dataFechamento;
    }

    public Interacoes getInteracoes() {
        return interacoes;
    }
}
