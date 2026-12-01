package umc.devapp.gerenciadorChamados.controller;

import umc.devapp.gerenciadorChamados.dto.LoginRequest;
import umc.devapp.gerenciadorChamados.dto.TokenResponse;
import umc.devapp.gerenciadorChamados.security.EmissorDeToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Login e emissão do token JWT")
public class AutenticacaoController {

    private final AuthenticationManager autenticador;
    private final EmissorDeToken emissor;

    public AutenticacaoController(AuthenticationManager autenticador, EmissorDeToken emissor) {
        this.autenticador = autenticador;
        this.emissor = emissor;
    }

    @PostMapping("/token")
    @SecurityRequirements
    @Operation(summary = "Gera um token JWT a partir de login e senha")
    public TokenResponse emitirToken(@Valid @RequestBody LoginRequest requisicao) {  // Segurança: login gera o token JWT
        Authentication autenticacao = autenticador.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(requisicao.login(), requisicao.senha()));
        return TokenResponse.de(emissor.emitir(autenticacao));
    }
}
