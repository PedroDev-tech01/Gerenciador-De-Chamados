package br.com.chamados;

import br.com.chamados.dominio.modelo.Atendente;
import br.com.chamados.dominio.modelo.Categoria;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.ChamadoFactory;
import br.com.chamados.dominio.modelo.Cliente;
import br.com.chamados.dominio.modelo.DadosAbertura;
import br.com.chamados.dominio.modelo.DadosCliente;
import br.com.chamados.dominio.modelo.Prioridade;
import br.com.chamados.dominio.modelo.TipoChamado;
import br.com.chamados.dominio.sla.PrazoSlaFactory;
import br.com.chamados.dominio.valor.Documento;
import br.com.chamados.dominio.valor.Email;
import br.com.chamados.dominio.valor.Telefone;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Objetos prontos para os testes.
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

    public static Cliente cliente(boolean vip) {
        DadosCliente dados = new DadosCliente("Maria Souza", new Email("maria@empresa.com"),
                new Telefone("(11) 98765-4321"), new Documento("529.982.247-25"), "Empresa X", vip);
        return new Cliente(dados, QUARTA);
    }

    public static Atendente tecnico() {
        return new Atendente("João Técnico", new Email("joao@suporte.com"), "T001", TipoChamado.MANUTENCAO, QUARTA);
    }

    public static Atendente vendedor() {
        return new Atendente("Ana Vendas", new Email("ana@vendas.com"), "V001", TipoChamado.VENDAS, QUARTA);
    }

    public static DadosAbertura manutencao(Prioridade prioridade) {
        return new DadosAbertura("Impressora não liga", "A impressora do financeiro não liga desde ontem.",
                TipoChamado.MANUTENCAO, Categoria.HARDWARE, prioridade, "Financeiro - 2º andar", null);
    }

    public static DadosAbertura vendas(Prioridade prioridade) {
        return new DadosAbertura("Orçamento de 20 notebooks", "Cliente quer orçamento para renovar o parque.",
                TipoChamado.VENDAS, Categoria.ORCAMENTO, prioridade, null, new BigDecimal("85000.00"));
    }

    public static ChamadoFactory fabricaEm(LocalDateTime momento) {
        return new ChamadoFactory(PrazoSlaFactory.padrao(), relogioEm(momento));
    }

    public static Chamado chamadoDeManutencao() {
        return fabricaEm(QUARTA).abrir(manutencao(Prioridade.MEDIA), cliente(false));
    }
}
