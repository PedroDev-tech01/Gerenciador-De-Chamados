package br.com.chamados.api.dto;

import br.com.chamados.infraestrutura.seguranca.TokenEmitido;

public record TokenResponse(String token, String tipo, long expiraEmSegundos) {

    public static TokenResponse de(TokenEmitido emitido) {
        return new TokenResponse(emitido.token(), "Bearer", emitido.expiraEmSegundos());
    }
}
