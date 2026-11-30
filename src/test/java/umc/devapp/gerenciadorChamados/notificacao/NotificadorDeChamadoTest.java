package umc.devapp.gerenciadorChamados.notificacao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.Cliente;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("DIP: notificação do cliente")
class NotificadorDeChamadoTest {

    /** Implementação falsa: prova que o Notificador depende só da abstração. */
    private static class ServicoFalso implements ServicoNotificacao {
        private final CanalNotificacao canal;
        private final List<String> enviadas = new ArrayList<>();

        ServicoFalso(CanalNotificacao canal) {
            this.canal = canal;
        }

        @Override
        public CanalNotificacao canal() {
            return canal;
        }

        @Override
        public void enviar(Cliente destinatario, String mensagem) {
            enviadas.add(mensagem);
        }
    }

    @Test
    @DisplayName("positivo: usa o canal preferido do cliente e registra no histórico")
    void notificaPeloCanalPreferido() {
        // Arrange
        ServicoFalso whatsapp = new ServicoFalso(CanalNotificacao.WHATSAPP);
        ServicoFalso email = new ServicoFalso(CanalNotificacao.EMAIL);
        NotificadorDeChamado notificador = new NotificadorDeChamado(
                new ServicoNotificacaoFactory(List.of(whatsapp, email)), Fixtures.relogioEm(Fixtures.QUARTA));
        Chamado chamado = Fixtures.chamadoDeManutencao();

        // Act
        notificador.notificar(chamado, "recebemos o seu chamado.");

        // Assert
        assertEquals(1, whatsapp.enviadas.size());
        assertEquals(0, email.enviadas.size());
        assertTrue(chamado.getInteracoes().ultima().orElseThrow().mensagem().contains("WHATSAPP"));
    }

    @Test
    @DisplayName("negativo: sem serviço para o canal, a fábrica recusa")
    void canalSemServico() {
        // Arrange
        ServicoNotificacaoFactory fabrica = new ServicoNotificacaoFactory(List.of(new ServicoFalso(CanalNotificacao.EMAIL)));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> fabrica.criar(CanalNotificacao.SMS));
    }
}
