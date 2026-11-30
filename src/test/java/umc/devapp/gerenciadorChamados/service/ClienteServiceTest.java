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
import umc.devapp.gerenciadorChamados.entity.Cliente;
import umc.devapp.gerenciadorChamados.entity.DadosCliente;
import umc.devapp.gerenciadorChamados.exception.ConflitoException;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.repository.ClienteRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Padrão AAA (Arrange, Act, Assert) e, para cada método do Service, um cenário positivo e um negativo.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteService")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clientes;

    private ClienteService servico;
    private final DadosCliente dados = Fixtures.dadosCliente(false);
    private final Pageable pagina = PageRequest.of(0, 20);

    @BeforeEach
    void preparar() {
        servico = new ClienteService(clientes, Fixtures.relogioEm(Fixtures.QUARTA));
    }

    @Nested
    @DisplayName("cadastrar")
    class Cadastrar {

        @Test
        @DisplayName("positivo: cadastra cliente ativo")
        void positivo() {
            // Arrange
            when(clientes.existsByEmailEndereco("maria@empresa.com")).thenReturn(false);
            when(clientes.existsByDocumentoNumero("52998224725")).thenReturn(false);
            when(clientes.save(any(Cliente.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

            // Act
            Cliente cliente = servico.cadastrar(dados);

            // Assert
            assertThat(cliente.isAtivo()).isTrue();
            assertThat(cliente.getDataCadastro()).isEqualTo(Fixtures.QUARTA);
        }

        @Test
        @DisplayName("negativo: e-mail repetido gera conflito (409)")
        void negativo() {
            // Arrange
            when(clientes.existsByEmailEndereco("maria@empresa.com")).thenReturn(true);

            // Act + Assert
            assertThatThrownBy(() -> servico.cadastrar(dados)).isInstanceOf(ConflitoException.class);
            verify(clientes, never()).save(any());
        }
    }

    @Nested
    @DisplayName("buscar")
    class Buscar {

        @Test
        @DisplayName("positivo: encontra pelo id")
        void positivo() {
            // Arrange
            Cliente cliente = Fixtures.cliente(false);
            when(clientes.findById(cliente.getId())).thenReturn(Optional.of(cliente));

            // Act
            Cliente encontrado = servico.buscar(cliente.getId());

            // Assert
            assertThat(encontrado).isSameAs(cliente);
        }

        @Test
        @DisplayName("negativo: id inexistente gera 404")
        void negativo() {
            // Arrange
            when(clientes.findById("x")).thenReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> servico.buscar("x")).isInstanceOf(RecursoNaoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("listar")
    class Listar {

        @Test
        @DisplayName("positivo: devolve a página de clientes")
        void positivo() {
            // Arrange
            when(clientes.findAll(pagina)).thenReturn(new PageImpl<>(List.of(Fixtures.cliente(false))));

            // Act
            Page<Cliente> resultado = servico.listar(pagina);

            // Assert
            assertThat(resultado.getContent()).hasSize(1);
        }

        @Test
        @DisplayName("negativo: sem clientes devolve página vazia")
        void negativo() {
            // Arrange
            when(clientes.findAll(pagina)).thenReturn(Page.empty());

            // Act
            Page<Cliente> resultado = servico.listar(pagina);

            // Assert
            assertThat(resultado.getContent()).isEmpty();
        }
    }

    @Nested
    @DisplayName("atualizar")
    class Atualizar {

        @Test
        @DisplayName("positivo: altera os dados")
        void positivo() {
            // Arrange
            Cliente cliente = Fixtures.cliente(false);
            when(clientes.findById(cliente.getId())).thenReturn(Optional.of(cliente));
            when(clientes.existsByEmailEnderecoAndIdNot("maria@empresa.com", cliente.getId())).thenReturn(false);
            when(clientes.existsByDocumentoNumeroAndIdNot("52998224725", cliente.getId())).thenReturn(false);
            when(clientes.save(cliente)).thenReturn(cliente);

            // Act
            Cliente atualizado = servico.atualizar(cliente.getId(), Fixtures.dadosCliente(true));

            // Assert
            assertThat(atualizado.isVip()).isTrue();
        }

        @Test
        @DisplayName("negativo: e-mail de outro cliente gera conflito (409)")
        void negativo() {
            // Arrange
            Cliente cliente = Fixtures.cliente(false);
            when(clientes.findById(cliente.getId())).thenReturn(Optional.of(cliente));
            when(clientes.existsByEmailEnderecoAndIdNot("maria@empresa.com", cliente.getId())).thenReturn(true);

            // Act + Assert
            assertThatThrownBy(() -> servico.atualizar(cliente.getId(), dados)).isInstanceOf(ConflitoException.class);
        }
    }

    @Nested
    @DisplayName("desativar")
    class Desativar {

        @Test
        @DisplayName("positivo: exclusão lógica")
        void positivo() {
            // Arrange
            Cliente cliente = Fixtures.cliente(false);
            when(clientes.findById(cliente.getId())).thenReturn(Optional.of(cliente));

            // Act
            servico.desativar(cliente.getId());

            // Assert
            assertThat(cliente.isAtivo()).isFalse();
            verify(clientes).save(cliente);
        }

        @Test
        @DisplayName("negativo: id inexistente gera 404 e nada é salvo")
        void negativo() {
            // Arrange
            when(clientes.findById("x")).thenReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> servico.desativar("x")).isInstanceOf(RecursoNaoEncontradoException.class);
            verify(clientes, never()).save(any());
        }
    }
}
