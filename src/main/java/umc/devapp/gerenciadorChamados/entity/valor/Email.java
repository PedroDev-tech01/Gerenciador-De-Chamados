package umc.devapp.gerenciadorChamados.entity.valor;

import java.util.Locale;
import java.util.regex.Pattern;

import static umc.devapp.gerenciadorChamados.exception.RegraNegocioException.exigir;

/**
 * Value Object (Calistenia: "encapsule tipos primitivos e strings").
 */
public record Email(String endereco) {

    private static final Pattern FORMATO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    public Email {
        exigir(endereco != null && FORMATO.matcher(endereco.strip()).matches(), "E-mail inválido: " + endereco);
        endereco = endereco.strip().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return endereco;
    }
}
