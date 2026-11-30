package umc.devapp.gerenciadorChamados.notificacao;

import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.Cliente;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Módulo de alto nível do DIP (equivalente ao ProcessadorDePedido da Aula14):
 * recebe a fábrica de serviços pelo <b>construtor</b> (injeção de dependência) e nunca cria
 * {@code new WhatsAppService()} ou similares.
 */
public class NotificadorDeChamado {

    private final ServicoNotificacaoFactory fabrica;
    private final Clock relogio;

    public NotificadorDeChamado(ServicoNotificacaoFactory fabrica, Clock relogio) {
        this.fabrica = Objects.requireNonNull(fabrica, "fabrica");
        this.relogio = Objects.requireNonNull(relogio, "relogio");
    }

    public void notificar(Chamado chamado, String mensagem) {
        Cliente cliente = chamado.getCliente();
        ServicoNotificacao servico = fabrica.criar(cliente.getCanalPreferido());
        String texto = "Chamado " + chamado.getProtocolo() + ": " + mensagem;
        servico.enviar(cliente, texto);
        chamado.registrarNotificacao("Cliente avisado por " + servico.canal() + ": " + mensagem, LocalDateTime.now(relogio));
    }
}
