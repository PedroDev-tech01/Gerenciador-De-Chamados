package umc.devapp.gerenciadorChamados.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.entity.valor.Nota;
import umc.devapp.gerenciadorChamados.exception.RegraNegocioException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Chamado")
class ChamadoTest {

    private final LocalDateTime depois = Fixtures.QUARTA.plusHours(1);

    @Test
    @DisplayName("positivo: atribuir a um técnico guarda o atendente (1:N) e inicia o atendimento")
    void atribuicao() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();
        Atendente tecnico = Fixtures.tecnico();

        // Act
        chamado.atribuirA(tecnico, depois);

        // Assert
        assertSame(tecnico, chamado.getAtendente().orElseThrow());
        assertEquals(StatusChamado.EM_ATENDIMENTO, chamado.getStatus());
    }

    @Test
    @DisplayName("negativo: vendedor não pode assumir chamado de manutenção")
    void especialidadeIncompativel() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();

        // Act + Assert
        assertThrows(RegraNegocioException.class, () -> chamado.atribuirA(Fixtures.vendedor(), depois));
    }

    @Test
    @DisplayName("negativo: atendente inativo não pode assumir chamado")
    void atendenteInativo() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();
        Atendente tecnico = Fixtures.tecnico();
        tecnico.desativar();

        // Act
        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> chamado.atribuirA(tecnico, depois));

        // Assert
        assertTrue(erro.getMessage().contains("inativo"));
        assertEquals(StatusChamado.ABERTO, chamado.getStatus());
    }

    @Test
    @DisplayName("negativo: não inicia atendimento sem atendente")
    void atendimentoExigeAtendente() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();

        // Act + Assert
        assertThrows(RegraNegocioException.class, () -> chamado.alterarStatus(StatusChamado.EM_ATENDIMENTO, depois));
    }

    @Test
    @DisplayName("positivo: cancelar registra a data de fechamento")
    void cancelamento() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();

        // Act
        chamado.alterarStatus(StatusChamado.CANCELADO, depois);

        // Assert
        assertEquals(depois, chamado.getDataFechamento());
    }

    @Test
    @DisplayName("positivo: interações formam o histórico (1:N)")
    void historico() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();

        // Act
        chamado.registrarInteracao(new Interacao("maria", TipoAutor.CLIENTE, "Pode vir à tarde?", depois));

        // Assert
        assertEquals(2, chamado.listarInteracoes().size());
    }

    @Test
    @DisplayName("negativo: chamado cancelado não aceita interações, mas aceita registro de notificação")
    void interacaoEmChamadoFinalizado() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();
        chamado.alterarStatus(StatusChamado.CANCELADO, depois);
        Interacao mensagem = new Interacao("maria", TipoAutor.CLIENTE, "Ainda preciso", depois);

        // Act + Assert
        assertThrows(RegraNegocioException.class, () -> chamado.registrarInteracao(mensagem));
        chamado.registrarNotificacao("Cliente avisado", depois);
        assertEquals(3, chamado.listarInteracoes().size());
    }

    @Test
    @DisplayName("positivo: avaliar chamado resolvido guarda a avaliação (1:1) e fecha o chamado")
    void avaliacao() {
        // Arrange
        Chamado chamado = Fixtures.chamadoResolvido();
        Avaliacao avaliacao = new Avaliacao(new Nota(5), "Ótimo", true, depois.plusHours(3));

        // Act
        chamado.avaliar(avaliacao);

        // Assert
        assertTrue(chamado.foiAvaliado());
        assertSame(avaliacao, chamado.getAvaliacao().orElseThrow());
        assertEquals(StatusChamado.FECHADO, chamado.getStatus());
    }

    @Test
    @DisplayName("negativo: não avalia chamado que não está RESOLVIDO nem avalia duas vezes")
    void avaliacaoInvalida() {
        // Arrange
        Chamado aberto = Fixtures.chamadoDeManutencao();
        Chamado resolvido = Fixtures.chamadoResolvido();
        Avaliacao avaliacao = new Avaliacao(new Nota(4), null, true, depois.plusHours(3));
        resolvido.avaliar(avaliacao);

        // Act + Assert
        assertThrows(RegraNegocioException.class, () -> aberto.avaliar(avaliacao));
        assertThrows(RegraNegocioException.class, () -> resolvido.avaliar(avaliacao));
        assertFalse(aberto.foiAvaliado());
    }

    @Test
    @DisplayName("atrasado só enquanto está em andamento")
    void atraso() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();
        LocalDateTime depoisDoPrazo = chamado.getPrazoAtendimento().plusMinutes(1);

        // Act + Assert
        assertTrue(chamado.atrasado(depoisDoPrazo));
        assertFalse(chamado.atrasado(Fixtures.QUARTA.plusHours(2)));
        chamado.alterarStatus(StatusChamado.CANCELADO, depois);
        assertFalse(chamado.atrasado(depoisDoPrazo));
    }

    @Test
    @DisplayName("reabrir um chamado resolvido mantém a data de fechamento vazia")
    void reabertura() {
        // Arrange
        Chamado chamado = Fixtures.chamadoResolvido();

        // Act
        chamado.alterarStatus(StatusChamado.EM_ATENDIMENTO, depois.plusHours(5));

        // Assert
        assertEquals(StatusChamado.EM_ATENDIMENTO, chamado.getStatus());
        assertNull(chamado.getDataFechamento());
    }
}
