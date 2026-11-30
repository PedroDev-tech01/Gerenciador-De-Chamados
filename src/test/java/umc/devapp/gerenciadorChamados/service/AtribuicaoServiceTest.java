package umc.devapp.gerenciadorChamados.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.exception.RegraNegocioException;
import umc.devapp.gerenciadorChamados.notificacao.EmailService;
import umc.devapp.gerenciadorChamados.notificacao.NotificadorDeChamado;
import umc.devapp.gerenciadorChamados.notificacao.ServicoNotificacaoFactory;
import umc.devapp.gerenciadorChamados.notificacao.SmsService;
import umc.devapp.gerenciadorChamados.notificacao.WhatsAppService;
import umc.devapp.gerenciadorChamados.repository.ChamadoRepository;
import umc.devapp.gerenciadorChamados.strategy.AtribuicaoPorMenorCarga;
import umc.devapp.gerenciadorChamados.strategy.CargaAtendente;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AtribuicaoService (Strategy)")
class AtribuicaoServiceTest {

    @Mock
    private ChamadoService chamados;
    @Mock
    private AtendenteService atendentes;
    @Mock
    private ChamadoRepository repositorio;

    private AtribuicaoService servico;
    private Chamado chamado;

    @BeforeEach
    void preparar() {
        Clock relogio = Fixtures.relogioEm(Fixtures.QUARTA.plusHours(1));
        NotificadorDeChamado notificador = new NotificadorDeChamado(
                new ServicoNotificacaoFactory(List.of(new EmailService(), new WhatsAppService(), new SmsService())),
                relogio);
        servico = new AtribuicaoService(chamados, atendentes, new AtribuicaoPorMenorCarga(), notificador,
                repositorio, relogio);
        chamado = Fixtures.chamadoDeManutencao();
        when(chamados.buscar(chamado.getId())).thenReturn(chamado);
    }

    @Test
    @DisplayName("positivo: sem atendente informado, a estratégia escolhe o de menor carga")
    void atribuicaoAutomatica() {
        // Arrange
        Atendente ocupado = Fixtures.tecnico();
        Atendente livre = new Atendente("Carlos", new Email("carlos@suporte.com"), "T002",
                TipoChamado.MANUTENCAO, Fixtures.QUARTA);
        when(atendentes.cargasAtivas()).thenReturn(List.of(new CargaAtendente(ocupado, 4), new CargaAtendente(livre, 0)));
        when(repositorio.save(chamado)).thenReturn(chamado);

        // Act
        servico.atribuir(chamado.getId(), Optional.empty());

        // Assert
        assertThat(chamado.getAtendente()).contains(livre);
        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
    }

    @Test
    @DisplayName("positivo: com atendente informado, não consulta a estratégia")
    void atribuicaoManual() {
        // Arrange
        Atendente tecnico = Fixtures.tecnico();
        when(atendentes.buscar(tecnico.getId())).thenReturn(tecnico);
        when(repositorio.save(chamado)).thenReturn(chamado);

        // Act
        servico.atribuir(chamado.getId(), Optional.of(tecnico.getId()));

        // Assert
        assertThat(chamado.getAtendente()).contains(tecnico);
        verify(atendentes, never()).cargasAtivas();
    }

    @Test
    @DisplayName("negativo: sem atendente disponível, recusa (422)")
    void semAtendenteDisponivel() {
        // Arrange
        when(atendentes.cargasAtivas()).thenReturn(List.of(new CargaAtendente(Fixtures.vendedor(), 0)));

        // Act + Assert
        assertThatThrownBy(() -> servico.atribuir(chamado.getId(), Optional.empty()))
                .isInstanceOf(RegraNegocioException.class);
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("negativo: atendente informado não existe (404)")
    void atendenteInexistente() {
        // Arrange
        when(atendentes.buscar("x")).thenThrow(new RecursoNaoEncontradoException("Atendente", "x"));

        // Act + Assert
        assertThatThrownBy(() -> servico.atribuir(chamado.getId(), Optional.of("x")))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
