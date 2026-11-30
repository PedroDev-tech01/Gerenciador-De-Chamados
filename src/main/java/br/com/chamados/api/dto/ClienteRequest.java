package br.com.chamados.api.dto;

import br.com.chamados.dominio.modelo.DadosCliente;
import br.com.chamados.dominio.valor.Documento;
import br.com.chamados.dominio.valor.Telefone;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Email String email,
        @NotBlank String telefone,
        @NotBlank String documento,
        @Size(max = 120) String empresa,
        boolean vip) {

    public DadosCliente paraDados() {
        return new DadosCliente(nome, new br.com.chamados.dominio.valor.Email(email), new Telefone(telefone),
                new Documento(documento), empresa, vip);
    }
}
