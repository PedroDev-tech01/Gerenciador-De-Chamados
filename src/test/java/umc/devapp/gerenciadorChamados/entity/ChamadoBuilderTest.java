package umc.devapp.gerenciadorChamados.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.exception.RegraNegocioException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Builder do Chamado (interface fluente)")
class ChamadoBuilderTest {

    @Test
    @DisplayName("positivo: constrói o chamado ABERTO com todos os atributos e o cliente (1:N)")
    void constroiChamado() {
        // Arrange
        Cliente cliente = Fixtures.cliente(false);

        // Act
        Chamado chamado = Fixtures.vendas(cliente).constroi();

        // Assert
        assertEquals(StatusChamado.ABERTO, chamado.getStatus());
        assertSame(cliente, chamado.getCliente());
        assertEquals(new BigDecimal("85000.00"), chamado.getValorEstimado());
        assertTrue(chamado.getProtocolo().valor().startsWith("CH20261125-"));
        assertEquals(1, chamado.getInteracoes().quantidade());
    }

    @Test
    @DisplayName("negativo: recusa categoria que não pertence ao tipo")
    void categoriaIncompativel() {
        // Arrange
        ChamadoBuilder builder = Fixtures.manutencao(Fixtures.cliente(false)).comCategoria(Categoria.ORCAMENTO);

        // Act + Assert
        assertThrows(RegraNegocioException.class, builder::constroi);
    }

    @Test
    @DisplayName("negativo: recusa cliente inativo")
    void clienteInativo() {
        // Arrange
        Cliente cliente = Fixtures.cliente(false);
        cliente.desativar();

        // Act + Assert
        assertThrows(RegraNegocioException.class, () -> Fixtures.manutencao(cliente).constroi());
    }

    @Test
    @DisplayName("negativo: recusa valor estimado negativo")
    void valorNegativo() {
        // Arrange
        ChamadoBuilder builder = Fixtures.vendas(Fixtures.cliente(false)).comValorEstimado(new BigDecimal("-1"));

        // Act + Assert
        assertThrows(RegraNegocioException.class, builder::constroi);
    }

    @Test
    @DisplayName("negativo: recusa título em branco")
    void tituloObrigatorio() {
        // Arrange
        ChamadoBuilder builder = Fixtures.manutencao(Fixtures.cliente(false)).comTitulo("  ");

        // Act + Assert
        assertThrows(RegraNegocioException.class, builder::constroi);
    }

    @Test
    @DisplayName("negativo: recusa chamado sem cliente")
    void semCliente() {
        // Arrange
        ChamadoBuilder builder = Fixtures.manutencao(null);

        // Act + Assert
        assertThrows(NullPointerException.class, builder::constroi);
    }
}
