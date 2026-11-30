package umc.devapp.gerenciadorChamados.controller;

import umc.devapp.gerenciadorChamados.Fixtures;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

/**
 * Relógio fixo para os testes de controller.
 */
@TestConfiguration
class RelogioDeTeste {

    @Bean
    Clock relogio() {
        return Fixtures.relogioEm(Fixtures.QUARTA);
    }
}
