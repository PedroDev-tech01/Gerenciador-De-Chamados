package umc.devapp.gerenciadorChamados.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(@NotBlank @Size(max = 60) String login, @NotBlank @Size(max = 120) String senha) {

    @Override
    public String toString() {
        return "LoginRequest[login=" + login + ", senha=***]";
    }
}
