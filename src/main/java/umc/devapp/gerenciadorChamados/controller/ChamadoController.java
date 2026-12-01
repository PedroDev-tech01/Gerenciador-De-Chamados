package umc.devapp.gerenciadorChamados.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import umc.devapp.gerenciadorChamados.dto.AbrirChamadoRequest;
import umc.devapp.gerenciadorChamados.dto.AcaoRequest;
import umc.devapp.gerenciadorChamados.dto.AtribuirRequest;
import umc.devapp.gerenciadorChamados.dto.ChamadoResponse;
import umc.devapp.gerenciadorChamados.dto.FiltroChamado;
import umc.devapp.gerenciadorChamados.dto.IndicadoresChamados;
import umc.devapp.gerenciadorChamados.dto.InteracaoRequest;
import umc.devapp.gerenciadorChamados.dto.InteracaoResponse;
import umc.devapp.gerenciadorChamados.dto.PaginaResposta;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.Prioridade;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import umc.devapp.gerenciadorChamados.service.AtribuicaoService;
import umc.devapp.gerenciadorChamados.service.ChamadoService;

import java.security.Principal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller (MVC): recebe a requisição, delega ao Service e devolve DTOs. Não tem regra de negócio.
 */
@RestController
@RequestMapping("/api/chamados")
@Tag(name = "Chamados", description = "Abertura, consulta, ações (Command), atribuição e histórico")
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
    public ResponseEntity<ChamadoResponse> abrir(@Valid @RequestBody AbrirChamadoRequest requisicao) {  // REST: POST /api/chamados devolve 201
        Chamado chamado = chamados.abrir(requisicao);
        return ResponseEntity.created(Localizacao.doNovoRecurso(chamado.getId())).body(resposta(chamado));
    }

    @GetMapping
    @Operation(summary = "Lista chamados com filtros opcionais e paginação")
    public PaginaResposta<ChamadoResponse> listar(
            @RequestParam(name = "status", required = false) StatusChamado status,
            @RequestParam(name = "tipo", required = false) TipoChamado tipo,
            @RequestParam(name = "prioridade", required = false) Prioridade prioridade,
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
    @Operation(summary = "Consulta um chamado (404 se o id não existir)")
    public ChamadoResponse buscar(@PathVariable("id") String id) {
        return resposta(chamados.buscar(id));
    }

    @PostMapping("/{id}/acoes/{acao}")
    @Operation(summary = "Executa uma ação (Command): iniciar-atendimento, aguardar-cliente, resolver, reabrir, fechar, cancelar")
    public ChamadoResponse executarAcao(@PathVariable("id") String id, @PathVariable("acao") String acao,
                                        @Valid @RequestBody(required = false) AcaoRequest requisicao,
                                        Principal usuario) {
        Chamado chamado = chamados.executarAcao(id, acao, AcaoRequest.observacaoDe(requisicao), usuario.getName());
        return resposta(chamado);
    }

    @PostMapping("/{id}/atribuicao")
    @Operation(summary = "Atribui um atendente (sem atendenteId, escolhe o de menor carga)")
    public ChamadoResponse atribuir(@PathVariable("id") String id,
                                    @RequestBody(required = false) AtribuirRequest requisicao) {
        return resposta(atribuicao.atribuir(id, AtribuirRequest.atendenteDe(requisicao)));
    }

    @GetMapping("/{id}/interacoes")
    @Operation(summary = "Histórico de interações do chamado (relacionamento 1:N)")
    public List<InteracaoResponse> listarInteracoes(@PathVariable("id") String id) {
        return chamados.buscar(id).listarInteracoes().stream()
                .map(InteracaoResponse::de)
                .toList();
    }

    @PostMapping("/{id}/interacoes")
    @Operation(summary = "Registra uma interação no histórico do chamado")
    public ResponseEntity<InteracaoResponse> registrarInteracao(@PathVariable("id") String id,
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
        return ChamadoResponse.de(chamado, LocalDateTime.now(relogio), chamados.acoesPermitidas(chamado));
    }
}
