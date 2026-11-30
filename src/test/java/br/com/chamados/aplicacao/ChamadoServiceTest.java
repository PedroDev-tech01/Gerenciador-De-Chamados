package br.com.chamados.aplicacao;

import br.com.chamados.Fixtures;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.Cliente;
import br.com.chamados.dominio.modelo.Prioridade;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.modelo.TipoAutor;
import br.com.chamados.infraestrutura.persistencia.ChamadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChamadoService")
class ChamadoServiceTest {

    @Mock
    private ChamadoRepository chamados;
    @Mock
    private ClienteService clientes;

    private ChamadoService servico;

    @BeforeEach
    void preparar() {
        servico = new ChamadoService(chamados, clientes, Fixtures.fabricaEm(Fixtures.QUARTA),
                Fixtures.relogioEm(Fixtures.QUARTA.plusHours(1)));
    }

    @Test
    @DisplayName("abre o chamado para o cliente e salva")
    void abrir() {
        Cliente cliente = Fixtures.cliente(false);
        when(clientes.buscar(cliente.getId())).thenReturn(cliente);
        when(chamados.save(any(Chamado.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Chamado chamado = servico.abrir(cliente.getId(), Fixtures.manutencao(Prioridade.MEDIA));

        assertThat(chamado.getClienteId()).isEqualTo(cliente.getId());
        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.ABERTO);
        verify(chamados).save(chamado);
    }

    @Test
    @DisplayName("buscar chamado inexistente lança 404")
    void buscarInexistente() {
        when(chamados.findById("inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.buscar("inexistente"))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    @DisplayName("alterar status grava a observação do atendente no histórico")
    void alterarStatusComObservacao() {
        Chamado chamado = Fixtures.chamadoDeManutencao();
        when(chamados.findById(chamado.getId())).thenReturn(Optional.of(chamado));
        when(chamados.save(chamado)).thenReturn(chamado);

        servico.alterarStatus(chamado.getId(), StatusChamado.CANCELADO, "Cliente desistiu", "ana");

        assertThat(chamado.getStatus()).isEqualTo(StatusChamado.CANCELADO);
        assertThat(chamado.getInteracoes().listar())
                .anyMatch(interacao -> interacao.autor().equals("ana")
                        && interacao.tipoAutor() == TipoAutor.ATENDENTE
                        && interacao.mensagem().equals("Cliente desistiu"));
    }

    @Test
    @DisplayName("indicadores somam os chamados por status e contam os atrasados")
    void indicadores() {
        when(chamados.countByStatus(any(StatusChamado.class))).thenReturn(0L);
        when(chamados.countByStatus(StatusChamado.ABERTO)).thenReturn(3L);
        when(chamados.countByStatus(StatusChamado.FECHADO)).thenReturn(2L);
        when(chamados.countByStatusInAndPrazoAtendimentoBefore(any(), any())).thenReturn(1L);

        IndicadoresChamados indicadores = servico.indicadores();

        assertThat(indicadores.total()).isEqualTo(5);
        assertThat(indicadores.porStatus()).containsEntry(StatusChamado.ABERTO, 3L);
        assertThat(indicadores.atrasados()).isEqualTo(1);
    }

    @Test
    @DisplayName("listar chamados de cliente inexistente lança 404 sem consultar chamados")
    void listarDoClienteInexistente() {
        when(clientes.buscar("c1")).thenThrow(new RecursoNaoEncontradoException("Cliente", "c1"));

        assertThatThrownBy(() -> servico.listarDoCliente("c1", null))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verifyNoInteractions(chamados);
    }
}
