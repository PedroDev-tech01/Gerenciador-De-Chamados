package br.com.chamados.dominio.modelo;

import br.com.chamados.Fixtures;
import br.com.chamados.dominio.excecao.RegraNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Chamado")
class ChamadoTest {

    private final LocalDateTime depois = Fixtures.QUARTA.plusHours(1);

    @Test
    @DisplayName("nasce ABERTO, com protocolo e uma interação do sistema")
    void abertura() {
        Chamado chamado = Fixtures.chamadoDeManutencao();

        assertEquals(StatusChamado.ABERTO, chamado.getStatus());
        assertNotNull(chamado.getProtocolo());
        assertNotNull(chamado.getId());
        assertEquals(1, chamado.getInteracoes().quantidade());
        assertEquals(Fixtures.QUARTA.plusHours(48), chamado.getPrazoAtendimento());
    }

    @Test
    @DisplayName("atribuir a um técnico inicia o atendimento")
    void atribuicaoIniciaAtendimento() {
        Chamado chamado = Fixtures.chamadoDeManutencao();
        Atendente tecnico = Fixtures.tecnico();

        chamado.atribuirA(tecnico, depois);

        assertEquals(tecnico.getId(), chamado.getAtendenteId());
        assertEquals(StatusChamado.EM_ATENDIMENTO, chamado.getStatus());
        assertEquals(depois, chamado.getDataAtualizacao());
    }

    @Test
    @DisplayName("vendedor não pode assumir chamado de manutenção")
    void especialidadeIncompativel() {
        Chamado chamado = Fixtures.chamadoDeManutencao();

        assertThrows(RegraNegocioException.class, () -> chamado.atribuirA(Fixtures.vendedor(), depois));
    }

    @Test
    @DisplayName("atendente inativo não recebe chamados")
    void atendenteInativo() {
        Chamado chamado = Fixtures.chamadoDeManutencao();
        Atendente tecnico = Fixtures.tecnico();
        tecnico.desativar();

        assertThrows(RegraNegocioException.class, () -> chamado.atribuirA(tecnico, depois));
    }

    @Test
    @DisplayName("não inicia atendimento sem atendente")
    void atendimentoExigeAtendente() {
        Chamado chamado = Fixtures.chamadoDeManutencao();

        assertThrows(RegraNegocioException.class,
                () -> chamado.alterarStatus(StatusChamado.EM_ATENDIMENTO, depois));
    }

    @Test
    @DisplayName("cancelar registra data de fechamento e bloqueia novas interações")
    void cancelamento() {
        Chamado chamado = Fixtures.chamadoDeManutencao();

        chamado.alterarStatus(StatusChamado.CANCELADO, depois);

        assertEquals(depois, chamado.getDataFechamento());
        Interacao mensagem = new Interacao("maria", TipoAutor.CLIENTE, "Ainda preciso de ajuda", depois);
        assertThrows(RegraNegocioException.class, () -> chamado.registrarInteracao(mensagem));
    }

    @Test
    @DisplayName("chamado resolvido pode ser reaberto e continua sem data de fechamento")
    void reabertura() {
        Chamado chamado = Fixtures.chamadoDeManutencao();
        chamado.atribuirA(Fixtures.tecnico(), depois);
        chamado.alterarStatus(StatusChamado.RESOLVIDO, depois);

        chamado.alterarStatus(StatusChamado.EM_ATENDIMENTO, depois.plusHours(1));

        assertEquals(StatusChamado.EM_ATENDIMENTO, chamado.getStatus());
        assertNull(chamado.getDataFechamento());
    }

    @Test
    @DisplayName("fechar registra a data de fechamento")
    void fechamento() {
        Chamado chamado = Fixtures.chamadoDeManutencao();
        chamado.atribuirA(Fixtures.tecnico(), depois);
        chamado.alterarStatus(StatusChamado.RESOLVIDO, depois);

        chamado.alterarStatus(StatusChamado.FECHADO, depois.plusHours(2));

        assertEquals(depois.plusHours(2), chamado.getDataFechamento());
    }

    @Test
    @DisplayName("somente chamado RESOLVIDO pode ser avaliado")
    void avaliavel() {
        Chamado chamado = Fixtures.chamadoDeManutencao();

        assertThrows(RegraNegocioException.class, chamado::exigirAvaliavel);
    }

    @Test
    @DisplayName("fica atrasado depois do prazo, a não ser que esteja finalizado")
    void atraso() {
        Chamado chamado = Fixtures.chamadoDeManutencao();
        LocalDateTime depoisDoPrazo = chamado.getPrazoAtendimento().plusMinutes(1);

        assertTrue(chamado.atrasado(depoisDoPrazo));
        assertFalse(chamado.atrasado(Fixtures.QUARTA.plusHours(2)));

        chamado.alterarStatus(StatusChamado.CANCELADO, depois);
        assertFalse(chamado.atrasado(depoisDoPrazo));
    }

    @Test
    @DisplayName("chamado resolvido não conta como atrasado")
    void resolvidoNaoAtrasa() {
        Chamado chamado = Fixtures.chamadoDeManutencao();
        chamado.atribuirA(Fixtures.tecnico(), depois);
        chamado.alterarStatus(StatusChamado.RESOLVIDO, depois);

        assertFalse(chamado.atrasado(chamado.getPrazoAtendimento().plusDays(1)));
    }

    @Test
    @DisplayName("interações formam o histórico (1:n)")
    void historico() {
        Chamado chamado = Fixtures.chamadoDeManutencao();

        chamado.registrarInteracao(new Interacao("maria", TipoAutor.CLIENTE, "Pode vir à tarde?", depois));

        assertEquals(2, chamado.getInteracoes().quantidade());
        assertEquals("Pode vir à tarde?", chamado.getInteracoes().ultima().orElseThrow().mensagem());
    }
}
