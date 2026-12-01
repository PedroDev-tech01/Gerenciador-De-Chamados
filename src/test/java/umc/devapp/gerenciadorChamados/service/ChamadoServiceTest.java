package umc.devapp.gerenciadorChamados.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.command.AcaoChamadoFactory;
import umc.devapp.gerenciadorChamados.decorator.PrazoSlaFactory;
import umc.devapp.gerenciadorChamados.dto.AbrirChamadoRequest;
import umc.devapp.gerenciadorChamados.dto.AvaliacaoRequest;
import umc.devapp.gerenciadorChamados.dto.FiltroChamado;
import umc.devapp.gerenciadorChamados.dto.IndicadoresChamados;
import umc.devapp.gerenciadorChamados.entity.Avaliacao;
import umc.devapp.gerenciadorChamados.entity.Categoria;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.Cliente;
import umc.devapp.gerenciadorChamados.entity.Prioridade;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoAutor;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import umc.devapp.gerenciadorChamados.exception.ConflitoException;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.exception.RegraNegocioException;
import umc.devapp.gerenciadorChamados.exception.TransicaoStatusInvalidaException;
import umc.devapp.gerenciadorChamados.notificacao.EmailService;
import umc.devapp.gerenciadorChamados.notificacao.NotificadorDeChamado;
import umc.devapp.gerenciadorChamados.notificacao.ServicoNotificacaoFactory;
import umc.devapp.gerenciadorChamados.notificacao.SmsService;
import umc.devapp.gerenciadorChamados.notificacao.WhatsAppService;
import umc.devapp.gerenciadorChamados.repository.ChamadoRepository;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Padrão AAA e, para cada método do Service, um cenário positivo e um negativo.
 * Os padrões de projeto (Decorator, Builder, Command/Factory, DIP) entram com as classes reais.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ChamadoService")
class ChamadoServiceTest {

    @Mock
    private ChamadoRepository chamados;
    @Mock
    private ClienteService clientes;

    private ChamadoService servico;
    private final Pageable pagina = PageRequest.of(0, 20);

    @BeforeEach
    void preparar() {
        Clock relogio = Fixtures.relogioEm(Fixtures.QUARTA.plusHours(1));
        NotificadorDeChamado notificador = new NotificadorDeChamado(
                new ServicoNotificacaoFactory(List.of(new EmailService(), new WhatsAppService(), new SmsService())),
                relogio);
        servico = new ChamadoService(chamados, clientes, PrazoSlaFactory.padrao(), new AcaoChamadoFactory(),
                notificador, relogio);
    }

    private static AbrirChamadoRequest requisicao(String clienteId) {
        return new AbrirChamadoRequest(clienteId, "Impressora não liga", "Não liga desde ontem",
                TipoChamado.MANUTENCAO, Categoria.HARDWARE, Prioridade.ALTA, "Financeiro", null);
    }

    private Chamado chamadoSalvo(Chamado chamado) {
        when(chamados.findById(chamado.getId())).thenReturn(Optional.of(chamado));
        return chamado;
    }

    @Nested
    @DisplayName("abrir")
    class Abrir {

        @Test
        @DisplayName("positivo: monta com Builder, calcula o SLA (Decorator) e avisa o cliente (DIP)")
        void positivo() {
            // Arrange
            Cliente cliente = Fixtures.cliente(true);
            when(clientes.buscar(cliente.getId())).thenReturn(cliente);
            when(chamados.save(any(Chamado.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

            // Act
            Chamado chamado = servico.abrir(requisicao(cliente.getId()));

            // Assert
            assertThat(chamado.getCliente()).isSameAs(cliente);
            assertThat(chamado.getPrazoAtendimento()).isEqualTo(Fixtures.QUARTA.plusHours(1).plusHours(12));
            assertThat(chamado.listarInteracoes()).anyMatch(i -> i.mensagem().contains("WHATSAPP"));
        }

        @Test
        @DisplayName("negativo: cliente inexistente gera 404 e nada é salvo")
        void negativo() {
            // Arrange
            when(clientes.buscar("x")).thenThrow(new RecursoNaoEncontradoException("Cliente", "x"));

            // Act + Assert
            assertThatThrownBy(() -> servico.abrir(requisicao("x"))).isInstanceOf(RecursoNaoEncontradoException.class);
            verifyNoInteractions(chamados);
        }
    }

    @Nested
    @DisplayName("buscar")
    class Buscar {

        @Test
        @DisplayName("positivo: encontra pelo id")
        void positivo() {
            // Arrange
            Chamado chamado = chamadoSalvo(Fixtures.chamadoDeManutencao());

            // Act + Assert
            assertThat(servico.buscar(chamado.getId())).isSameAs(chamado);
        }

        @Test
        @DisplayName("negativo: id inexistente gera 404")
        void negativo() {
            // Arrange
            when(chamados.findById("x")).thenReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> servico.buscar("x")).isInstanceOf(RecursoNaoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("listar")
    class Listar {

        @Test
        @DisplayName("positivo: aplica o filtro")
        void positivo() {
            // Arrange
            FiltroChamado filtro = new FiltroChamado(StatusChamado.ABERTO, null, null);
            when(chamados.buscar(filtro, pagina)).thenReturn(new PageImpl<>(List.of(Fixtures.chamadoDeManutencao())));

            // Act
            Page<Chamado> resultado = servico.listar(filtro, pagina);

            // Assert
            assertThat(resultado.getContent()).hasSize(1);
        }

        @Test
        @DisplayName("negativo: nenhum chamado com o filtro devolve página vazia")
        void negativo() {
            // Arrange
            FiltroChamado filtro = new FiltroChamado(StatusChamado.CANCELADO, null, null);
            when(chamados.buscar(filtro, pagina)).thenReturn(Page.empty());

            // Act + Assert
            assertThat(servico.listar(filtro, pagina).getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("listarDoCliente")
    class ListarDoCliente {

        @Test
        @DisplayName("positivo: chamados do cliente (1:N)")
        void positivo() {
            // Arrange
            Cliente cliente = Fixtures.cliente(false);
            when(clientes.buscar(cliente.getId())).thenReturn(cliente);
            when(chamados.buscarPorCliente(cliente.getId(), pagina))
                    .thenReturn(new PageImpl<>(List.of(Fixtures.manutencao(cliente).constroi())));

            // Act
            Page<Chamado> resultado = servico.listarDoCliente(cliente.getId(), pagina);

            // Assert
            assertThat(resultado.getContent()).allMatch(c -> c.getCliente() == cliente);
        }

        @Test
        @DisplayName("negativo: cliente inexistente gera 404 sem consultar chamados")
        void negativo() {
            // Arrange
            when(clientes.buscar("x")).thenThrow(new RecursoNaoEncontradoException("Cliente", "x"));

            // Act + Assert
            assertThatThrownBy(() -> servico.listarDoCliente("x", pagina)).isInstanceOf(RecursoNaoEncontradoException.class);
            verifyNoInteractions(chamados);
        }
    }

    @Nested
    @DisplayName("listarDoAtendente")
    class ListarDoAtendente {

        @Test
        @DisplayName("positivo: chamados do atendente (1:N)")
        void positivo() {
            // Arrange
            when(chamados.buscarPorAtendente("t1", pagina)).thenReturn(new PageImpl<>(List.of(Fixtures.chamadoResolvido())));

            // Act + Assert
            assertThat(servico.listarDoAtendente("t1", pagina).getContent()).hasSize(1);
        }

        @Test
        @DisplayName("negativo: atendente sem chamados devolve página vazia")
        void negativo() {
            // Arrange
            when(chamados.buscarPorAtendente("t2", pagina)).thenReturn(Page.empty());

            // Act + Assert
            assertThat(servico.listarDoAtendente("t2", pagina).getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("executarAcao (Command)")
    class ExecutarAcao {

        @Test
        @DisplayName("positivo: resolve o chamado, registra a observação e avisa o cliente")
        void positivo() {
            // Arrange
            Chamado chamado = Fixtures.chamadoDeManutencao();
            chamado.atribuirA(Fixtures.tecnico(), Fixtures.QUARTA);
            chamadoSalvo(chamado);
            when(chamados.save(chamado)).thenReturn(chamado);

            // Act
            servico.executarAcao(chamado.getId(), "resolver", "Fonte trocada", "ana");

            // Assert
            assertThat(chamado.getStatus()).isEqualTo(StatusChamado.RESOLVIDO);
            assertThat(chamado.listarInteracoes()).anyMatch(i -> i.autor().equals("ana") && i.mensagem().equals("Fonte trocada"));
        }

        @Test
        @DisplayName("negativo: ação fora do fluxo é recusada (422) e nada é salvo")
        void negativo() {
            // Arrange
            Chamado chamado = chamadoSalvo(Fixtures.chamadoDeManutencao());

            // Act + Assert
            assertThatThrownBy(() -> servico.executarAcao(chamado.getId(), "resolver", null, "ana"))
                    .isInstanceOf(TransicaoStatusInvalidaException.class);
            verify(chamados, never()).save(any());
        }

        @Test
        @DisplayName("negativo: ação inexistente gera 404")
        void acaoInexistente() {
            // Arrange
            Chamado chamado = chamadoSalvo(Fixtures.chamadoDeManutencao());

            // Act + Assert
            assertThatThrownBy(() -> servico.executarAcao(chamado.getId(), "explodir", null, "ana"))
                    .isInstanceOf(RecursoNaoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("acoesPermitidas")
    class AcoesPermitidas {

        @Test
        @DisplayName("positivo: chamado em atendimento pode aguardar, resolver ou cancelar")
        void positivo() {
            // Arrange
            Chamado chamado = Fixtures.chamadoDeManutencao();
            chamado.atribuirA(Fixtures.tecnico(), Fixtures.QUARTA);

            // Act + Assert
            assertThat(servico.acoesPermitidas(chamado)).containsExactly("aguardar-cliente", "resolver", "cancelar");
        }

        @Test
        @DisplayName("negativo: chamado cancelado não tem ações")
        void negativo() {
            // Arrange
            Chamado chamado = Fixtures.chamadoDeManutencao();
            chamado.alterarStatus(StatusChamado.CANCELADO, Fixtures.QUARTA);

            // Act + Assert
            assertThat(servico.acoesPermitidas(chamado)).isEmpty();
        }
    }

    @Nested
    @DisplayName("registrarInteracao")
    class RegistrarInteracao {

        @Test
        @DisplayName("positivo: adiciona a mensagem ao histórico")
        void positivo() {
            // Arrange
            Chamado chamado = chamadoSalvo(Fixtures.chamadoDeManutencao());
            when(chamados.save(chamado)).thenReturn(chamado);

            // Act
            servico.registrarInteracao(chamado.getId(), "maria", TipoAutor.CLIENTE, "Pode vir à tarde?");

            // Assert
            assertThat(chamado.getInteracoes().ultima().orElseThrow().mensagem()).isEqualTo("Pode vir à tarde?");
        }

        @Test
        @DisplayName("negativo: chamado cancelado não recebe mensagens (422)")
        void negativo() {
            // Arrange
            Chamado chamado = Fixtures.chamadoDeManutencao();
            chamado.alterarStatus(StatusChamado.CANCELADO, Fixtures.QUARTA);
            chamadoSalvo(chamado);

            // Act + Assert
            assertThatThrownBy(() -> servico.registrarInteracao(chamado.getId(), "maria", TipoAutor.CLIENTE, "Oi"))
                    .isInstanceOf(RegraNegocioException.class);
        }

        @Test
        @DisplayName("negativo: ninguém escreve como SISTEMA pela API (422)")
        void negativoSistema() {
            // Arrange
            Chamado chamado = Fixtures.chamadoDeManutencao();

            // Act + Assert
            assertThatThrownBy(() -> servico.registrarInteracao(chamado.getId(), "maria", TipoAutor.SISTEMA, "Oi"))
                    .isInstanceOf(RegraNegocioException.class);
            verify(chamados, never()).save(any());
        }
    }

    @Nested
    @DisplayName("avaliar (1:1)")
    class Avaliar {

        @Test
        @DisplayName("positivo: guarda a avaliação e fecha o chamado")
        void positivo() {
            // Arrange
            Chamado chamado = chamadoSalvo(Fixtures.chamadoResolvido());

            // Act
            Avaliacao avaliacao = servico.avaliar(chamado.getId(), new AvaliacaoRequest(5, "Excelente", true));

            // Assert
            assertThat(avaliacao.nota().satisfatoria()).isTrue();
            assertThat(chamado.getStatus()).isEqualTo(StatusChamado.FECHADO);
            verify(chamados).save(chamado);
        }

        @Test
        @DisplayName("negativo: segunda avaliação gera conflito (409)")
        void negativo() {
            // Arrange
            Chamado chamado = chamadoSalvo(Fixtures.chamadoResolvido());
            servico.avaliar(chamado.getId(), new AvaliacaoRequest(5, null, true));

            // Act + Assert
            assertThatThrownBy(() -> servico.avaliar(chamado.getId(), new AvaliacaoRequest(4, null, true)))
                    .isInstanceOf(ConflitoException.class);
        }

        @Test
        @DisplayName("negativo: chamado não resolvido não pode ser avaliado (422)")
        void naoResolvido() {
            // Arrange
            Chamado chamado = chamadoSalvo(Fixtures.chamadoDeManutencao());

            // Act + Assert
            assertThatThrownBy(() -> servico.avaliar(chamado.getId(), new AvaliacaoRequest(3, null, false)))
                    .isInstanceOf(RegraNegocioException.class);
            verify(chamados, never()).save(any());
        }
    }

    @Nested
    @DisplayName("buscarAvaliacao")
    class BuscarAvaliacao {

        @Test
        @DisplayName("positivo: devolve a avaliação do chamado")
        void positivo() {
            // Arrange
            Chamado chamado = chamadoSalvo(Fixtures.chamadoResolvido());
            servico.avaliar(chamado.getId(), new AvaliacaoRequest(4, "Bom", true));

            // Act
            Avaliacao avaliacao = servico.buscarAvaliacao(chamado.getId());

            // Assert
            assertThat(avaliacao.nota().valor()).isEqualTo(4);
        }

        @Test
        @DisplayName("negativo: chamado ainda não avaliado gera 404")
        void negativo() {
            // Arrange
            Chamado chamado = chamadoSalvo(Fixtures.chamadoDeManutencao());

            // Act + Assert
            assertThatThrownBy(() -> servico.buscarAvaliacao(chamado.getId()))
                    .isInstanceOf(RecursoNaoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("indicadores")
    class Indicadores {

        @Test
        @DisplayName("positivo: soma por status e conta atrasados")
        void positivo() {
            // Arrange
            when(chamados.countByStatus(any(StatusChamado.class))).thenReturn(0L);
            when(chamados.countByStatus(StatusChamado.ABERTO)).thenReturn(3L);
            when(chamados.countByStatus(StatusChamado.FECHADO)).thenReturn(2L);
            when(chamados.countByStatusInAndPrazoAtendimentoBefore(any(), any())).thenReturn(1L);

            // Act
            IndicadoresChamados indicadores = servico.indicadores();

            // Assert
            assertThat(indicadores.total()).isEqualTo(5);
            assertThat(indicadores.porStatus()).containsEntry(StatusChamado.ABERTO, 3L);
            assertThat(indicadores.atrasados()).isEqualTo(1);
        }

        @Test
        @DisplayName("negativo: banco vazio devolve tudo zerado")
        void negativo() {
            // Arrange
            when(chamados.countByStatus(any(StatusChamado.class))).thenReturn(0L);
            when(chamados.countByStatusInAndPrazoAtendimentoBefore(any(), any())).thenReturn(0L);

            // Act
            IndicadoresChamados indicadores = servico.indicadores();

            // Assert
            assertThat(indicadores.total()).isZero();
            assertThat(indicadores.atrasados()).isZero();
        }
    }
}
