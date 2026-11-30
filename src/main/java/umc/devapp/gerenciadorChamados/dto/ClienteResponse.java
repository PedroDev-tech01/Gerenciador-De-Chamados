package umc.devapp.gerenciadorChamados.dto;

import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;
import umc.devapp.gerenciadorChamados.entity.Cliente;

import java.time.LocalDateTime;

public record ClienteResponse(String id, String nome, String email, String telefone, String documento,
                              String empresa, boolean vip, CanalNotificacao canalPreferido, boolean ativo,
                              LocalDateTime dataCadastro) {

    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNome(), cliente.getEmail().endereco(),
                cliente.getTelefone().numero(), cliente.getDocumento().numero(), cliente.getEmpresa(),
                cliente.isVip(), cliente.getCanalPreferido(), cliente.isAtivo(), cliente.getDataCadastro());
    }
}
