package br.com.chamados.api;

import br.com.chamados.Fixtures;
import br.com.chamados.aplicacao.AtribuicaoService;
import br.com.chamados.aplicacao.ChamadoService;
import br.com.chamados.aplicacao.RecursoNaoEncontradoException;
import br.com.chamados.dominio.excecao.TransicaoStatusInvalidaException;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.DadosAbertura;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.modelo.TipoAutor;
import br.com.chamados.infraestrutura.seguranca.SegurancaConfig;
import br.com.chamados.infraestrutura.seguranca.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
        mvc.perform(get("/api/chamados/abc"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST cria o chamado: 201 + cabeçalho Location + corpo")
    void abrir() throws Exception {
        Chamado chamado = Fixtures.chamadoDeManutencao();
        when(chamados.abrir(eq("cliente-1"), any(DadosAbertura.class))).thenReturn(chamado);

        mvc.perform(post("/api/chamados").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NOVO_CHAMADO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/chamados/" + chamado.getId())))
                .andExpect(jsonPath("$.protocolo").value(chamado.getProtocolo().valor()))
                .andExpect(jsonPath("$.status").value("ABERTO"))
                .andExpect(jsonPath("$.atrasado").value(false));
    }

    @Test
    @DisplayName("corpo inválido responde 400 com os campos com erro")
    void corpoInvalido() throws Exception {
        mvc.perform(post("/api/chamados").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\": \"cliente-1\", \"titulo\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.campos.titulo").exists())
                .andExpect(jsonPath("$.campos.tipo").exists());
    }

    @Test
    @DisplayName("transição de status proibida responde 422")
    void transicaoInvalida() throws Exception {
        when(chamados.alterarStatus(eq("abc"), eq(StatusChamado.RESOLVIDO), any(), any()))
                .thenThrow(new TransicaoStatusInvalidaException(StatusChamado.ABERTO, StatusChamado.RESOLVIDO));

        mvc.perform(patch("/api/chamados/abc/status").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"RESOLVIDO\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Regra de negócio violada"));
    }

    @Test
    @DisplayName("chamado inexistente responde 404")
    void naoEncontrado() throws Exception {
        when(chamados.buscar("nao-existe")).thenThrow(new RecursoNaoEncontradoException("Chamado", "nao-existe"));

        mvc.perform(get("/api/chamados/nao-existe").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("o autor da interação vem do token, não do corpo da requisição")
    void autorVemDoToken() throws Exception {
        Chamado chamado = Fixtures.chamadoDeManutencao();
        when(chamados.registrarInteracao("abc", "ana", TipoAutor.CLIENTE, "Pode vir à tarde?")).thenReturn(chamado);

        mvc.perform(post("/api/chamados/abc/interacoes").with(jwt().jwt(token -> token.subject("ana")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipoAutor\": \"CLIENTE\", \"mensagem\": \"Pode vir à tarde?\"}"))
                .andExpect(status().isCreated());

        verify(chamados).registrarInteracao("abc", "ana", TipoAutor.CLIENTE, "Pode vir à tarde?");
    }
}
