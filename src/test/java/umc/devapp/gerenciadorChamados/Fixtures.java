package umc.devapp.gerenciadorChamados;

import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;
import umc.devapp.gerenciadorChamados.entity.Categoria;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.ChamadoBuilder;
import umc.devapp.gerenciadorChamados.entity.Cliente;
import umc.devapp.gerenciadorChamados.entity.DadosCliente;
import umc.devapp.gerenciadorChamados.entity.Prioridade;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import umc.devapp.gerenciadorChamados.entity.valor.Documento;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
import umc.devapp.gerenciadorChamados.entity.valor.Telefone;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Objetos prontos para os testes (parte "Arrange" do padrão AAA).
 */
public final class Fixtures {

    public static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    /** Quarta-feira. */
    public static final LocalDateTime QUARTA = LocalDateTime.of(2026, 11, 25, 10, 0);
    /** Sábado. */
    public static final LocalDateTime SABADO = LocalDateTime.of(2026, 11, 28, 10, 0);
    /** Domingo. */
    public static final LocalDateTime DOMINGO = LocalDateTime.of(2026, 11, 29, 10, 0);

    private Fixtures() {
    }

    public static Clock relogioEm(LocalDateTime momento) {
        return Clock.fixed(momento.atZone(FUSO).toInstant(), FUSO);
    }

    public static DadosCliente dadosCliente(boolean vip) {
        return new DadosCliente("Maria Souza", new Email("maria@empresa.com"), new Telefone("(11) 98765-4321"),
                new Documento("529.982.247-25"), "Empresa X", vip, CanalNotificacao.WHATSAPP);
    }

    public static Cliente cliente(boolean vip) {
        return new Cliente(dadosCliente(vip), QUARTA);
    }

    public static Atendente tecnico() {
        return new Atendente("João Técnico", new Email("joao@suporte.com"), "T001", TipoChamado.MANUTENCAO, QUARTA);
    }

    public static Atendente vendedor() {
        return new Atendente("Ana Vendas", new Email("ana@vendas.com"), "V001", TipoChamado.VENDAS, QUARTA);
    }

    public static ChamadoBuilder manutencao(Cliente cliente) {
        return new ChamadoBuilder()
                .comTitulo("Impressora não liga")
                .comDescricao("A impressora do financeiro não liga desde ontem.")
                .comTipo(TipoChamado.MANUTENCAO)
                .comCategoria(Categoria.HARDWARE)
                .comPrioridade(Prioridade.MEDIA)
                .doCliente(cliente)
                .comLocalAtendimento("Financeiro - 2º andar")
                .abertoEm(QUARTA)
                .comPrazoAtendimento(QUARTA.plusHours(48));
    }

    public static ChamadoBuilder vendas(Cliente cliente) {
        return new ChamadoBuilder()
                .comTitulo("Orçamento de 20 notebooks")
                .comDescricao("Cliente quer orçamento para renovar o parque.")
                .comTipo(TipoChamado.VENDAS)
                .comCategoria(Categoria.ORCAMENTO)
                .comPrioridade(Prioridade.ALTA)
                .doCliente(cliente)
                .comValorEstimado(new BigDecimal("85000.00"))
                .abertoEm(QUARTA)
                .comPrazoAtendimento(QUARTA.plusHours(9));
    }

    public static Chamado chamadoDeManutencao() {
        return manutencao(cliente(false)).constroi();
    }

    public static Chamado chamadoResolvido() {
        Chamado chamado = chamadoDeManutencao();
        chamado.atribuirA(tecnico(), QUARTA.plusHours(1));
        chamado.alterarStatus(StatusChamado.RESOLVIDO, QUARTA.plusHours(2));
        return chamado;
    }
}
