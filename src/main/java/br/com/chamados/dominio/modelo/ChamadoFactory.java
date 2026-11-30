package br.com.chamados.dominio.modelo;

import br.com.chamados.dominio.sla.ContextoSla;
import br.com.chamados.dominio.sla.PrazoSla;
import br.com.chamados.dominio.valor.Protocolo;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

import static br.com.chamados.dominio.excecao.RegraNegocioException.exigir;

/**
 * Padrão Factory: concentra as regras de criação de um chamado
 * (cliente ativo, categoria compatível com o tipo, protocolo e prazo de SLA).
 */
public class ChamadoFactory {

    private final PrazoSla prazoSla;
    private final Clock relogio;

    public ChamadoFactory(PrazoSla prazoSla, Clock relogio) {
        this.prazoSla = Objects.requireNonNull(prazoSla, "prazoSla");
        this.relogio = Objects.requireNonNull(relogio, "relogio");
    }

    public Chamado abrir(DadosAbertura dados, Cliente cliente) {
        cliente.exigirAtivo();
        exigir(dados.categoria() != null && dados.categoria().pertenceA(dados.tipo()),
                "A categoria " + dados.categoria() + " não pertence a chamados de " + dados.tipo() + ".");
        LocalDateTime agora = LocalDateTime.now(relogio);
        Duration prazo = prazoSla.calcular(new ContextoSla(dados.prioridade(), dados.tipo(), agora, cliente.isVip()));
        return new Chamado(Protocolo.gerar(agora), dados, cliente.getId(), agora, agora.plus(prazo));
    }
}
