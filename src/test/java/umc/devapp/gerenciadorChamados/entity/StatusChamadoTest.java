package umc.devapp.gerenciadorChamados.entity;

import umc.devapp.gerenciadorChamados.exception.TransicaoStatusInvalidaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("State: fluxo de status do chamado")
class StatusChamadoTest {

    @Test
    @DisplayName("fluxo feliz: ABERTO → EM_ATENDIMENTO → RESOLVIDO → FECHADO")
    void fluxoFeliz() {
        // Act
        StatusChamado status = StatusChamado.ABERTO
                .irPara(StatusChamado.EM_ATENDIMENTO)
                .irPara(StatusChamado.RESOLVIDO)
                .irPara(StatusChamado.FECHADO);

        // Assert
        assertEquals(StatusChamado.FECHADO, status);
    }

    @Test
    @DisplayName("não pode pular de ABERTO direto para RESOLVIDO")
    void naoPulaEtapas() {
        // Act + Assert
        assertThrows(TransicaoStatusInvalidaException.class,
                () -> StatusChamado.ABERTO.irPara(StatusChamado.RESOLVIDO));
    }

    @Test
    @DisplayName("chamado resolvido pode ser reaberto")
    void reabertura() {
        // Act + Assert
        assertTrue(StatusChamado.RESOLVIDO.podeIrPara(StatusChamado.EM_ATENDIMENTO));
    }

    @Test
    @DisplayName("FECHADO e CANCELADO são finais")
    void statusFinais() {
        // Act + Assert
        assertTrue(StatusChamado.FECHADO.finalizado());
        assertTrue(StatusChamado.CANCELADO.finalizado());
        assertFalse(StatusChamado.RESOLVIDO.finalizado());
        assertThrows(TransicaoStatusInvalidaException.class,
                () -> StatusChamado.CANCELADO.irPara(StatusChamado.ABERTO));
    }

    @Test
    @DisplayName("status ativos contam como carga do atendente")
    void ativos() {
        // Act + Assert
        assertTrue(StatusChamado.ativos().contains(StatusChamado.AGUARDANDO_CLIENTE));
        assertFalse(StatusChamado.ativos().contains(StatusChamado.RESOLVIDO));
    }
}
