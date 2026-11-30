package umc.devapp.gerenciadorChamados.decorator;

import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.entity.Prioridade;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Decorator de SLA (prazo de atendimento)")
class PrazoSlaDecoratorTest {

    private final PrazoSla base = contexto -> Duration.ofHours(10);
    private final PrazoSla slaPadrao = PrazoSlaFactory.padrao();

    private static ContextoSla contexto(Prioridade prioridade, TipoChamado tipo, boolean vip) {
        return new ContextoSla(prioridade, tipo, Fixtures.QUARTA, vip);
    }

    @Test
    @DisplayName("componente base usa o prazo da prioridade")
    void prazoPorPrioridade() {
        PrazoSla prazo = new PrazoPorPrioridade();

        assertEquals(Duration.ofHours(72), prazo.calcular(contexto(Prioridade.BAIXA, TipoChamado.MANUTENCAO, false)));
        assertEquals(Duration.ofHours(4), prazo.calcular(contexto(Prioridade.CRITICA, TipoChamado.MANUTENCAO, false)));
    }

    @Test
    @DisplayName("cliente VIP reduz o prazo pela metade")
    void clienteVip() {
        PrazoSla prazo = new ClienteVipDecorator(base);

        assertEquals(Duration.ofHours(5), prazo.calcular(contexto(Prioridade.MEDIA, TipoChamado.MANUTENCAO, true)));
        assertEquals(Duration.ofHours(10), prazo.calcular(contexto(Prioridade.MEDIA, TipoChamado.MANUTENCAO, false)));
    }

    @Test
    @DisplayName("chamado de vendas reduz o prazo em 25%")
    void vendasPrioritarias() {
        PrazoSla prazo = new VendasPrioritariasDecorator(base);

        assertEquals(Duration.ofMinutes(450), prazo.calcular(contexto(Prioridade.MEDIA, TipoChamado.VENDAS, false)));
        assertEquals(Duration.ofHours(10), prazo.calcular(contexto(Prioridade.MEDIA, TipoChamado.MANUTENCAO, false)));
    }

    @Test
    @DisplayName("aberto no sábado soma 2 dias e no domingo soma 1 dia")
    void fimDeSemana() {
        PrazoSla prazo = new FimDeSemanaDecorator(base);

        ContextoSla sabado = new ContextoSla(Prioridade.MEDIA, TipoChamado.MANUTENCAO, Fixtures.SABADO, false);
        ContextoSla domingo = new ContextoSla(Prioridade.MEDIA, TipoChamado.MANUTENCAO, Fixtures.DOMINGO, false);

        assertEquals(Duration.ofHours(58), prazo.calcular(sabado));
        assertEquals(Duration.ofHours(34), prazo.calcular(domingo));
        assertEquals(Duration.ofHours(10), prazo.calcular(contexto(Prioridade.MEDIA, TipoChamado.MANUTENCAO, false)));
    }

    @Test
    @DisplayName("prazo mínimo funciona como piso")
    void prazoMinimo() {
        PrazoSla prazo = new PrazoMinimoDecorator(contexto -> Duration.ofMinutes(30), Duration.ofHours(2));

        assertEquals(Duration.ofHours(2), prazo.calcular(contexto(Prioridade.CRITICA, TipoChamado.VENDAS, true)));
    }

    @Test
    @DisplayName("pilha padrão: manutenção MEDIA em dia útil = 48h")
    void pilhaPadraoSemAjustes() {
        assertEquals(Duration.ofHours(48), slaPadrao.calcular(contexto(Prioridade.MEDIA, TipoChamado.MANUTENCAO, false)));
    }

    @Test
    @DisplayName("pilha padrão: vendas ALTA para VIP = 24h x 0,75 / 2 = 9h")
    void pilhaPadraoVendasVip() {
        assertEquals(Duration.ofHours(9), slaPadrao.calcular(contexto(Prioridade.ALTA, TipoChamado.VENDAS, true)));
    }

    @Test
    @DisplayName("pilha padrão: CRITICA de vendas VIP cai para 1h30 e o piso garante 2h")
    void pilhaPadraoRespeitaPiso() {
        assertEquals(PrazoSlaFactory.PRAZO_MINIMO,
                slaPadrao.calcular(contexto(Prioridade.CRITICA, TipoChamado.VENDAS, true)));
    }

    @Test
    @DisplayName("pilha padrão: BAIXA de vendas VIP no domingo = 72h x 0,75 / 2 + 24h = 51h")
    void pilhaPadraoCompleta() {
        ContextoSla domingo = new ContextoSla(Prioridade.BAIXA, TipoChamado.VENDAS, Fixtures.DOMINGO, true);

        assertEquals(Duration.ofHours(51), slaPadrao.calcular(domingo));
    }

    @Test
    @DisplayName("decorator não aceita componente nulo")
    void decoratorExigeComponente() {
        assertThrows(NullPointerException.class, () -> new ClienteVipDecorator(null));
    }
}
