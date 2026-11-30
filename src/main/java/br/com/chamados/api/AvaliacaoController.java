package br.com.chamados.api;

import br.com.chamados.api.dto.AvaliacaoRequest;
import br.com.chamados.api.dto.AvaliacaoResponse;
import br.com.chamados.aplicacao.AvaliacaoService;
import br.com.chamados.dominio.modelo.Avaliacao;
import br.com.chamados.dominio.valor.Nota;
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

/**
 * Sub-recurso singular: cada chamado tem no máximo UMA avaliação (relacionamento 1:1).
 */
@RestController
@RequestMapping("/api/chamados/{chamadoId}/avaliacao")
@Tag(name = "Avaliação", description = "Avaliação do atendimento (relacionamento 1:1 com o chamado)")
public class AvaliacaoController {

    private final AvaliacaoService avaliacoes;

    public AvaliacaoController(AvaliacaoService avaliacoes) {
        this.avaliacoes = avaliacoes;
    }

    @PostMapping
    @Operation(summary = "Avalia um chamado RESOLVIDO e o fecha")
    public ResponseEntity<AvaliacaoResponse> avaliar(@PathVariable String chamadoId,
                                                     @Valid @RequestBody AvaliacaoRequest requisicao) {
        Avaliacao avaliacao = avaliacoes.avaliar(chamadoId, new Nota(requisicao.nota()), requisicao.comentario(),
                requisicao.problemaResolvido());
        return ResponseEntity.created(Localizacao.daRequisicaoAtual()).body(AvaliacaoResponse.de(avaliacao));
    }

    @GetMapping
    @Operation(summary = "Consulta a avaliação do chamado")
    public AvaliacaoResponse buscar(@PathVariable String chamadoId) {
        return AvaliacaoResponse.de(avaliacoes.buscarDoChamado(chamadoId));
    }
}
