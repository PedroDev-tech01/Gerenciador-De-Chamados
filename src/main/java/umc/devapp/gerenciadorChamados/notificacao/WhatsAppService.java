package umc.devapp.gerenciadorChamados.notificacao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;
import umc.devapp.gerenciadorChamados.entity.Cliente;

/**
 * Implementação concreta (DIP): envia mensagem pelo WhatsApp (ex.: API da Meta).
 * No trabalho o envio é simulado no log; em produção aqui entraria a chamada à API do provedor.
 */
public class WhatsAppService implements ServicoNotificacao {

    private static final Logger LOG = LoggerFactory.getLogger(WhatsAppService.class);

    @Override
    public CanalNotificacao canal() {
        return CanalNotificacao.WHATSAPP;
    }

    @Override
    public void enviar(Cliente destinatario, String mensagem) {
        LOG.info("[WHATSAPP] para {}: {}", destinatario.getTelefone(), mensagem);
    }
}
