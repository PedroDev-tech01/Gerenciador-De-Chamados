package br.com.chamados.aplicacao;

import br.com.chamados.Fixtures;
import br.com.chamados.dominio.modelo.Cliente;
import br.com.chamados.dominio.modelo.DadosCliente;
import br.com.chamados.dominio.valor.Documento;
import br.com.chamados.dominio.valor.Email;
import br.com.chamados.dominio.valor.Telefone;
import br.com.chamados.infraestrutura.persistencia.ClienteRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteService")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clientes;

    private ClienteService servico;
    private final DadosCliente dados = new DadosCliente("Maria Souza", new Email("maria@empresa.com"),
            new Telefone("11987654321"), new Documento("52998224725"), null, false);

    @BeforeEach
    void preparar() {
        servico = new ClienteService(clientes, Fixtures.relogioEm(Fixtures.QUARTA));
    }

    @Test
    @DisplayName("cadastra cliente ativo")
    void cadastrar() {
        when(clientes.existsByEmailEndereco("maria@empresa.com")).thenReturn(false);
        when(clientes.existsByDocumentoNumero("52998224725")).thenReturn(false);
        when(clientes.save(any(Cliente.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Cliente cliente = servico.cadastrar(dados);

        assertThat(cliente.isAtivo()).isTrue();
        assertThat(cliente.getDataCadastro()).isEqualTo(Fixtures.QUARTA);
    }

    @Test
    @DisplayName("e-mail repetido gera conflito (409)")
    void emailDuplicado() {
        when(clientes.existsByEmailEndereco("maria@empresa.com")).thenReturn(true);

        assertThatThrownBy(() -> servico.cadastrar(dados)).isInstanceOf(ConflitoException.class);
        verify(clientes, never()).save(any());
    }

    @Test
    @DisplayName("desativar é exclusão lógica")
    void desativar() {
        Cliente cliente = Fixtures.cliente(false);
        when(clientes.findById(cliente.getId())).thenReturn(Optional.of(cliente));

        servico.desativar(cliente.getId());

        assertThat(cliente.isAtivo()).isFalse();
        verify(clientes).save(cliente);
    }
}
