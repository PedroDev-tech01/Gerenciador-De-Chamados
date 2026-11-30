package umc.devapp.gerenciadorChamados.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.dto.AbrirChamadoRequest;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoAutor;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.exception.TransicaoStatusInvalidaException;
import umc.devapp.gerenciadorChamados.security.SegurancaConfig;
import umc.devapp.gerenciadorChamados.security.UsuarioRepository;
import umc.devapp.gerenciadorChamados.service.AtribuicaoService;
import umc.devapp.gerenciadorChamados.service.ChamadoService;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChamadoController.class)
@Import({SegurancaConfig.class, RelogioDeTeste.class})
@DisplayName("API REST de chamados")
class ChamadoControllerTest {

    private static final String NOVO_CHAMADO = """
            {
              "clienteId": "cliente-1",
              "titulo": "Impressora não liga",
              "descricao": "A impressora do financeiro não liga desde ontem.",
              "tipo": "MANUTENCAO",
              "categoria": "HARDWARE",
              "prioridade": "MEDIA"
            }
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ChamadoService chamados;
    @MockitoBean
    private AtribuicaoService atribuicao;
    @MockitoBean
    private UsuarioRepository usuarios;

    @Test
    @DisplayName("sem token JWT responde 401")
    void semToken() throws Exception {
        // Act + Assert
        mvc.perform(get("/api/chamados/abc"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST cria o chamado: 201 + Location + corpo com cliente e ações permitidas")
    void abrir() throws Exception {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();
        when(chamados.abrir(any(AbrirChamadoRequest.class))).thenReturn(chamado);
        when(chamados.acoesPermitidas(chamado)).thenReturn(List.of("cancelar"));

        // Act + Assert
        mvc.perform(post("/api/chamados").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NOVO_CHAMADO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/chamados/" + chamado.getId())))
                .andExpect(jsonPath("$.protocolo").value(chamado.getProtocolo().valor()))
                .andExpect(jsonPath("$.clienteNome").value("Maria Souza"))
                .andExpect(jsonPath("$.status").value("ABERTO"))
                .andExpect(jsonPath("$.acoesPermitidas[0]").value("cancelar"));
    }

    @Test
    @DisplayName("corpo inválido responde 400 com os campos com erro")
    void corpoInvalido() throws Exception {
        // Act + Assert
        mvc.perform(post("/api/chamados").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\": \"cliente-1\", \"titulo\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.campos.titulo").exists())
                .andExpect(jsonPath("$.campos.tipo").exists());
    }

    @Test
    @DisplayName("ação (Command) fora do fluxo responde 422")
    void acaoForaDoFluxo() throws Exception {
        // Arrange
        when(chamados.executarAcao(eq("abc"), eq("resolver"), any(), any()))
                .thenThrow(new TransicaoStatusInvalidaException(StatusChamado.ABERTO, StatusChamado.RESOLVIDO));

        // Act + Assert
        mvc.perform(post("/api/chamados/abc/acoes/resolver").with(jwt()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Regra de negócio violada"));
    }

    @Test
    @DisplayName("ação inexistente responde 404")
    void acaoInexistente() throws Exception {
        // Arrange
        when(chamados.executarAcao(eq("abc"), eq("explodir"), any(), any()))
                .thenThrow(new RecursoNaoEncontradoException("Ação", "explodir"));

        // Act + Assert
        mvc.perform(post("/api/chamados/abc/acoes/explodir").with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("chamado inexistente responde 404")
    void naoEncontrado() throws Exception {
        // Arrange
        when(chamados.buscar("nao-existe")).thenThrow(new RecursoNaoEncontradoException("Chamado", "nao-existe"));

        // Act + Assert
        mvc.perform(get("/api/chamados/nao-existe").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("o autor da interação vem do token, não do corpo")
    void autorVemDoToken() throws Exception {
        // Arrange
        Chamado chamado = Fixtures.chamadoDeManutencao();
        when(chamados.registrarInteracao("abc", "ana", TipoAutor.CLIENTE, "Pode vir à tarde?")).thenReturn(chamado);

        // Act
        mvc.perform(post("/api/chamados/abc/interacoes").with(jwt().jwt(token -> token.subject("ana")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipoAutor\": \"CLIENTE\", \"mensagem\": \"Pode vir à tarde?\"}"))
                .andExpect(status().isCreated());

        // Assert
        verify(chamados).registrarInteracao("abc", "ana", TipoAutor.CLIENTE, "Pode vir à tarde?");
    }
}
