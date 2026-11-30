package br.com.chamados.dominio.modelo;

import br.com.chamados.dominio.valor.Documento;
import br.com.chamados.dominio.valor.Email;
import br.com.chamados.dominio.valor.Telefone;

/**
 * Dados informados para cadastrar ou atualizar um cliente.
 */
public record DadosCliente(String nome, Email email, Telefone telefone, Documento documento,
                           String empresa, boolean vip) {
}
