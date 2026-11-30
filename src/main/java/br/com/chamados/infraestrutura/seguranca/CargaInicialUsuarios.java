package br.com.chamados.infraestrutura.seguranca;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cria os usuários iniciais (admin e atendente de demonstração) na primeira execução.
 * As senhas vêm de variáveis de ambiente (ADMIN_SENHA, ATENDENTE_SENHA).
 */
@Component
public class CargaInicialUsuarios implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(CargaInicialUsuarios.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificadorSenha;
    private final PropriedadesSeguranca propriedades;

    public CargaInicialUsuarios(UsuarioRepository usuarios, PasswordEncoder codificadorSenha,
                                PropriedadesSeguranca propriedades) {
        this.usuarios = usuarios;
        this.codificadorSenha = codificadorSenha;
        this.propriedades = propriedades;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        criarSeNaoExistir(propriedades.admin(), Perfil.ADMIN);
        criarSeNaoExistir(propriedades.atendenteDemo(), Perfil.ATENDENTE);
    }

    private void criarSeNaoExistir(PropriedadesSeguranca.Credencial credencial, Perfil perfil) {
        if (usuarios.existsByLogin(credencial.login())) {
            return;
        }
        usuarios.save(new Usuario(credencial.login(), codificadorSenha.encode(credencial.senha()), perfil));
        LOG.info("Usuário inicial '{}' criado com perfil {}.", credencial.login(), perfil);
    }
}
