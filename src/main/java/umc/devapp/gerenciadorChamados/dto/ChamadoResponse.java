package umc.devapp.gerenciadorChamados.dto;

import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.Categoria;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.Prioridade;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO (record) de saída do chamado. {@code acoesPermitidas} lista os comandos que podem ser executados agora.
 */
public record ChamadoResponse(String id, String protocolo, String titulo, String descricao, TipoChamado tipo,
                              Categoria categoria, Prioridade prioridade, StatusChamado status,
                              String clienteId, String clienteNome, String atendenteId, String atendenteNome,
                              String localAtendimento, BigDecimal valorEstimado, LocalDateTime dataAbertura,
                              LocalDateTime prazoAtendimento, LocalDateTime dataAtualizacao,
                              LocalDateTime dataFechamento, boolean atrasado, int quantidadeInteracoes,
                              boolean avaliado, List<String> acoesPermitidas) {

    public static ChamadoResponse de(Chamado chamado, LocalDateTime agora, List<String> acoesPermitidas) {
        return new ChamadoResponse(chamado.getId(), chamado.getProtocolo().valor(), chamado.getTitulo(),
                chamado.getDescricao(), chamado.getTipo(), chamado.getCategoria(), chamado.getPrioridade(),
                chamado.getStatus(), chamado.getCliente().getId(), chamado.getCliente().getNome(),
                chamado.getAtendente().map(Atendente::getId).orElse(null),
                chamado.getAtendente().map(Atendente::getNome).orElse(null),
                chamado.getLocalAtendimento(), chamado.getValorEstimado(), chamado.getDataAbertura(),
                chamado.getPrazoAtendimento(), chamado.getDataAtualizacao(), chamado.getDataFechamento(),
                chamado.atrasado(agora), chamado.getInteracoes().quantidade(), chamado.foiAvaliado(),
                acoesPermitidas);
    }
}
