package umc.devapp.gerenciadorChamados.service;

import umc.devapp.gerenciadorChamados.exception.ConflitoException;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.entity.Cliente;
import umc.devapp.gerenciadorChamados.entity.DadosCliente;
import umc.devapp.gerenciadorChamados.repository.ClienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Casos de uso de clientes (SRP: só cuida de clientes).
 */
@Service
public class ClienteService {

    private final ClienteRepository clientes;
    private final Clock relogio;

    public ClienteService(ClienteRepository clientes, Clock relogio) {
        this.clientes = clientes;
        this.relogio = relogio;
    }

    public Cliente cadastrar(DadosCliente dados) {
        ConflitoException.seVerdadeiro(clientes.existsByEmailEndereco(dados.email().endereco()),
                "Já existe um cliente com o e-mail " + dados.email() + ".");
        ConflitoException.seVerdadeiro(clientes.existsByDocumentoNumero(dados.documento().numero()),
                "Já existe um cliente com este CPF/CNPJ.");
        return clientes.save(new Cliente(dados, LocalDateTime.now(relogio)));
    }

    public Cliente buscar(String id) {
        return clientes.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    public Page<Cliente> listar(Pageable paginacao) {
        return clientes.findAll(paginacao);
    }

    public Cliente atualizar(String id, DadosCliente dados) {
        Cliente cliente = buscar(id);
        ConflitoException.seVerdadeiro(clientes.existsByEmailEnderecoAndIdNot(dados.email().endereco(), id),
                "Já existe outro cliente com o e-mail " + dados.email() + ".");
        ConflitoException.seVerdadeiro(clientes.existsByDocumentoNumeroAndIdNot(dados.documento().numero(), id),
                "Já existe outro cliente com este CPF/CNPJ.");
        cliente.atualizar(dados);
        return clientes.save(cliente);
    }

    /**
     * Exclusão lógica: o cliente fica inativo para preservar o histórico de chamados.
     */
    public void desativar(String id) {
        Cliente cliente = buscar(id);
        cliente.desativar();
        clientes.save(cliente);
    }
}
