package br.com.chamados.api;

import br.com.chamados.api.dto.AbrirChamadoRequest;
import br.com.chamados.api.dto.AlterarStatusRequest;
import br.com.chamados.api.dto.AtribuirRequest;
import br.com.chamados.api.dto.ChamadoResponse;
import br.com.chamados.api.dto.InteracaoRequest;
import br.com.chamados.api.dto.InteracaoResponse;
import br.com.chamados.api.dto.PaginaResposta;
import br.com.chamados.aplicacao.AtribuicaoService;
import br.com.chamados.aplicacao.ChamadoService;
import br.com.chamados.aplicacao.IndicadoresChamados;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.FiltroChamado;
import br.com.chamados.dominio.modelo.Prioridade;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.modelo.TipoChamado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/chamados")
@Tag(name = "Chamados", description = "Abertura, consulta, status, atribuição e histórico")
public class ChamadoController {

    private final ChamadoService chamados;
    private final AtribuicaoService atribuicao;
    private final Clock relogio;

    public ChamadoController(ChamadoService chamados, AtribuicaoService atribuicao, Clock relogio) {
        this.chamados = chamados;
        this.atribuicao = atribuicao;
        this.relogio = relogio;
    }

    @PostMapping
    @Operation(summary = "Abre um chamado de manutenção ou de vendas")
    public ResponseEntity<ChamadoResponse> abrir(@Valid @RequestBody AbrirChamadoRequest requisicao) {
        Chamado chamado = chamados.abrir(requisicao.clienteId(), requisicao.paraDados());
        return ResponseEntity.created(Localizacao.doNovoRecurso(chamado.getId())).body(resposta(chamado));
    }

    @GetMapping
    @Operation(summary = "Lista chamados com filtros opcionais e paginação")
    public PaginaResposta<ChamadoResponse> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) TipoChamado tipo,
            @RequestParam(required = false) Prioridade prioridade,
            @PageableDefault(size = 20, sort = "dataAbertura", direction = Sort.Direction.DESC) Pageable paginacao) {
        FiltroChamado filtro = new FiltroChamado(status, tipo, prioridade);
        return PaginaResposta.de(chamados.listar(filtro, paginacao), this::resposta);
    }

    @GetMapping("/indicadores")
    @Operation(summary = "Números do painel: total por status e chamados atrasados")
    public IndicadoresChamados indicadores() {
        return chamados.indicadores();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um chamado")
    public ChamadoResponse buscar(@PathVariable String id) {
        return resposta(chamados.buscar(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Altera o status do chamado (respeitando o fluxo permitido)")
    public ChamadoResponse alterarStatus(@PathVariable String id, @Valid @RequestBody AlterarStatusRequest requisicao,
                                         Principal usuario) {
        Chamado chamado = chamados.alterarStatus(id, requisicao.status(), requisicao.observacao(), usuario.getName());
        return resposta(chamado);
    }

    @PostMapping("/{id}/atribuicao")
    @Operation(summary = "Atribui um atendente (sem atendenteId, escolhe o de menor carga)")
    public ChamadoResponse atribuir(@PathVariable String id,
                                    @RequestBody(required = false) AtribuirRequest requisicao) {
        return resposta(atribuicao.atribuir(id, AtribuirRequest.atendenteDe(requisicao)));
    }

    @GetMapping("/{id}/interacoes")
    @Operation(summary = "Histórico de interações do chamado (relacionamento 1:n)")
    public List<InteracaoResponse> listarInteracoes(@PathVariable String id) {
        return chamados.buscar(id).getInteracoes().listar().stream()
                .map(InteracaoResponse::de)
                .toList();
    }

    @PostMapping("/{id}/interacoes")
    @Operation(summary = "Registra uma interação no histórico do chamado")
    public ResponseEntity<InteracaoResponse> registrarInteracao(@PathVariable String id,
                                                                @Valid @RequestBody InteracaoRequest requisicao,
                                                                Principal usuario) {
        Chamado chamado = chamados.registrarInteracao(id, usuario.getName(), requisicao.tipoAutor(),
                requisicao.mensagem());
        InteracaoResponse criada = chamado.getInteracoes().ultima()
                .map(InteracaoResponse::de)
                .orElseThrow();
        return ResponseEntity.created(Localizacao.daRequisicaoAtual()).body(criada);
    }

    private ChamadoResponse resposta(Chamado chamado) {
        return ChamadoResponse.de(chamado, LocalDateTime.now(relogio));
    }
}
