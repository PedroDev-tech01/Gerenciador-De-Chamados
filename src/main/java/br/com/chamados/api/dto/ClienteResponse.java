package br.com.chamados.api.dto;

import br.com.chamados.dominio.modelo.Cliente;

import java.time.LocalDateTime;

public record ClienteResponse(String id, String nome, String email, String telefone, String documento,
                              String empresa, boolean vip, boolean ativo, LocalDateTime dataCadastro) {

    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNome(), cliente.getEmail().endereco(),
                cliente.getTelefone().numero(), cliente.getDocumento().numero(), cliente.getEmpresa(),
                cliente.isVip(), cliente.isAtivo(), cliente.getDataCadastro());
    }
}
