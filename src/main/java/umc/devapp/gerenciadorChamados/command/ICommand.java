package umc.devapp.gerenciadorChamados.command;

import umc.devapp.gerenciadorChamados.entity.Chamado;

/**
 * Padrão <b>Command</b> (Aula07): cada ação que o atendente pode executar sobre um chamado
 * vira uma classe que implementa este contrato, em vez de uma cadeia de if/else no controller.
 */
public interface ICommand {

    void executar(Chamado chamado, DadosAcao dados);

    boolean podeExecutar(Chamado chamado);
}
