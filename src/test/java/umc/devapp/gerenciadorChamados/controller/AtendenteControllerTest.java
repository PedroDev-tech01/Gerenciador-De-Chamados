package umc.devapp.gerenciadorChamados.controller;

import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.service.AtendenteService;
import umc.devapp.gerenciadorChamados.service.ChamadoService;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
import umc.devapp.gerenciadorChamados.security.SegurancaConfig;
import umc.devapp.gerenciadorChamados.security.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AtendenteController.class)
@Import({SegurancaConfig.class, RelogioDeTeste.class})
@DisplayName("Autorização por perfil")
class AtendenteControllerTest {

    private static final String NOVO_ATENDENTE = """
            {"nome": "João Técnico", "email": "joao@suporte.com", "matricula": "T001", "especialidade": "MANUTENCAO"}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AtendenteService atendentes;
    @MockitoBean
    private ChamadoService chamados;
    @MockitoBean
    private UsuarioRepository usuarios;

    @Test
    @DisplayName("perfil ATENDENTE não pode cadastrar atendentes (403)")
    void atendenteNaoCadastra() throws Exception {
        // Act + Assert
        mvc.perform(post("/api/atendentes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ATENDENTE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NOVO_ATENDENTE))
                .andExpect(status().isForbidden());

        // Assert
        verifyNoInteractions(atendentes);
    }

    @Test
    @DisplayName("perfil ADMIN cadastra atendentes (201)")
    void adminCadastra() throws Exception {
        // Arrange
        when(atendentes.cadastrar(eq("João Técnico"), any(Email.class), eq("T001"), eq(TipoChamado.MANUTENCAO)))
                .thenReturn(Fixtures.tecnico());

        // Act + Assert
        mvc.perform(post("/api/atendentes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NOVO_ATENDENTE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matricula").value("T001"));
    }
}
