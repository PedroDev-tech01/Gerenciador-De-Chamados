package umc.devapp.gerenciadorChamados.dto;

import java.util.Optional;

/**
 * Corpo opcional. Sem {@code atendenteId}, o sistema escolhe o atendente com menor carga.
 */
public record AtribuirRequest(String atendenteId) {

    public static Optional<String> atendenteDe(AtribuirRequest requisicao) {
        return Optional.ofNullable(requisicao)
                .map(AtribuirRequest::atendenteId)
                .filter(id -> !id.isBlank());
    }
}
