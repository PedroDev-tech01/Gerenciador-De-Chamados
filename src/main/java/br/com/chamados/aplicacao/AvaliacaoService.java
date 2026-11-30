package br.com.chamados.aplicacao;

import br.com.chamados.dominio.modelo.Avaliacao;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.valor.Nota;
import br.com.chamados.infraestrutura.persistencia.AvaliacaoRepository;
import br.com.chamados.infraestrutura.persistencia.ChamadoRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Relacionamento 1:1: cada chamado RESOLVIDO recebe no máximo uma avaliação,
 * e avaliar fecha o chamado.
 */
@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacoes;
    private final ChamadoService chamadoService;
    private final ChamadoRepository chamados;
    private final Clock relogio;

    public AvaliacaoService(AvaliacaoRepository avaliacoes, ChamadoService chamadoService,
                            ChamadoRepository chamados, Clock relogio) {
        this.avaliacoes = avaliacoes;
        this.chamadoService = chamadoService;
        this.chamados = chamados;
        this.relogio = relogio;
    }

    public Avaliacao avaliar(String chamadoId, Nota nota, String comentario, boolean problemaResolvido) {
        Chamado chamado = chamadoService.buscar(chamadoId);
        ConflitoException.seVerdadeiro(avaliacoes.existsByChamadoId(chamadoId), "Este chamado já foi avaliado.");
        chamado.exigirAvaliavel();
        LocalDateTime agora = LocalDateTime.now(relogio);
        Avaliacao avaliacao = avaliacoes.save(new Avaliacao(chamadoId, nota, comentario, problemaResolvido, agora));
        chamado.alterarStatus(StatusChamado.FECHADO, agora);
        chamados.save(chamado);
        return avaliacao;
    }

    public Avaliacao buscarDoChamado(String chamadoId) {
        chamadoService.buscar(chamadoId);
        return avaliacoes.findByChamadoId(chamadoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação do chamado", chamadoId));
    }
}
