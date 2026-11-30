package br.com.chamados.infraestrutura.seguranca;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Gera o token JWT depois que o usuário se autentica com login e senha.
 */
@Service
public class EmissorDeToken {

    private static final String EMISSOR = "gerenciador-chamados";
    private static final String PREFIXO_PERFIL = "ROLE_";

    private final JwtEncoder codificador;
    private final Duration validade;
    private final Clock relogio;

    public EmissorDeToken(JwtEncoder codificador, PropriedadesSeguranca propriedades, Clock relogio) {
        this.codificador = codificador;
        this.validade = propriedades.jwt().validade();
        this.relogio = relogio;
    }

    public TokenEmitido emitir(Authentication autenticacao) {
        Instant agora = relogio.instant();
        JwtClaimsSet dados = JwtClaimsSet.builder()
                .issuer(EMISSOR)
                .issuedAt(agora)
                .expiresAt(agora.plus(validade))
                .subject(autenticacao.getName())
                .claim("roles", perfisDe(autenticacao))
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = codificador.encode(JwtEncoderParameters.from(cabecalho, dados)).getTokenValue();
        return new TokenEmitido(token, validade.toSeconds());
    }

    private static List<String> perfisDe(Authentication autenticacao) {
        return autenticacao.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(perfil -> perfil.replaceFirst("^" + PREFIXO_PERFIL, ""))
                .toList();
    }
}
