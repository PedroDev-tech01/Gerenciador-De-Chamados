package br.com.chamados.infraestrutura.seguranca;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Objects;

/**
 * Usuário que acessa a API. A senha é guardada apenas como hash BCrypt.
 */
@Document("usuarios")
public class Usuario {

    @Id
    private String id;
    @Indexed(unique = true)
    private String login;
    private String senhaHash;
    private Perfil perfil;
    private boolean ativo;

    protected Usuario() {
        // usado pelo Spring Data
    }

    public Usuario(String login, String senhaHash, Perfil perfil) {
        this.login = Objects.requireNonNull(login, "login");
        this.senhaHash = Objects.requireNonNull(senhaHash, "senhaHash");
        this.perfil = Objects.requireNonNull(perfil, "perfil");
        this.ativo = true;
    }

    public UserDetails paraUserDetails() {
        return User.withUsername(login)
                .password(senhaHash)
                .roles(perfil.name())
                .disabled(!ativo)
                .build();
    }
}
