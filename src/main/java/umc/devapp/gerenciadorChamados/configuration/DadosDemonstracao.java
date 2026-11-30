package umc.devapp.gerenciadorChamados.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import umc.devapp.gerenciadorChamados.dto.AbrirChamadoRequest;
import umc.devapp.gerenciadorChamados.dto.AvaliacaoRequest;
import umc.devapp.gerenciadorChamados.entity.CanalNotificacao;
import umc.devapp.gerenciadorChamados.entity.Categoria;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.Cliente;
import umc.devapp.gerenciadorChamados.entity.DadosCliente;
import umc.devapp.gerenciadorChamados.entity.Prioridade;
import umc.devapp.gerenciadorChamados.entity.TipoAutor;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import umc.devapp.gerenciadorChamados.entity.valor.Documento;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
import umc.devapp.gerenciadorChamados.entity.valor.Telefone;
import umc.devapp.gerenciadorChamados.repository.ClienteRepository;
import umc.devapp.gerenciadorChamados.service.AtendenteService;
import umc.devapp.gerenciadorChamados.service.AtribuicaoService;
import umc.devapp.gerenciadorChamados.service.ChamadoService;
import umc.devapp.gerenciadorChamados.service.ClienteService;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Preenche o sistema com dados de exemplo na primeira execução (banco vazio).
 * Os dados passam pelos mesmos Services da API, então todas as regras e padrões são aplicados.
 * Desligue com a variável de ambiente DADOS_DEMO=false.
 */
@Component
@ConditionalOnProperty(name = "app.dados-demonstracao", havingValue = "true")
public class DadosDemonstracao implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DadosDemonstracao.class);
    private static final String ATENDENTE = "atendente";

    private final ClienteRepository clienteRepository;
    private final ClienteService clientes;
    private final AtendenteService atendentes;
    private final ChamadoService chamados;
    private final AtribuicaoService atribuicao;

    public DadosDemonstracao(ClienteRepository clienteRepository, ClienteService clientes,
                             AtendenteService atendentes, ChamadoService chamados, AtribuicaoService atribuicao) {
        this.clienteRepository = clienteRepository;
        this.clientes = clientes;
        this.atendentes = atendentes;
        this.chamados = chamados;
        this.atribuicao = atribuicao;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        if (clienteRepository.count() > 0) {
            return;
        }
        Cliente maria = cliente("Maria Souza", "maria.souza@email.com", "11987654321", "529.982.247-25",
                null, false, CanalNotificacao.WHATSAPP);
        Cliente mercado = cliente("Mercado Bom Preço", "contato@bompreco.com.br", "1147421000",
                "11.222.333/0001-81", "Mercado Bom Preço Ltda", true, CanalNotificacao.EMAIL);
        Cliente carlos = cliente("Carlos Lima", "carlos.lima@email.com", "11912345678", "123.456.789-09",
                null, false, CanalNotificacao.SMS);

        atendentes.cadastrar("João Técnico", new Email("joao@suporte.com"), "T001", TipoChamado.MANUTENCAO);
        atendentes.cadastrar("Carla Redes", new Email("carla@suporte.com"), "T002", TipoChamado.MANUTENCAO);
        atendentes.cadastrar("Ana Vendas", new Email("ana@vendas.com"), "V001", TipoChamado.VENDAS);

        Chamado caixa = abrir(mercado, "Computador do caixa 2 não liga",
                "O computador do caixa 2 desligou sozinho e não liga mais. Fila grande na loja.",
                TipoChamado.MANUTENCAO, Categoria.HARDWARE, Prioridade.ALTA, "Loja - Caixa 2", null);
        atribuirAutomaticamente(caixa);
        chamados.registrarInteracao(caixa.getId(), ATENDENTE, TipoAutor.ATENDENTE,
                "Já estou a caminho com uma fonte reserva.");

        abrir(maria, "Orçamento de 20 notebooks",
                "Quero orçamento de 20 notebooks para a equipe comercial, com entrega em janeiro.",
                TipoChamado.VENDAS, Categoria.ORCAMENTO, Prioridade.MEDIA, null, new BigDecimal("85000.00"));

        Chamado internet = abrir(carlos, "Internet caindo no escritório",
                "A internet cai várias vezes por dia desde segunda-feira.",
                TipoChamado.MANUTENCAO, Categoria.REDE, Prioridade.CRITICA, "Escritório - sala 3", null);
        atribuirAutomaticamente(internet);
        chamados.executarAcao(internet.getId(), "aguardar-cliente", "Pode me enviar uma foto do roteador?", ATENDENTE);

        Chamado troca = abrir(mercado, "Troca de impressora com defeito",
                "A impressora fiscal comprada semana passada veio com defeito.",
                TipoChamado.VENDAS, Categoria.TROCA_DEVOLUCAO, Prioridade.BAIXA, null, new BigDecimal("1200.00"));
        atribuirAutomaticamente(troca);
        chamados.executarAcao(troca.getId(), "resolver", "Impressora trocada por uma nova.", ATENDENTE);
        chamados.avaliar(troca.getId(), new AvaliacaoRequest(5, "Troca rápida, muito bom!", true));

        Chamado ar = abrir(maria, "Ar-condicionado pingando",
                "O ar-condicionado da recepção está pingando água no chão.",
                TipoChamado.MANUTENCAO, Categoria.PREDIAL, Prioridade.MEDIA, "Recepção", null);
        atribuirAutomaticamente(ar);
        chamados.executarAcao(ar.getId(), "resolver", "Dreno desentupido.", ATENDENTE);

        LOG.info("Dados de demonstração criados: 3 clientes, 3 atendentes e 5 chamados.");
    }

    private Cliente cliente(String nome, String email, String telefone, String documento, String empresa,
                            boolean vip, CanalNotificacao canal) {
        return clientes.cadastrar(new DadosCliente(nome, new Email(email), new Telefone(telefone),
                new Documento(documento), empresa, vip, canal));
    }

    private Chamado abrir(Cliente cliente, String titulo, String descricao, TipoChamado tipo, Categoria categoria,
                          Prioridade prioridade, String local, BigDecimal valor) {
        return chamados.abrir(new AbrirChamadoRequest(cliente.getId(), titulo, descricao, tipo, categoria,
                prioridade, local, valor));
    }

    private void atribuirAutomaticamente(Chamado chamado) {
        atribuicao.atribuir(chamado.getId(), Optional.empty());
    }
}
