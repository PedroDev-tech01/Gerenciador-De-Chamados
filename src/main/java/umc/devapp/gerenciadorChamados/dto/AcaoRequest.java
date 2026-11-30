package umc.devapp.gerenciadorChamados.dto;

import jakarta.validation.constraints.Size;

/**
 * Corpo opcional de uma ação (Command) sobre o chamado.
 */
public record AcaoRequest(@Size(max = 2000) String observacao) {

    public static String observacaoDe(AcaoRequest requisicao) {
        return requisicao == null ? null : requisicao.observacao();
    }
}
