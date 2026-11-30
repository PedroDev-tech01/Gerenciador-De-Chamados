package br.com.chamados.api;

import br.com.chamados.api.dto.ChamadoResponse;
import br.com.chamados.api.dto.ClienteRequest;
import br.com.chamados.api.dto.ClienteResponse;
import br.com.chamados.api.dto.PaginaResposta;
import br.com.chamados.aplicacao.ChamadoService;
import br.com.chamados.aplicacao.ClienteService;
import br.com.chamados.dominio.modelo.Cliente;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "Cadastro de clientes e seus chamados")
public class ClienteController {

    private final ClienteService clientes;
    private final ChamadoService chamados;
    private final Clock relogio;

    public ClienteController(ClienteService clientes, ChamadoService chamados, Clock relogio) {
        this.clientes = clientes;
        this.chamados = chamados;
        this.relogio = relogio;
    }

    @PostMapping
    @Operation(summary = "Cadastra um cliente")
    public ResponseEntity<ClienteResponse> cadastrar(@Valid @RequestBody ClienteRequest requisicao) {
        Cliente cliente = clientes.cadastrar(requisicao.paraDados());
        return ResponseEntity.created(Localizacao.doNovoRecurso(cliente.getId())).body(ClienteResponse.de(cliente));
    }

    @GetMapping
    @Operation(summary = "Lista clientes com paginação")
    public PaginaResposta<ClienteResponse> listar(@PageableDefault(size = 20, sort = "nome") Pageable paginacao) {
        return PaginaResposta.de(clientes.listar(paginacao), ClienteResponse::de);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um cliente")
    public ClienteResponse buscar(@PathVariable String id) {
        return ClienteResponse.de(clientes.buscar(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza os dados de um cliente")
    public ClienteResponse atualizar(@PathVariable String id, @Valid @RequestBody ClienteRequest requisicao) {
        return ClienteResponse.de(clientes.atualizar(id, requisicao.paraDados()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desativa um cliente (exclusão lógica, somente ADMIN)")
    public ResponseEntity<Void> desativar(@PathVariable String id) {
        clientes.desativar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/chamados")
    @Operation(summary = "Chamados do cliente (relacionamento 1:n)")
    public PaginaResposta<ChamadoResponse> chamadosDoCliente(
            @PathVariable String id,
            @PageableDefault(size = 20, sort = "dataAbertura", direction = Sort.Direction.DESC) Pageable paginacao) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        return PaginaResposta.de(chamados.listarDoCliente(id, paginacao), chamado -> ChamadoResponse.de(chamado, agora));
    }
}
