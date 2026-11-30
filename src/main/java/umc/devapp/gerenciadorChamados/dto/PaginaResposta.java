package umc.devapp.gerenciadorChamados.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Envelope de paginação estável para o JSON (evita expor a classe interna PageImpl).
 */
public record PaginaResposta<T>(List<T> conteudo, int pagina, int tamanho, long totalElementos, int totalPaginas) {

    public static <E, T> PaginaResposta<T> de(Page<E> pagina, Function<E, T> conversor) {
        Page<T> convertida = pagina.map(conversor);
        return new PaginaResposta<>(convertida.getContent(), convertida.getNumber(), convertida.getSize(),
                convertida.getTotalElements(), convertida.getTotalPages());
    }
}
