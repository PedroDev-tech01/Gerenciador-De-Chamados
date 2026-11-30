package umc.devapp.gerenciadorChamados.dto;

import umc.devapp.gerenciadorChamados.security.TokenEmitido;

public record TokenResponse(String token, String tipo, long expiraEmSegundos) {

    public static TokenResponse de(TokenEmitido emitido) {
        return new TokenResponse(emitido.token(), "Bearer", emitido.expiraEmSegundos());
    }
}
