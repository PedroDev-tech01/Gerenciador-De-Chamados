package umc.devapp.gerenciadorChamados.notificacao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;
import umc.devapp.gerenciadorChamados.entity.Cliente;

/**
 * Implementação concreta (DIP): envia SMS.
 * No trabalho o envio é simulado no log; em produção aqui entraria a chamada à API do provedor.
 */
public class SmsService implements ServicoNotificacao {

    private static final Logger LOG = LoggerFactory.getLogger(SmsService.class);

    @Override
    public CanalNotificacao canal() {
        return CanalNotificacao.SMS;
    }

    @Override
    public void enviar(Cliente destinatario, String mensagem) {
        LOG.info("[SMS] para {}: {}", destinatario.getTelefone(), mensagem);
    }
}
