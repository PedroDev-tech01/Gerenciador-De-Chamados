package umc.devapp.gerenciadorChamados.security;

public record TokenEmitido(String token, long expiraEmSegundos) {
}
