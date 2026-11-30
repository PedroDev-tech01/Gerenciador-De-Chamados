package umc.devapp.gerenciadorChamados.strategy;

import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;

import java.util.List;
import java.util.Optional;

/**
 * Padrão Strategy: define COMO escolher o atendente de um chamado.
 * Novas regras (rodízio, por região, por habilidade...) entram como novas implementações.
 */
public interface EstrategiaAtribuicao {

    Optional<Atendente> escolher(TipoChamado tipo, List<CargaAtendente> candidatos);
}
