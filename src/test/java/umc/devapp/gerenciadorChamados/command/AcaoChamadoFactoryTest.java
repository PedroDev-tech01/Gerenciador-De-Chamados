package umc.devapp.gerenciadorChamados.command;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.exception.TransicaoStatusInvalidaException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Command + Factory Method: ações do chamado")
class AcaoChamadoFactoryTest {

    private final AcaoChamadoFactory fabrica = new AcaoChamadoFactory();
    private final LocalDateTime agora = Fixtures.QUARTA.plusHours(3);

    @Test
    @DisplayName("positivo: a fábrica cria o comando pelo nome da ação")
    void criaComandoPeloNome() {
        // Arrange + Act
        ICommand comando = fabrica.criar("resolver");

        // Assert
        assertTrue(comando instanceof ResolverChamadoAction);
    }

    @Test
    @DisplayName("negativo: ação inexistente gera 404")
    void acaoInexistente() {
        // Act + Assert
        assertThrows(RecursoNaoEncontradoException.class, () -> fabrica.criar("explodir"));
    }

    @Test
    @DisplayName("positivo: resolver registra a observação e muda o status")
    void resolverChamado() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();
        chamado.atribuirA(Fixtures.tecnico(), agora);
        int interacoesAntes = chamado.listarInteracoes().size();

        // Act
        fabrica.criar("resolver").executar(chamado, new DadosAcao("ana", "Fonte trocada", agora));

        // Assert
        assertEquals(StatusChamado.RESOLVIDO, chamado.getStatus());
        assertEquals(interacoesAntes + 2, chamado.listarInteracoes().size());
    }

    @Test
    @DisplayName("negativo: comando fora do fluxo é recusado (ABERTO → RESOLVIDO)")
    void comandoForaDoFluxo() {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();
        ICommand resolver = fabrica.criar("resolver");

        // Act + Assert
        assertThrows(TransicaoStatusInvalidaException.class,
                () -> resolver.executar(chamado, new DadosAcao("ana", null, agora)));
    }

    @Test
    @DisplayName("ações permitidas dependem do status (sem atendente só cancela; reabrir só para RESOLVIDO)")
    void acoesPermitidas() {
        // Arrange
        Chamado aberto = Fixtures.chamadoDeManutencao();
        Chamado resolvido = Fixtures.chamadoResolvido();

        // Act
        List<String> doAberto = fabrica.acoesPermitidas(aberto);
        List<String> doResolvido = fabrica.acoesPermitidas(resolvido);

        // Assert
        assertEquals(List.of("cancelar"), doAberto);
        assertEquals(List.of("reabrir", "fechar"), doResolvido);
    }
}
