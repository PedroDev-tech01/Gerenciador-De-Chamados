package umc.devapp.gerenciadorChamados.entity;

import umc.devapp.gerenciadorChamados.exception.TransicaoStatusInvalidaException;

import java.util.EnumSet;
import java.util.Set;

/**
 * Padrão State: cada status sabe para quais status o chamado pode ir.
 * Elimina cadeias de if/switch espalhadas pelo código (Calistenia + OCP).
 *
 * <pre>
 * ABERTO ──► EM_ATENDIMENTO ──► RESOLVIDO ──► FECHADO
 *    │          │    ▲    ▲          │
 *    │          ▼    │    └──────────┘ (reabertura)
 *    │     AGUARDANDO_CLIENTE
 *    └──────────┴──────► CANCELADO
 * </pre>
 */
public enum StatusChamado {

    ABERTO {
        @Override
        protected Set<StatusChamado> proximosPermitidos() {
            return EnumSet.of(EM_ATENDIMENTO, CANCELADO);
        }
    },
    EM_ATENDIMENTO {
        @Override
        protected Set<StatusChamado> proximosPermitidos() {
            return EnumSet.of(AGUARDANDO_CLIENTE, RESOLVIDO, CANCELADO);
        }
    },
    AGUARDANDO_CLIENTE {
        @Override
        protected Set<StatusChamado> proximosPermitidos() {
            return EnumSet.of(EM_ATENDIMENTO, CANCELADO);
        }
    },
    RESOLVIDO {
        @Override
        protected Set<StatusChamado> proximosPermitidos() {
            return EnumSet.of(FECHADO, EM_ATENDIMENTO);
        }
    },
    FECHADO {
        @Override
        protected Set<StatusChamado> proximosPermitidos() {
            return EnumSet.noneOf(StatusChamado.class);
        }
    },
    CANCELADO {
        @Override
        protected Set<StatusChamado> proximosPermitidos() {
            return EnumSet.noneOf(StatusChamado.class);
        }
    };

    protected abstract Set<StatusChamado> proximosPermitidos();

    public boolean podeIrPara(StatusChamado destino) {  // Padrão State: cada status sabe para onde pode ir
        return proximosPermitidos().contains(destino);
    }

    public StatusChamado irPara(StatusChamado destino) {
        if (podeIrPara(destino)) {
            return destino;
        }
        throw new TransicaoStatusInvalidaException(this, destino);
    }

    public boolean finalizado() {
        return proximosPermitidos().isEmpty();
    }

    /**
     * Status que contam como "carga de trabalho" de um atendente.
     */
    public static Set<StatusChamado> ativos() {
        return EnumSet.of(ABERTO, EM_ATENDIMENTO, AGUARDANDO_CLIENTE);
    }
}
