package umc.devapp.gerenciadorChamados.strategy;

import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Estratégia concreta: entre os atendentes aptos para o tipo do chamado,
 * escolhe o que tem menos chamados ativos.
 */
public class AtribuicaoPorMenorCarga implements EstrategiaAtribuicao {

    @Override
    public Optional<Atendente> escolher(TipoChamado tipo, List<CargaAtendente> candidatos) {  // Padrão Strategy: escolhe quem tem menos chamados
        return candidatos.stream()
                .filter(carga -> carga.atendente().podeAtender(tipo))
                .min(Comparator.comparingLong(CargaAtendente::chamadosAtivos))
                .map(CargaAtendente::atendente);
    }
}
