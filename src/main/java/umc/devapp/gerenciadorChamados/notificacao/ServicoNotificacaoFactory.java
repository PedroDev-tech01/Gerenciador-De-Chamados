package umc.devapp.gerenciadorChamados.notificacao;

import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Padrão <b>Factory</b> (Aula06): concentra a decisão de qual implementação de {@link ServicoNotificacao}
 * usar para o canal preferido do cliente. Quem pede a notificação conhece só a interface.
 */
public class ServicoNotificacaoFactory {

    private final Map<CanalNotificacao, ServicoNotificacao> servicos = new EnumMap<>(CanalNotificacao.class);

    public ServicoNotificacaoFactory(List<ServicoNotificacao> disponiveis) {
        disponiveis.forEach(servico -> servicos.put(servico.canal(), servico));
    }

    public ServicoNotificacao criar(CanalNotificacao canal) {
        return Optional.ofNullable(servicos.get(canal))
                .orElseThrow(() -> new IllegalStateException("Nenhum serviço de notificação para " + canal));
    }
}
