package umc.devapp.gerenciadorChamados.entity.valor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import static umc.devapp.gerenciadorChamados.exception.RegraNegocioException.exigir;

/**
 * Número de protocolo entregue ao cliente. Formato: CH20261129-A1B2C3.
 */
public record Protocolo(String valor) {

    private static final Pattern FORMATO = Pattern.compile("^CH\\d{8}-[A-Z0-9]{6}$");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("yyyyMMdd");

    public Protocolo {
        exigir(valor != null && FORMATO.matcher(valor).matches(), "Protocolo inválido: " + valor);
    }

    public static Protocolo gerar(LocalDateTime momento) {
        String sufixo = UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
        return new Protocolo("CH" + momento.format(DATA) + "-" + sufixo);
    }

    @Override
    public String toString() {
        return valor;
    }
}
