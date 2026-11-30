package umc.devapp.gerenciadorChamados.notificacao;

import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;
import umc.devapp.gerenciadorChamados.entity.Cliente;

/**
 * Abstração do <b>DIP</b> (Aula14): o módulo de alto nível ({@code NotificadorDeChamado}) depende desta interface,
 * e não de WhatsApp, e-mail ou SMS. Trocar ou incluir um canal não altera a regra de negócio.
 */
public interface ServicoNotificacao {

    CanalNotificacao canal();

    void enviar(Cliente destinatario, String mensagem);
}
