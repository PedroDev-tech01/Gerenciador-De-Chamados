package umc.devapp.gerenciadorChamados.entity;

import umc.devapp.gerenciadorChamados.Fixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Coleção de primeira classe: Interacoes")
class InteracoesTest {

    @Test
    @DisplayName("é imutável: registrar devolve uma nova coleção")
    void imutavel() {
        Interacoes vazia = Interacoes.vazia();

        Interacoes comUma = vazia.com(Interacao.doSistema("Aberto", Fixtures.QUARTA));

        assertEquals(0, vazia.quantidade());
        assertEquals(1, comUma.quantidade());
        assertThrows(UnsupportedOperationException.class,
                () -> comUma.listar().add(Interacao.doSistema("x", Fixtures.QUARTA)));
    }

    @Test
    @DisplayName("última interação de coleção vazia é vazia")
    void ultimaVazia() {
        assertTrue(Interacoes.vazia().ultima().isEmpty());
    }
}
