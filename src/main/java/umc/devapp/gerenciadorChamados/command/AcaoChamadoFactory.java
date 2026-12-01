package umc.devapp.gerenciadorChamados.command;

import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Padrão Factory Method usado junto com o Command: o controller só conhece a interface
 * {@link ICommand}; quem decide qual classe instanciar a partir do nome da ação é esta fábrica.
 *
 * <p>Na aula o vínculo foi feito por Reflection ({@code Class.forName(...)}); aqui usamos um registro
 * nome → construtor, que tem o mesmo efeito (incluir uma ação = registrar uma linha) e é verificado pelo compilador.
 */
public class AcaoChamadoFactory {

    private final Map<String, Supplier<ICommand>> acoes = new LinkedHashMap<>();

    public AcaoChamadoFactory() {
        acoes.put("iniciar-atendimento", IniciarAtendimentoAction::new);
        acoes.put("aguardar-cliente", AguardarClienteAction::new);
        acoes.put("resolver", ResolverChamadoAction::new);
        acoes.put("reabrir", ReabrirChamadoAction::new);
        acoes.put("fechar", FecharChamadoAction::new);
        acoes.put("cancelar", CancelarChamadoAction::new);
    }

    public ICommand criar(String nomeDaAcao) {  // Padrão Factory: cria a ação pelo nome
        return Optional.ofNullable(acoes.get(nomeDaAcao))
                .map(Supplier::get)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ação", nomeDaAcao));
    }

    /**
     * Nomes das ações que podem ser executadas no estado atual do chamado (usado pela tela).
     */
    public List<String> acoesPermitidas(Chamado chamado) {
        return acoes.entrySet().stream()
                .filter(acao -> acao.getValue().get().podeExecutar(chamado))
                .map(Map.Entry::getKey)
                .toList();
    }
}
