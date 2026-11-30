package br.com.chamados.dominio.modelo;

/**
 * Filtros opcionais da listagem de chamados. Campos nulos são ignorados.
 */
public record FiltroChamado(StatusChamado status, TipoChamado tipo, Prioridade prioridade) {

    public static FiltroChamado semFiltros() {
        return new FiltroChamado(null, null, null);
    }
}
