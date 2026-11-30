package br.com.chamados.dominio.modelo;

import br.com.chamados.Fixtures;
import br.com.chamados.dominio.excecao.RegraNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Factory de chamados")
class ChamadoFactoryTest {

    private final ChamadoFactory fabrica = Fixtures.fabricaEm(Fixtures.QUARTA);

    @Test
    @DisplayName("calcula o prazo usando a pilha de decorators de SLA")
    void calculaPrazo() {
        Chamado chamado = fabrica.abrir(Fixtures.vendas(Prioridade.ALTA), Fixtures.cliente(true));

        assertEquals(Fixtures.QUARTA.plusHours(9), chamado.getPrazoAtendimento());
    }

    @Test
    @DisplayName("gera protocolo com a data de abertura")
    void protocolo() {
        Chamado chamado = fabrica.abrir(Fixtures.manutencao(Prioridade.BAIXA), Fixtures.cliente(false));

        assertTrue(chamado.getProtocolo().valor().startsWith("CH20261125-"));
    }

    @Test
    @DisplayName("liga o chamado ao cliente (1:n)")
    void ligaAoCliente() {
        Cliente cliente = Fixtures.cliente(false);

        Chamado chamado = fabrica.abrir(Fixtures.manutencao(Prioridade.BAIXA), cliente);

        assertEquals(cliente.getId(), chamado.getClienteId());
    }

    @Test
    @DisplayName("recusa categoria que não pertence ao tipo")
    void categoriaIncompativel() {
        DadosAbertura dados = new DadosAbertura("Troca de produto", "Produto veio com defeito",
                TipoChamado.MANUTENCAO, Categoria.TROCA_DEVOLUCAO, Prioridade.MEDIA, null, null);

        assertThrows(RegraNegocioException.class, () -> fabrica.abrir(dados, Fixtures.cliente(false)));
    }

    @Test
    @DisplayName("recusa cliente inativo")
    void clienteInativo() {
        Cliente cliente = Fixtures.cliente(false);
        cliente.desativar();

        assertThrows(RegraNegocioException.class,
                () -> fabrica.abrir(Fixtures.manutencao(Prioridade.MEDIA), cliente));
    }

    @Test
    @DisplayName("recusa valor estimado negativo")
    void valorNegativo() {
        DadosAbertura dados = new DadosAbertura("Orçamento", "Orçamento de cadeiras", TipoChamado.VENDAS,
                Categoria.ORCAMENTO, Prioridade.MEDIA, null, new BigDecimal("-1"));

        assertThrows(RegraNegocioException.class, () -> fabrica.abrir(dados, Fixtures.cliente(false)));
    }

    @Test
    @DisplayName("recusa título em branco")
    void tituloObrigatorio() {
        DadosAbertura dados = new DadosAbertura(" ", "Descrição", TipoChamado.MANUTENCAO, Categoria.REDE,
                Prioridade.MEDIA, null, null);

        assertThrows(RegraNegocioException.class, () -> fabrica.abrir(dados, Fixtures.cliente(false)));
    }
}
