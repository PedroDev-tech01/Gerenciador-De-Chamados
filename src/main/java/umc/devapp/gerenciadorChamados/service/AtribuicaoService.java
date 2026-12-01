package umc.devapp.gerenciadorChamados.service;

import org.springframework.stereotype.Service;
import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.exception.RegraNegocioException;
import umc.devapp.gerenciadorChamados.notificacao.NotificadorDeChamado;
import umc.devapp.gerenciadorChamados.repository.ChamadoRepository;
import umc.devapp.gerenciadorChamados.strategy.EstrategiaAtribuicao;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Atribui um atendente ao chamado: o informado ou, se nenhum for informado,
 * o escolhido pela {@link EstrategiaAtribuicao} (padrão Strategy; DIP: depende da abstração).
 */
@Service
public class AtribuicaoService {

    private final ChamadoService chamados;
    private final AtendenteService atendentes;
    private final EstrategiaAtribuicao estrategia;
    private final NotificadorDeChamado notificador;
    private final ChamadoRepository repositorio;
    private final Clock relogio;

    public AtribuicaoService(ChamadoService chamados, AtendenteService atendentes, EstrategiaAtribuicao estrategia,
                             NotificadorDeChamado notificador, ChamadoRepository repositorio, Clock relogio) {
        this.chamados = chamados;
        this.atendentes = atendentes;
        this.estrategia = estrategia;
        this.notificador = notificador;
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    public Chamado atribuir(String chamadoId, Optional<String> atendenteId) {
        Chamado chamado = chamados.buscar(chamadoId);
        Atendente atendente = atendenteId
                .map(atendentes::buscar)
                .orElseGet(() -> escolherAutomaticamente(chamado));
        chamado.atribuirA(atendente, LocalDateTime.now(relogio));
        notificador.notificar(chamado, atendente.getNome() + " vai cuidar do seu chamado.");
        return repositorio.save(chamado);
    }

    private Atendente escolherAutomaticamente(Chamado chamado) {
        return estrategia.escolher(chamado.getTipo(), atendentes.cargasAtivas())  // Padrão Strategy: chamada aqui
                .orElseThrow(() -> new RegraNegocioException(
                        "Nenhum atendente ativo disponível para chamados de " + chamado.getTipo() + "."));
    }
}
