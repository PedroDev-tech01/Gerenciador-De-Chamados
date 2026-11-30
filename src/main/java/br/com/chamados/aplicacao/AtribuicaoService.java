package br.com.chamados.aplicacao;

import br.com.chamados.dominio.atribuicao.EstrategiaAtribuicao;
import br.com.chamados.dominio.excecao.RegraNegocioException;
import br.com.chamados.dominio.modelo.Atendente;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.infraestrutura.persistencia.ChamadoRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Atribui um atendente ao chamado: o informado na requisição ou, se nenhum for informado,
 * o escolhido pela {@link EstrategiaAtribuicao} configurada (DIP: depende da abstração).
 */
@Service
public class AtribuicaoService {

    private final ChamadoService chamados;
    private final AtendenteService atendentes;
    private final EstrategiaAtribuicao estrategia;
    private final ChamadoRepository repositorio;
    private final Clock relogio;

    public AtribuicaoService(ChamadoService chamados, AtendenteService atendentes, EstrategiaAtribuicao estrategia,
                             ChamadoRepository repositorio, Clock relogio) {
        this.chamados = chamados;
        this.atendentes = atendentes;
        this.estrategia = estrategia;
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    public Chamado atribuir(String chamadoId, Optional<String> atendenteId) {
        Chamado chamado = chamados.buscar(chamadoId);
        Atendente atendente = atendenteId
                .map(atendentes::buscar)
                .orElseGet(() -> escolherAutomaticamente(chamado));
        chamado.atribuirA(atendente, LocalDateTime.now(relogio));
        return repositorio.save(chamado);
    }

    private Atendente escolherAutomaticamente(Chamado chamado) {
        return estrategia.escolher(chamado.getTipo(), atendentes.cargasAtivas())
                .orElseThrow(() -> new RegraNegocioException(
                        "Nenhum atendente ativo disponível para chamados de " + chamado.getTipo() + "."));
    }
}
