package br.com.chamados.api.dto;

import br.com.chamados.dominio.modelo.Categoria;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.Prioridade;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.modelo.TipoChamado;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ChamadoResponse(String id, String protocolo, String titulo, String descricao, TipoChamado tipo,
                              Categoria categoria, Prioridade prioridade, StatusChamado status, String clienteId,
                              String atendenteId, String localAtendimento, BigDecimal valorEstimado,
                              LocalDateTime dataAbertura, LocalDateTime prazoAtendimento,
                              LocalDateTime dataAtualizacao, LocalDateTime dataFechamento, boolean atrasado,
                              int quantidadeInteracoes) {

    public static ChamadoResponse de(Chamado chamado, LocalDateTime agora) {
        return new ChamadoResponse(chamado.getId(), chamado.getProtocolo().valor(), chamado.getTitulo(),
                chamado.getDescricao(), chamado.getTipo(), chamado.getCategoria(), chamado.getPrioridade(),
                chamado.getStatus(), chamado.getClienteId(), chamado.getAtendenteId(),
                chamado.getLocalAtendimento(), chamado.getValorEstimado(), chamado.getDataAbertura(),
                chamado.getPrazoAtendimento(), chamado.getDataAtualizacao(), chamado.getDataFechamento(),
                chamado.atrasado(agora), chamado.getInteracoes().quantidade());
    }
}
