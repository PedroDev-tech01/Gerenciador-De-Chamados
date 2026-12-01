package umc.devapp.gerenciadorChamados.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import umc.devapp.gerenciadorChamados.command.AcaoChamadoFactory;
import umc.devapp.gerenciadorChamados.command.DadosAcao;
import umc.devapp.gerenciadorChamados.command.ICommand;
import umc.devapp.gerenciadorChamados.decorator.ContextoSla;
import umc.devapp.gerenciadorChamados.decorator.PrazoSla;
import umc.devapp.gerenciadorChamados.dto.AbrirChamadoRequest;
import umc.devapp.gerenciadorChamados.dto.AvaliacaoRequest;
import umc.devapp.gerenciadorChamados.dto.FiltroChamado;
import umc.devapp.gerenciadorChamados.dto.IndicadoresChamados;
import umc.devapp.gerenciadorChamados.entity.Avaliacao;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.ChamadoBuilder;
import umc.devapp.gerenciadorChamados.entity.Cliente;
import umc.devapp.gerenciadorChamados.entity.Interacao;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoAutor;
import umc.devapp.gerenciadorChamados.entity.valor.Nota;
import umc.devapp.gerenciadorChamados.exception.ConflitoException;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.exception.RegraNegocioException;
import umc.devapp.gerenciadorChamados.notificacao.NotificadorDeChamado;
import umc.devapp.gerenciadorChamados.repository.ChamadoRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Regras de negócio do chamado. Usa os padrões:
 * <ul>
 *   <li>Decorator ({@link PrazoSla}) para calcular o prazo;</li>
 *   <li>Builder ({@link ChamadoBuilder}) para montar o chamado;</li>
 *   <li>Command + Factory Method ({@link AcaoChamadoFactory}) para as ações de status;</li>
 *   <li>DIP ({@link NotificadorDeChamado}) para avisar o cliente.</li>
 * </ul>
 * Todas as dependências chegam pelo construtor (injeção de dependência).
 */
@Service
public class ChamadoService {

    private final ChamadoRepository chamados;
    private final ClienteService clientes;
    private final PrazoSla prazoSla;
    private final AcaoChamadoFactory fabricaDeAcoes;
    private final NotificadorDeChamado notificador;
    private final Clock relogio;

    public ChamadoService(ChamadoRepository chamados, ClienteService clientes, PrazoSla prazoSla,
                          AcaoChamadoFactory fabricaDeAcoes, NotificadorDeChamado notificador, Clock relogio) {
        this.chamados = chamados;
        this.clientes = clientes;
        this.prazoSla = prazoSla;
        this.fabricaDeAcoes = fabricaDeAcoes;
        this.notificador = notificador;
        this.relogio = relogio;
    }

    public Chamado abrir(AbrirChamadoRequest requisicao) {
        Cliente cliente = clientes.buscar(requisicao.clienteId());
        LocalDateTime agora = LocalDateTime.now(relogio);
        Duration prazo = prazoSla.calcular(  // Padrão Decorator: usado aqui para calcular o prazo
                new ContextoSla(requisicao.prioridade(), requisicao.tipo(), agora, cliente.isVip()));
        Chamado chamado = new ChamadoBuilder()  // Padrão Builder: usado aqui para montar o chamado
                .comTitulo(requisicao.titulo())
                .comDescricao(requisicao.descricao())
                .comTipo(requisicao.tipo())
                .comCategoria(requisicao.categoria())
                .comPrioridade(requisicao.prioridade())
                .doCliente(cliente)
                .comLocalAtendimento(requisicao.localAtendimento())
                .comValorEstimado(requisicao.valorEstimado())
                .abertoEm(agora)
                .comPrazoAtendimento(agora.plus(prazo))
                .constroi();
        notificador.notificar(chamado, "recebemos o seu chamado \"" + chamado.getTitulo() + "\".");  // Padrão DIP: chamado aqui
        return chamados.save(chamado);
    }

    public Chamado buscar(String id) {
        return chamados.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado", id));
    }

    public Page<Chamado> listar(FiltroChamado filtro, Pageable paginacao) {
        return chamados.buscar(filtro, paginacao);
    }

    public Page<Chamado> listarDoCliente(String clienteId, Pageable paginacao) {
        clientes.buscar(clienteId);
        return chamados.buscarPorCliente(clienteId, paginacao);
    }

    public Page<Chamado> listarDoAtendente(String atendenteId, Pageable paginacao) {
        return chamados.buscarPorAtendente(atendenteId, paginacao);
    }

    /**
     * Executa uma ação (Command) escolhida pela fábrica (Factory Method) e avisa o cliente.
     */
    public Chamado executarAcao(String id, String nomeDaAcao, String observacao, String autor) {
        Chamado chamado = buscar(id);
        ICommand acao = fabricaDeAcoes.criar(nomeDaAcao);  // Padrão Factory: chamada aqui
        acao.executar(chamado, new DadosAcao(autor, observacao, LocalDateTime.now(relogio)));  // Padrão Command: executado aqui
        notificador.notificar(chamado, "o status mudou para " + chamado.getStatus() + ".");
        return chamados.save(chamado);
    }

    public List<String> acoesPermitidas(Chamado chamado) {
        return fabricaDeAcoes.acoesPermitidas(chamado);
    }

    public Chamado registrarInteracao(String id, String autor, TipoAutor tipoAutor, String mensagem) {
        RegraNegocioException.exigir(tipoAutor != TipoAutor.SISTEMA,
                "Mensagens do sistema são geradas automaticamente.");
        Chamado chamado = buscar(id);
        chamado.registrarInteracao(new Interacao(autor, tipoAutor, mensagem, LocalDateTime.now(relogio)));
        return chamados.save(chamado);
    }

    /**
     * Relacionamento 1:1, registra a avaliação do chamado e o fecha.
     */
    public Avaliacao avaliar(String id, AvaliacaoRequest requisicao) {
        Chamado chamado = buscar(id);
        ConflitoException.seVerdadeiro(chamado.foiAvaliado(), "Este chamado já foi avaliado.");
        Avaliacao avaliacao = new Avaliacao(new Nota(requisicao.nota()), requisicao.comentario(),
                requisicao.problemaResolvido(), LocalDateTime.now(relogio));
        chamado.avaliar(avaliacao);
        chamados.save(chamado);
        return avaliacao;
    }

    public Avaliacao buscarAvaliacao(String id) {
        return buscar(id).getAvaliacao()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação do chamado", id));
    }

    public IndicadoresChamados indicadores() {
        Map<StatusChamado, Long> porStatus = new EnumMap<>(StatusChamado.class);
        Arrays.stream(StatusChamado.values())
                .forEach(status -> porStatus.put(status, chamados.countByStatus(status)));
        long atrasados = chamados.countByStatusInAndPrazoAtendimentoBefore(StatusChamado.ativos(),
                LocalDateTime.now(relogio));
        long total = porStatus.values().stream().mapToLong(Long::longValue).sum();
        return new IndicadoresChamados(porStatus, atrasados, total);
    }
}
