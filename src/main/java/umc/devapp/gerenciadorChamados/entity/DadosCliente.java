package umc.devapp.gerenciadorChamados.entity;

import umc.devapp.gerenciadorChamados.entity.valor.Documento;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
import umc.devapp.gerenciadorChamados.entity.valor.Telefone;

/**
 * Dados informados para cadastrar ou atualizar um cliente.
 */
public record DadosCliente(String nome, Email email, Telefone telefone, Documento documento,
                           String empresa, boolean vip, CanalNotificacao canalPreferido) {
}
