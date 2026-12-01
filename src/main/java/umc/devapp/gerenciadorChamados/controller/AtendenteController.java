package umc.devapp.gerenciadorChamados.controller;

import umc.devapp.gerenciadorChamados.dto.AtendenteRequest;
import umc.devapp.gerenciadorChamados.dto.AtendenteResponse;
import umc.devapp.gerenciadorChamados.dto.ChamadoResponse;
import umc.devapp.gerenciadorChamados.dto.PaginaResposta;
import umc.devapp.gerenciadorChamados.service.AtendenteService;
import umc.devapp.gerenciadorChamados.service.ChamadoService;
import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/atendentes")
@Tag(name = "Atendentes", description = "Técnicos de manutenção e vendedores")
public class AtendenteController {

    private final AtendenteService atendentes;
    private final ChamadoService chamados;
    private final Clock relogio;

    public AtendenteController(AtendenteService atendentes, ChamadoService chamados, Clock relogio) {
        this.atendentes = atendentes;
        this.chamados = chamados;
        this.relogio = relogio;
    }

    @PostMapping
    @Operation(summary = "Cadastra um atendente (somente ADMIN)")
    public ResponseEntity<AtendenteResponse> cadastrar(@Valid @RequestBody AtendenteRequest requisicao) {
        Atendente atendente = atendentes.cadastrar(requisicao.nome(), new Email(requisicao.email()),
                requisicao.matricula(), requisicao.especialidade());
        return ResponseEntity.created(Localizacao.doNovoRecurso(atendente.getId()))
                .body(AtendenteResponse.de(atendente));
    }

    @GetMapping
    @Operation(summary = "Lista atendentes com paginação")
    public PaginaResposta<AtendenteResponse> listar(@PageableDefault(size = 20, sort = "nome") Pageable paginacao) {
        return PaginaResposta.de(atendentes.listar(paginacao), AtendenteResponse::de);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um atendente")
    public AtendenteResponse buscar(@PathVariable("id") String id) {
        return AtendenteResponse.de(atendentes.buscar(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desativa um atendente (exclusão lógica, somente ADMIN)")
    public ResponseEntity<Void> desativar(@PathVariable("id") String id) {
        atendentes.desativar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/chamados")
    @Operation(summary = "Chamados atribuídos ao atendente (relacionamento 1:n)")
    public PaginaResposta<ChamadoResponse> chamadosDoAtendente(
            @PathVariable("id") String id,
            @PageableDefault(size = 20, sort = "dataAbertura", direction = Sort.Direction.DESC) Pageable paginacao) {
        atendentes.buscar(id);
        LocalDateTime agora = LocalDateTime.now(relogio);
        return PaginaResposta.de(chamados.listarDoAtendente(id, paginacao), chamado -> ChamadoResponse.de(chamado, agora, chamados.acoesPermitidas(chamado)));
    }
}
