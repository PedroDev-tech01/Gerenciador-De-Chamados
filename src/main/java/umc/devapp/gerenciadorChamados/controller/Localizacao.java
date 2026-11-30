package umc.devapp.gerenciadorChamados.controller;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Monta o cabeçalho Location das respostas 201 Created (padrão REST).
 */
final class Localizacao {

    private Localizacao() {
    }

    static URI doNovoRecurso(String id) {
        return ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
    }

    static URI daRequisicaoAtual() {
        return ServletUriComponentsBuilder.fromCurrentRequest().build().toUri();
    }
}
