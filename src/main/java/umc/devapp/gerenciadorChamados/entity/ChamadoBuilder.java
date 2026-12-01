package umc.devapp.gerenciadorChamados.entity;

import umc.devapp.gerenciadorChamados.entity.valor.Protocolo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Padrão Builder com interface fluente:
 * o Chamado tem 18 atributos, então em vez de um construtor gigante usamos
 *
 * <pre>
 * Chamado chamado = new ChamadoBuilder()
 *         .comTitulo("Impressora não liga")
 *         .comDescricao("Não liga desde ontem")
 *         .comTipo(TipoChamado.MANUTENCAO)
 *         .comCategoria(Categoria.HARDWARE)
 *         .comPrioridade(Prioridade.ALTA)
 *         .doCliente(cliente)
 *         .abertoEm(agora)
 *         .comPrazoAtendimento(prazo)
 *         .constroi();
 * </pre>
 *
 * As regras de criação (campos obrigatórios, categoria compatível, cliente ativo) ficam no construtor do Chamado,
 * chamado por {@link #constroi()}.
 */
public class ChamadoBuilder {

    private Protocolo protocolo;
    private String titulo;
    private String descricao;
    private TipoChamado tipo;
    private Categoria categoria;
    private Prioridade prioridade = Prioridade.MEDIA;
    private Cliente cliente;
    private String localAtendimento;
    private BigDecimal valorEstimado;
    private LocalDateTime dataAbertura;
    private LocalDateTime prazoAtendimento;

    public ChamadoBuilder comProtocolo(Protocolo protocolo) {
        this.protocolo = protocolo;
        return this;
    }

    public ChamadoBuilder comTitulo(String titulo) {
        this.titulo = titulo;
        return this;
    }

    public ChamadoBuilder comDescricao(String descricao) {
        this.descricao = descricao;
        return this;
    }

    public ChamadoBuilder comTipo(TipoChamado tipo) {
        this.tipo = tipo;
        return this;
    }

    public ChamadoBuilder comCategoria(Categoria categoria) {
        this.categoria = categoria;
        return this;
    }

    public ChamadoBuilder comPrioridade(Prioridade prioridade) {
        this.prioridade = prioridade;
        return this;
    }

    public ChamadoBuilder doCliente(Cliente cliente) {
        this.cliente = cliente;
        return this;
    }

    public ChamadoBuilder comLocalAtendimento(String localAtendimento) {
        this.localAtendimento = localAtendimento;
        return this;
    }

    public ChamadoBuilder comValorEstimado(BigDecimal valorEstimado) {
        this.valorEstimado = valorEstimado;
        return this;
    }

    public ChamadoBuilder abertoEm(LocalDateTime dataAbertura) {
        this.dataAbertura = dataAbertura;
        return this;
    }

    public ChamadoBuilder comPrazoAtendimento(LocalDateTime prazoAtendimento) {
        this.prazoAtendimento = prazoAtendimento;
        return this;
    }

    public Chamado constroi() {  // Padrão Builder: entrega o chamado pronto
        return new Chamado(this);
    }

    Protocolo protocolo() {
        return protocolo;
    }

    String titulo() {
        return titulo;
    }

    String descricao() {
        return descricao;
    }

    TipoChamado tipo() {
        return tipo;
    }

    Categoria categoria() {
        return categoria;
    }

    Prioridade prioridade() {
        return prioridade;
    }

    Cliente cliente() {
        return cliente;
    }

    String localAtendimento() {
        return localAtendimento;
    }

    BigDecimal valorEstimado() {
        return valorEstimado;
    }

    LocalDateTime dataAbertura() {
        return dataAbertura;
    }

    LocalDateTime prazoAtendimento() {
        return prazoAtendimento;
    }
}
