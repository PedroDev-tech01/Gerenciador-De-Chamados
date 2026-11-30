package br.com.chamados.aplicacao;

import br.com.chamados.Fixtures;
import br.com.chamados.dominio.excecao.RegraNegocioException;
import br.com.chamados.dominio.modelo.Avaliacao;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.valor.Nota;
import br.com.chamados.infraestrutura.persistencia.AvaliacaoRepository;
import br.com.chamados.infraestrutura.persistencia.ChamadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AvaliacaoService (relacionamento 1:1)")
class AvaliacaoServiceTest {

    @Mock
    private AvaliacaoRepository avaliacoes;
    @Mock
    private ChamadoService chamadoService;
    @Mock
    private ChamadoRepository chamados;

    private AvaliacaoService servico;
    private Chamado chamado;

    @BeforeEach
    void preparar() {
        servico = new AvaliacaoService(avaliacoes, chamadoService, chamados,
                Fixtures.relogioEm(Fixtures.QUARTA.plusDays(1)));
        chamado = Fixtures.chamadoDeManutencao();
        when(chamadoService.buscar(chamado.getId())).thenReturn(chamado);
    }

    @Test
    @DisplayName("avaliar um chamado resolvido salva a avaliação e fecha o chamado")
    void avaliarFechaChamado() {
        resolver(chamado);
        when(avaliacoes.existsByChamadoId(chamado.getId())).thenReturn(false);
        when(avaliacoes.save(any(Avaliacao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Avaliacao avaliacao = servico.avaliar(chamado.getId(), new Nota(5), "Excelente", true);

        assertThat(avaliacao.getChamadoId()).isEqualTo(chamado.getId());
        assertThat(avaliacao.getNota().satisfatoria()).isTrue();
        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.FECHADO);
        verify(chamados).save(chamado);
    }

    @Test
    @DisplayName("segunda avaliação do mesmo chamado gera conflito (409)")
    void avaliacaoDuplicada() {
        when(avaliacoes.existsByChamadoId(chamado.getId())).thenReturn(true);

        assertThatThrownBy(() -> servico.avaliar(chamado.getId(), new Nota(4), null, true))
                .isInstanceOf(ConflitoException.class);
        verify(avaliacoes, never()).save(any());
    }

    @Test
    @DisplayName("chamado que não está RESOLVIDO não pode ser avaliado (422)")
    void chamadoNaoResolvido() {
        when(avaliacoes.existsByChamadoId(chamado.getId())).thenReturn(false);

        assertThatThrownBy(() -> servico.avaliar(chamado.getId(), new Nota(3), null, false))
                .isInstanceOf(RegraNegocioException.class);
        verify(avaliacoes, never()).save(any());
    }

    private static void resolver(Chamado chamado) {
        LocalDateTime momento = Fixtures.QUARTA.plusHours(2);
        chamado.atribuirA(Fixtures.tecnico(), momento);
        chamado.alterarStatus(StatusChamado.RESOLVIDO, momento);
    }
}
