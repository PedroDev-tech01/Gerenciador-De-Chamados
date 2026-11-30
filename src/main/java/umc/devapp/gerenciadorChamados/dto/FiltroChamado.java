package umc.devapp.gerenciadorChamados.dto;

import umc.devapp.gerenciadorChamados.entity.Prioridade;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;

/**
 * Filtros opcionais da listagem de chamados. Campos nulos são ignorados.
 */
public record FiltroChamado(StatusChamado status, TipoChamado tipo, Prioridade prioridade) {

    public static FiltroChamado semFiltros() {
        return new FiltroChamado(null, null, null);
    }
}
