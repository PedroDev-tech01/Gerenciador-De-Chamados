package umc.devapp.gerenciadorChamados.entity;

/**
 * Categorias de chamado. Cada categoria pertence a um único {@link TipoChamado}.
 */
public enum Categoria {
    HARDWARE(TipoChamado.MANUTENCAO),
    SOFTWARE(TipoChamado.MANUTENCAO),
    REDE(TipoChamado.MANUTENCAO),
    PREDIAL(TipoChamado.MANUTENCAO),
    ORCAMENTO(TipoChamado.VENDAS),
    NEGOCIACAO(TipoChamado.VENDAS),
    POS_VENDA(TipoChamado.VENDAS),
    TROCA_DEVOLUCAO(TipoChamado.VENDAS);

    private final TipoChamado tipo;

    Categoria(TipoChamado tipo) {
        this.tipo = tipo;
    }

    public boolean pertenceA(TipoChamado tipoChamado) {
        return tipo == tipoChamado;
    }
}
