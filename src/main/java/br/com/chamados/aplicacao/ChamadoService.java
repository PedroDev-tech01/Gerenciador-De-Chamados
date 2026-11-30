package br.com.chamados.aplicacao;

import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.ChamadoFactory;
import br.com.chamados.dominio.modelo.Cliente;
import br.com.chamados.dominio.modelo.DadosAbertura;
import br.com.chamados.dominio.modelo.FiltroChamado;
import br.com.chamados.dominio.modelo.Interacao;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.modelo.TipoAutor;
import br.com.chamados.infraestrutura.persistencia.ChamadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

/**
 * Casos de uso do chamado: abrir, consultar, mudar status e registrar interações.
 * A atribuição de atendente fica em {@link AtribuicaoService} e a avaliação em {@link AvaliacaoService} (SRP).
 */
@Service
public class ChamadoService {

    private final ChamadoRepository chamados;
    private final ClienteService clientes;
    private final ChamadoFactory fabrica;
    private final Clock relogio;

    public ChamadoService(ChamadoRepository chamados, ClienteService clientes, ChamadoFactory fabrica, Clock relogio) {
        this.chamados = chamados;
        this.clientes = clientes;
        this.fabrica = fabrica;
        this.relogio = relogio;
    }

    public Chamado abrir(String clienteId, DadosAbertura dados) {
        Cliente cliente = clientes.buscar(clienteId);
        Chamado chamado = fabrica.abrir(dados, cliente);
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
        return chamados.findByClienteId(clienteId, paginacao);
    }

    public Page<Chamado> listarDoAtendente(String atendenteId, Pageable paginacao) {
        return chamados.findByAtendenteId(atendenteId, paginacao);
    }

    public Chamado alterarStatus(String id, StatusChamado novoStatus, String observacao, String autor) {
        Chamado chamado = buscar(id);
        LocalDateTime agora = LocalDateTime.now(relogio);
        registrarObservacao(chamado, observacao, autor, agora);
        chamado.alterarStatus(novoStatus, agora);
        return chamados.save(chamado);
    }

    public Chamado registrarInteracao(String id, String autor, TipoAutor tipoAutor, String mensagem) {
        Chamado chamado = buscar(id);
        chamado.registrarInteracao(new Interacao(autor, tipoAutor, mensagem, LocalDateTime.now(relogio)));
        return chamados.save(chamado);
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

    private void registrarObservacao(Chamado chamado, String observacao, String autor, LocalDateTime agora) {
        if (observacao == null || observacao.isBlank()) {
            return;
        }
        chamado.registrarInteracao(new Interacao(autor, TipoAutor.ATENDENTE, observacao, agora));
    }
}
