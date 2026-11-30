package umc.devapp.gerenciadorChamados.command;

import java.time.LocalDateTime;

/**
 * Informações de quem executa a ação: autor (vem do token), observação opcional e momento.
 */
public record DadosAcao(String autor, String observacao, LocalDateTime momento) {

    public boolean temObservacao() {
        return observacao != null && !observacao.isBlank();
    }
}
