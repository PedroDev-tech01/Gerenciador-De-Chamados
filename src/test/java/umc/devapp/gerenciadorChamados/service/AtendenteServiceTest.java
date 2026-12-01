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
import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
import umc.devapp.gerenciadorChamados.exception.ConflitoException;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.repository.AtendenteRepository;
import umc.devapp.gerenciadorChamados.repository.ChamadoRepository;
import umc.devapp.gerenciadorChamados.strategy.CargaAtendente;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AtendenteService")
class AtendenteServiceTest {

    @Mock
    private AtendenteRepository atendentes;
    @Mock
    private ChamadoRepository chamados;

    private AtendenteService servico;
    private final Pageable pagina = PageRequest.of(0, 20);

    @BeforeEach
    void preparar() {
        servico = new AtendenteService(atendentes, chamados, Fixtures.relogioEm(Fixtures.QUARTA));
    }

    @Nested
    @DisplayName("cadastrar")
    class Cadastrar {

        @Test
        @DisplayName("positivo: cadastra atendente ativo")
        void positivo() {
            // Arrange
            when(atendentes.existsByMatricula("T009")).thenReturn(false);
            when(atendentes.save(any(Atendente.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

            // Act
            Atendente atendente = servico.cadastrar("Bia", new Email("bia@suporte.com"), "T009", TipoChamado.MANUTENCAO);

            // Assert
            assertThat(atendente.isAtivo()).isTrue();
            assertThat(atendente.getEspecialidade()).isEqualTo(TipoChamado.MANUTENCAO);
        }

        @Test
        @DisplayName("negativo: matrícula repetida gera conflito (409)")
        void negativo() {
            // Arrange
            when(atendentes.existsByMatricula("T001")).thenReturn(true);

            // Act + Assert
            assertThatThrownBy(() -> servico.cadastrar("Bia", new Email("bia@suporte.com"), "T001", TipoChamado.VENDAS))
                    .isInstanceOf(ConflitoException.class);
            verify(atendentes, never()).save(any());
        }

        @Test
        @DisplayName("negativo: e-mail repetido gera conflito (409)")
        void negativoEmail() {
            // Arrange
            when(atendentes.existsByMatricula("T009")).thenReturn(false);
            when(atendentes.existsByEmailEndereco("joao@suporte.com")).thenReturn(true);

            // Act + Assert
            assertThatThrownBy(() -> servico.cadastrar("João", new Email("joao@suporte.com"), "T009", TipoChamado.MANUTENCAO))
                    .isInstanceOf(ConflitoException.class);
            verify(atendentes, never()).save(any());
        }
    }

    @Nested
    @DisplayName("buscar")
    class Buscar {

        @Test
        @DisplayName("positivo: encontra pelo id")
        void positivo() {
            // Arrange
            Atendente tecnico = Fixtures.tecnico();
            when(atendentes.findById(tecnico.getId())).thenReturn(Optional.of(tecnico));

            // Act + Assert
            assertThat(servico.buscar(tecnico.getId())).isSameAs(tecnico);
        }

        @Test
        @DisplayName("negativo: id inexistente gera 404")
        void negativo() {
            // Arrange
            when(atendentes.findById("x")).thenReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> servico.buscar("x")).isInstanceOf(RecursoNaoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("listar")
    class Listar {

        @Test
        @DisplayName("positivo: devolve a página de atendentes")
        void positivo() {
            // Arrange
            when(atendentes.findAll(pagina)).thenReturn(new PageImpl<>(List.of(Fixtures.tecnico(), Fixtures.vendedor())));

            // Act
            Page<Atendente> resultado = servico.listar(pagina);

            // Assert
            assertThat(resultado.getContent()).hasSize(2);
        }

        @Test
        @DisplayName("negativo: sem atendentes devolve página vazia")
        void negativo() {
            // Arrange
            when(atendentes.findAll(pagina)).thenReturn(Page.empty());

            // Act + Assert
            assertThat(servico.listar(pagina).getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("desativar")
    class Desativar {

        @Test
        @DisplayName("positivo: atendente deixa de receber chamados")
        void positivo() {
            // Arrange
            Atendente tecnico = Fixtures.tecnico();
            when(atendentes.findById(tecnico.getId())).thenReturn(Optional.of(tecnico));

            // Act
            servico.desativar(tecnico.getId());

            // Assert
            assertThat(tecnico.podeAtender(TipoChamado.MANUTENCAO)).isFalse();
            verify(atendentes).save(tecnico);
        }

        @Test
        @DisplayName("negativo: id inexistente gera 404")
        void negativo() {
            // Arrange
            when(atendentes.findById("x")).thenReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> servico.desativar("x")).isInstanceOf(RecursoNaoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("cargasAtivas")
    class CargasAtivas {

        @Test
        @DisplayName("positivo: conta os chamados em andamento de cada atendente")
        void positivo() {
            // Arrange
            Atendente tecnico = Fixtures.tecnico();
            when(atendentes.findByAtivoTrue()).thenReturn(List.of(tecnico));
            when(chamados.contarPorAtendenteEStatus(eq(tecnico.getId()), anyCollection())).thenReturn(3L);

            // Act
            List<CargaAtendente> cargas = servico.cargasAtivas();

            // Assert
            assertThat(cargas).containsExactly(new CargaAtendente(tecnico, 3));
        }

        @Test
        @DisplayName("negativo: sem atendentes ativos devolve lista vazia")
        void negativo() {
            // Arrange
            when(atendentes.findByAtivoTrue()).thenReturn(List.of());

            // Act + Assert
            assertThat(servico.cargasAtivas()).isEmpty();
        }
    }
}
