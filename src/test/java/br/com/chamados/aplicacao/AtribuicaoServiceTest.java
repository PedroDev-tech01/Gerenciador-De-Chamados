package br.com.chamados.aplicacao;

import br.com.chamados.Fixtures;
import br.com.chamados.dominio.atribuicao.AtribuicaoPorMenorCarga;
import br.com.chamados.dominio.atribuicao.CargaAtendente;
import br.com.chamados.dominio.excecao.RegraNegocioException;
import br.com.chamados.dominio.modelo.Atendente;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.modelo.TipoChamado;
import br.com.chamados.dominio.valor.Email;
import br.com.chamados.infraestrutura.persistencia.ChamadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AtribuicaoService")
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
        servico = new AtribuicaoService(chamados, atendentes, new AtribuicaoPorMenorCarga(), repositorio,
                Fixtures.relogioEm(Fixtures.QUARTA.plusHours(1)));
        chamado = Fixtures.chamadoDeManutencao();
        when(chamados.buscar(chamado.getId())).thenReturn(chamado);
    }

    @Test
    @DisplayName("sem atendente informado, usa a estratégia de menor carga")
    void atribuicaoAutomatica() {
        Atendente ocupado = Fixtures.tecnico();
        Atendente livre = new Atendente("Carlos", new Email("carlos@suporte.com"), "T002",
                TipoChamado.MANUTENCAO, Fixtures.QUARTA);
        when(atendentes.cargasAtivas()).thenReturn(
                List.of(new CargaAtendente(ocupado, 4), new CargaAtendente(livre, 0)));
        when(repositorio.save(chamado)).thenReturn(chamado);

        servico.atribuir(chamado.getId(), Optional.empty());

        assertThat(chamado.getAtendenteId()).isEqualTo(livre.getId());
        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
    }

    @Test
    @DisplayName("com atendente informado, não consulta a estratégia")
    void atribuicaoManual() {
        Atendente tecnico = Fixtures.tecnico();
        when(atendentes.buscar(tecnico.getId())).thenReturn(tecnico);
        when(repositorio.save(chamado)).thenReturn(chamado);

        servico.atribuir(chamado.getId(), Optional.of(tecnico.getId()));

        assertThat(chamado.getAtendenteId()).isEqualTo(tecnico.getId());
        verify(atendentes, never()).cargasAtivas();
    }

    @Test
    @DisplayName("sem atendente disponível, recusa a atribuição")
    void semAtendenteDisponivel() {
        when(atendentes.cargasAtivas()).thenReturn(List.of(new CargaAtendente(Fixtures.vendedor(), 0)));

        assertThatThrownBy(() -> servico.atribuir(chamado.getId(), Optional.empty()))
                .isInstanceOf(RegraNegocioException.class);
        verify(repositorio, never()).save(any());
    }
}
