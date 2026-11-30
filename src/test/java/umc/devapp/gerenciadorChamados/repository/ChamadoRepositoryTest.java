package umc.devapp.gerenciadorChamados.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.dto.FiltroChamado;
import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.Cliente;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do repository com MongoDB embutido (faz o papel do H2, que não funciona com MongoDB).
 * Confirmam também que os relacionamentos por referência são gravados e lidos corretamente.
 */
@DataMongoTest
@ActiveProfiles("test")
@DisplayName("ChamadoRepository (banco embutido)")
class ChamadoRepositoryTest {

    @Autowired
    private ChamadoRepository chamados;
    @Autowired
    private ClienteRepository clientes;
    @Autowired
    private AtendenteRepository atendentes;

    private Cliente cliente;
    private Atendente tecnico;

    @BeforeEach
    void preparar() {
        chamados.deleteAll();
        clientes.deleteAll();
        atendentes.deleteAll();
        cliente = clientes.save(Fixtures.cliente(false));
        tecnico = atendentes.save(Fixtures.tecnico());
    }

    private Chamado salvarChamadoEmAtendimento() {
        Chamado chamado = Fixtures.manutencao(cliente).constroi();
        chamado.atribuirA(tecnico, Fixtures.QUARTA.plusHours(1));
        return chamados.save(chamado);
    }

    @Test
    @DisplayName("positivo: grava e lê o chamado com cliente e atendente (referências)")
    void gravaReferencias() {
        // Arrange
        Chamado salvo = salvarChamadoEmAtendimento();

        // Act
        Chamado lido = chamados.findById(salvo.getId()).orElseThrow();

        // Assert
        assertThat(lido.getCliente().getNome()).isEqualTo("Maria Souza");
        assertThat(lido.getAtendente()).map(Atendente::getNome).contains("João Técnico");
        assertThat(lido.listarInteracoes()).hasSize(3);
    }

    @Test
    @DisplayName("positivo: buscarPorCliente traz os chamados do cliente (1:N)")
    void buscarPorCliente() {
        // Arrange
        salvarChamadoEmAtendimento();

        // Act
        Page<Chamado> pagina = chamados.buscarPorCliente(cliente.getId(), PageRequest.of(0, 10));

        // Assert
        assertThat(pagina.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("negativo: buscarPorCliente de outro cliente não traz nada")
    void buscarPorOutroCliente() {
        // Arrange
        salvarChamadoEmAtendimento();

        // Act
        Page<Chamado> pagina = chamados.buscarPorCliente("cliente-inexistente", PageRequest.of(0, 10));

        // Assert
        assertThat(pagina.getContent()).isEmpty();
    }

    @Test
    @DisplayName("positivo: o cliente lista os próprios chamados (lado 1 do 1:N)")
    void clienteListaChamados() {
        // Arrange
        salvarChamadoEmAtendimento();

        // Act
        Cliente lido = clientes.findById(cliente.getId()).orElseThrow();

        // Assert
        assertThat(lido.listarChamados()).hasSize(1);
    }

    @Test
    @DisplayName("positivo e negativo: conta chamados ativos do atendente")
    void contarAtivosDoAtendente() {
        // Arrange
        salvarChamadoEmAtendimento();
        List<String> ativos = StatusChamado.ativos().stream().map(Enum::name).toList();

        // Act
        long doTecnico = chamados.contarPorAtendenteEStatus(tecnico.getId(), ativos);
        long deOutro = chamados.contarPorAtendenteEStatus("outro", ativos);

        // Assert
        assertThat(doTecnico).isEqualTo(1);
        assertThat(deOutro).isZero();
    }

    @Test
    @DisplayName("positivo e negativo: consulta com filtros")
    void buscarComFiltro() {
        // Arrange
        salvarChamadoEmAtendimento();

        // Act
        long emAtendimento = chamados.buscar(new FiltroChamado(StatusChamado.EM_ATENDIMENTO, TipoChamado.MANUTENCAO, null),
                PageRequest.of(0, 10)).getTotalElements();
        long deVendas = chamados.buscar(new FiltroChamado(null, TipoChamado.VENDAS, null),
                PageRequest.of(0, 10)).getTotalElements();

        // Assert
        assertThat(emAtendimento).isEqualTo(1);
        assertThat(deVendas).isZero();
    }
}
