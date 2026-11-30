package umc.devapp.gerenciadorChamados.strategy;

import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Strategy: atribuição por menor carga")
class AtribuicaoPorMenorCargaTest {

    private final EstrategiaAtribuicao estrategia = new AtribuicaoPorMenorCarga();

    @Test
    @DisplayName("escolhe o técnico com menos chamados ativos")
    void menorCarga() {
        // Arrange
        Atendente ocupado = Fixtures.tecnico();
        Atendente livre = new Atendente("Carlos", new Email("carlos@suporte.com"), "T002",
                TipoChamado.MANUTENCAO, Fixtures.QUARTA);

        List<CargaAtendente> cargas = List.of(new CargaAtendente(ocupado, 5), new CargaAtendente(livre, 1));

        // Act + Assert
        assertEquals(livre, estrategia.escolher(TipoChamado.MANUTENCAO, cargas).orElseThrow());
    }

    @Test
    @DisplayName("ignora atendentes de outra especialidade, mesmo com carga menor")
    void ignoraOutraEspecialidade() {
        // Arrange
        Atendente tecnico = Fixtures.tecnico();
        List<CargaAtendente> cargas = List.of(
                new CargaAtendente(Fixtures.vendedor(), 0), new CargaAtendente(tecnico, 3));

        // Act + Assert
        assertEquals(tecnico, estrategia.escolher(TipoChamado.MANUTENCAO, cargas).orElseThrow());
    }

    @Test
    @DisplayName("sem candidatos aptos, não escolhe ninguém")
    void semCandidatos() {
        // Arrange
        List<CargaAtendente> cargas = List.of(new CargaAtendente(Fixtures.vendedor(), 0));

        // Act + Assert
        assertTrue(estrategia.escolher(TipoChamado.MANUTENCAO, cargas).isEmpty());
    }
}
