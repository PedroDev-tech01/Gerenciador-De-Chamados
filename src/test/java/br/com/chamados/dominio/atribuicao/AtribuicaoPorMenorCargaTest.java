package br.com.chamados.dominio.atribuicao;

import br.com.chamados.Fixtures;
import br.com.chamados.dominio.modelo.Atendente;
import br.com.chamados.dominio.modelo.TipoChamado;
import br.com.chamados.dominio.valor.Email;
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
        Atendente ocupado = Fixtures.tecnico();
        Atendente livre = new Atendente("Carlos", new Email("carlos@suporte.com"), "T002",
                TipoChamado.MANUTENCAO, Fixtures.QUARTA);

        List<CargaAtendente> cargas = List.of(new CargaAtendente(ocupado, 5), new CargaAtendente(livre, 1));

        assertEquals(livre, estrategia.escolher(TipoChamado.MANUTENCAO, cargas).orElseThrow());
    }

    @Test
    @DisplayName("ignora atendentes de outra especialidade, mesmo com carga menor")
    void ignoraOutraEspecialidade() {
        Atendente tecnico = Fixtures.tecnico();
        List<CargaAtendente> cargas = List.of(
                new CargaAtendente(Fixtures.vendedor(), 0), new CargaAtendente(tecnico, 3));

        assertEquals(tecnico, estrategia.escolher(TipoChamado.MANUTENCAO, cargas).orElseThrow());
    }

    @Test
    @DisplayName("sem candidatos aptos, não escolhe ninguém")
    void semCandidatos() {
        List<CargaAtendente> cargas = List.of(new CargaAtendente(Fixtures.vendedor(), 0));

        assertTrue(estrategia.escolher(TipoChamado.MANUTENCAO, cargas).isEmpty());
    }
}
