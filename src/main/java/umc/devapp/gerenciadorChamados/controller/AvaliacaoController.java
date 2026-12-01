package umc.devapp.gerenciadorChamados.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import umc.devapp.gerenciadorChamados.dto.AvaliacaoRequest;
import umc.devapp.gerenciadorChamados.dto.AvaliacaoResponse;
import umc.devapp.gerenciadorChamados.entity.Avaliacao;
import umc.devapp.gerenciadorChamados.service.ChamadoService;

/**
 * Sub-recurso singular: cada chamado tem no máximo UMA avaliação (relacionamento 1:1).
 */
@RestController
@RequestMapping("/api/chamados/{chamadoId}/avaliacao")
@Tag(name = "Avaliação", description = "Avaliação do atendimento (relacionamento 1:1 com o chamado)")
public class AvaliacaoController {

    private final ChamadoService chamados;

    public AvaliacaoController(ChamadoService chamados) {
        this.chamados = chamados;
    }

    @PostMapping
    @Operation(summary = "Avalia um chamado RESOLVIDO e o fecha (409 se já avaliado)")
    public ResponseEntity<AvaliacaoResponse> avaliar(@PathVariable("chamadoId") String chamadoId,
                                                     @Valid @RequestBody AvaliacaoRequest requisicao) {
        Avaliacao avaliacao = chamados.avaliar(chamadoId, requisicao);
        return ResponseEntity.created(Localizacao.daRequisicaoAtual()).body(AvaliacaoResponse.de(chamadoId, avaliacao));
    }

    @GetMapping
    @Operation(summary = "Consulta a avaliação do chamado (404 se ainda não avaliado)")
    public AvaliacaoResponse buscar(@PathVariable("chamadoId") String chamadoId) {
        return AvaliacaoResponse.de(chamadoId, chamados.buscarAvaliacao(chamadoId));
    }
}
