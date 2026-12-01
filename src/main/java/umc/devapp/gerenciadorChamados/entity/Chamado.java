package umc.devapp.gerenciadorChamados.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import umc.devapp.gerenciadorChamados.entity.valor.Protocolo;
import umc.devapp.gerenciadorChamados.entity.valor.Texto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static umc.devapp.gerenciadorChamados.exception.RegraNegocioException.exigir;

/**
 * Entidade principal: um chamado de manutenção ou de vendas (18 atributos).
 *
 * <p>Relacionamentos:
 * <ul>
 *   <li>Cliente 1 : N Chamado, atributo {@code cliente} (referência ao documento do cliente)</li>
 *   <li>Atendente 1 : N Chamado, atributo {@code atendente}</li>
 *   <li>Chamado 1 : N Interacao, histórico embutido ({@link Interacoes}), composição</li>
 *   <li>Chamado 1 : 1 Avaliacao, atributo {@code avaliacao}, composição</li>
 * </ul>
 *
 * <p>Criação somente pelo {@link ChamadoBuilder}. Não há setters: o estado muda por métodos de negócio.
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
    @DocumentReference
    private Cliente cliente;  // Relacionamento N:1 com Cliente
    @Indexed
    @DocumentReference
    private Atendente atendente;  // Relacionamento N:1 com Atendente
    private String localAtendimento;
    private BigDecimal valorEstimado;
    private LocalDateTime dataAbertura;
    private LocalDateTime prazoAtendimento;
    private LocalDateTime dataAtualizacao;
    private LocalDateTime dataFechamento;
    private Interacoes interacoes;  // Relacionamento 1:N com Interacao
    private Avaliacao avaliacao;  // Relacionamento 1:1 com Avaliacao

    protected Chamado() {
        // usado pelo Spring Data
    }

    Chamado(ChamadoBuilder builder) {  // Padrão Builder: o chamado recebe os dados do builder
        this.cliente = Objects.requireNonNull(builder.cliente(), "O chamado precisa de um cliente.");
        cliente.exigirAtivo();
        this.tipo = Objects.requireNonNull(builder.tipo(), "tipo");
        this.categoria = Objects.requireNonNull(builder.categoria(), "categoria");
        exigir(categoria.pertenceA(tipo), "A categoria " + categoria + " não pertence a chamados de " + tipo + ".");
        this.prioridade = Objects.requireNonNull(builder.prioridade(), "prioridade");
        this.titulo = Texto.obrigatorio(builder.titulo(), "titulo", 120);
        this.descricao = Texto.obrigatorio(builder.descricao(), "descricao", 4000);
        this.localAtendimento = Texto.opcional(builder.localAtendimento(), "localAtendimento", 200);
        exigir(builder.valorEstimado() == null || builder.valorEstimado().signum() >= 0,
                "O valor estimado não pode ser negativo.");
        this.valorEstimado = builder.valorEstimado();
        this.dataAbertura = Objects.requireNonNull(builder.dataAbertura(), "dataAbertura");
        this.prazoAtendimento = Objects.requireNonNull(builder.prazoAtendimento(), "prazoAtendimento");
        this.protocolo = Objects.requireNonNullElseGet(builder.protocolo(), () -> Protocolo.gerar(dataAbertura));
        this.id = UUID.randomUUID().toString();
        this.status = StatusChamado.ABERTO;
        this.dataAtualizacao = dataAbertura;
        this.interacoes = Interacoes.vazia().com(Interacao.doSistema("Chamado aberto com protocolo " + protocolo, dataAbertura));
    }

    public void atribuirA(Atendente novoAtendente, LocalDateTime agora) {
        exigir(!status.finalizado(), "Chamado finalizado não pode ser atribuído.");
        exigir(novoAtendente.isAtivo(), "O atendente " + novoAtendente.getNome() + " está inativo.");
        exigir(novoAtendente.podeAtender(tipo),
                "O atendente " + novoAtendente.getNome() + " não atende chamados de " + tipo + ".");
        this.atendente = novoAtendente;
        registrar(Interacao.doSistema("Chamado atribuído a " + novoAtendente.getNome() + ".", agora));
        iniciarAtendimentoSeAberto(agora);
    }

    public void alterarStatus(StatusChamado novoStatus, LocalDateTime agora) {
        exigir(novoStatus != StatusChamado.EM_ATENDIMENTO || atendente != null,
                "Atribua um atendente antes de iniciar o atendimento.");
        StatusChamado anterior = status;
        this.status = status.irPara(novoStatus);  // Padrão State: usado aqui para mudar o status
        this.dataFechamento = status.finalizado() ? agora : null;
        registrar(Interacao.doSistema("Status alterado de " + anterior + " para " + novoStatus + ".", agora));
    }

    public void registrarInteracao(Interacao interacao) {
        exigir(!status.finalizado(), "Não é possível registrar interações em um chamado " + status + ".");
        registrar(interacao);
    }

    /**
     * Registra no histórico que o cliente foi avisado. Permitido mesmo em chamados finalizados.
     */
    public void registrarNotificacao(String mensagem, LocalDateTime agora) {
        registrar(Interacao.doSistema(mensagem, agora));
    }

    /**
     * Relacionamento 1:1, só chamados RESOLVIDOS e ainda não avaliados recebem avaliação; avaliar fecha o chamado.
     */
    public void avaliar(Avaliacao novaAvaliacao) {  // Relacionamento 1:1: registra a avaliação
        exigir(avaliacao == null, "Este chamado já foi avaliado.");
        exigir(status == StatusChamado.RESOLVIDO, "Somente chamados RESOLVIDOS podem ser avaliados.");
        this.avaliacao = Objects.requireNonNull(novaAvaliacao, "avaliacao");
        alterarStatus(StatusChamado.FECHADO, novaAvaliacao.dataAvaliacao());
    }

    public boolean foiAvaliado() {
        return avaliacao != null;
    }

    /**
     * Atrasado = ainda em andamento e passou do prazo.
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

    public Cliente getCliente() {
        return cliente;
    }

    public Optional<Atendente> getAtendente() {
        return Optional.ofNullable(atendente);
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

    public List<Interacao> listarInteracoes() {
        return interacoes.listar();
    }

    public Interacoes getInteracoes() {
        return interacoes;
    }

    public Optional<Avaliacao> getAvaliacao() {
        return Optional.ofNullable(avaliacao);
    }
}
