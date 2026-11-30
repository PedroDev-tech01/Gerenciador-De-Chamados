package umc.devapp.gerenciadorChamados.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

/**
 * Configurações de segurança lidas do application.yml / variáveis de ambiente.
 */
@ConfigurationProperties(prefix = "app.seguranca")
public record PropriedadesSeguranca(ConfiguracaoJwt jwt, Credencial admin, Credencial atendenteDemo,
                                    List<String> origensPermitidas) {

    public record ConfiguracaoJwt(String segredo, Duration validade) {
    }

    public record Credencial(String login, String senha) {
    }
}
