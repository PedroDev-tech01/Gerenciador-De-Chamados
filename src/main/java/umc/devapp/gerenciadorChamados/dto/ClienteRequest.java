package umc.devapp.gerenciadorChamados.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;
import umc.devapp.gerenciadorChamados.entity.DadosCliente;
import umc.devapp.gerenciadorChamados.entity.valor.Documento;
import umc.devapp.gerenciadorChamados.entity.valor.Telefone;

public record ClienteRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Email String email,
        @NotBlank String telefone,
        @NotBlank String documento,
        @Size(max = 120) String empresa,
        boolean vip,
        CanalNotificacao canalPreferido) {

    public DadosCliente paraDados() {
        return new DadosCliente(nome, new umc.devapp.gerenciadorChamados.entity.valor.Email(email),
                new Telefone(telefone), new Documento(documento), empresa, vip, canalPreferido);
    }
}
