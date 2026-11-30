package umc.devapp.gerenciadorChamados.notificacao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;
import umc.devapp.gerenciadorChamados.entity.Cliente;

/**
 * Implementação concreta (DIP): envia e-mail (ex.: SendGrid).
 * No trabalho o envio é simulado no log; em produção aqui entraria a chamada à API do provedor.
 */
public class EmailService implements ServicoNotificacao {

    private static final Logger LOG = LoggerFactory.getLogger(EmailService.class);

    @Override
    public CanalNotificacao canal() {
        return CanalNotificacao.EMAIL;
    }

    @Override
    public void enviar(Cliente destinatario, String mensagem) {
        LOG.info("[E-MAIL] para {}: {}", destinatario.getEmail(), mensagem);
    }
}
