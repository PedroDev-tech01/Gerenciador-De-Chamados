package br.com.chamados.infraestrutura.config;

import br.com.chamados.aplicacao.AtendenteService;
import br.com.chamados.aplicacao.AtribuicaoService;
import br.com.chamados.aplicacao.AvaliacaoService;
import br.com.chamados.aplicacao.ChamadoService;
import br.com.chamados.aplicacao.ClienteService;
import br.com.chamados.dominio.modelo.Categoria;
import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.Cliente;
import br.com.chamados.dominio.modelo.DadosAbertura;
import br.com.chamados.dominio.modelo.DadosCliente;
import br.com.chamados.dominio.modelo.Prioridade;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.modelo.TipoAutor;
import br.com.chamados.dominio.modelo.TipoChamado;
import br.com.chamados.dominio.valor.Documento;
import br.com.chamados.dominio.valor.Email;
import br.com.chamados.dominio.valor.Nota;
import br.com.chamados.dominio.valor.Telefone;
import br.com.chamados.infraestrutura.persistencia.ClienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Preenche o sistema com dados de exemplo na primeira execução (banco vazio),
 * para a apresentação já começar com chamados em vários status.
 * Desligue com a variável de ambiente DADOS_DEMO=false.
 *
 * <p>Os dados passam pelos mesmos serviços da API, então todas as regras
 * (SLA, State, Strategy, relacionamentos) são aplicadas.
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
    private final AvaliacaoService avaliacoes;

    public DadosDemonstracao(ClienteRepository clienteRepository, ClienteService clientes,
                             AtendenteService atendentes, ChamadoService chamados,
                             AtribuicaoService atribuicao, AvaliacaoService avaliacoes) {
        this.clienteRepository = clienteRepository;
        this.clientes = clientes;
        this.atendentes = atendentes;
        this.chamados = chamados;
        this.atribuicao = atribuicao;
        this.avaliacoes = avaliacoes;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        if (clienteRepository.count() > 0) {
            return;
        }
        Cliente maria = cliente("Maria Souza", "maria.souza@email.com", "11987654321", "529.982.247-25", null, false);
        Cliente mercado = cliente("Mercado Bom Preço", "contato@bompreco.com.br", "1147421000",
                "11.222.333/0001-81", "Mercado Bom Preço Ltda", true);
        Cliente carlos = cliente("Carlos Lima", "carlos.lima@email.com", "11912345678", "123.456.789-09", null, false);

        atendentes.cadastrar("João Técnico", new Email("joao@suporte.com"), "T001", TipoChamado.MANUTENCAO);
        atendentes.cadastrar("Carla Redes", new Email("carla@suporte.com"), "T002", TipoChamado.MANUTENCAO);
        atendentes.cadastrar("Ana Vendas", new Email("ana@vendas.com"), "V001", TipoChamado.VENDAS);

        Chamado caixa = abrir(mercado, "Computador do caixa 2 não liga",
                "O computador do caixa 2 desligou sozinho e não liga mais. Fila grande na loja.",
                TipoChamado.MANUTENCAO, Categoria.HARDWARE, Prioridade.ALTA, "Loja - Caixa 2", null);
        atribuirAutomaticamente(caixa);
        conversar(caixa, "Já estou a caminho com uma fonte reserva.");

        abrir(maria, "Orçamento de 20 notebooks",
                "Quero orçamento de 20 notebooks para a equipe comercial, com entrega em janeiro.",
                TipoChamado.VENDAS, Categoria.ORCAMENTO, Prioridade.MEDIA, null, new BigDecimal("85000.00"));

        Chamado internet = abrir(carlos, "Internet caindo no escritório",
                "A internet cai várias vezes por dia desde segunda-feira.",
                TipoChamado.MANUTENCAO, Categoria.REDE, Prioridade.CRITICA, "Escritório - sala 3", null);
        atribuirAutomaticamente(internet);
        conversar(internet, "Pode me enviar uma foto das luzes do roteador?");
        chamados.alterarStatus(internet.getId(), StatusChamado.AGUARDANDO_CLIENTE, null, ATENDENTE);

        Chamado troca = abrir(mercado, "Troca de impressora com defeito",
                "A impressora fiscal comprada semana passada veio com defeito.",
                TipoChamado.VENDAS, Categoria.TROCA_DEVOLUCAO, Prioridade.BAIXA, null, new BigDecimal("1200.00"));
        atribuirAutomaticamente(troca);
        chamados.alterarStatus(troca.getId(), StatusChamado.RESOLVIDO, "Impressora trocada por uma nova.", ATENDENTE);
        avaliacoes.avaliar(troca.getId(), new Nota(5), "Troca rápida, muito bom!", true);

        Chamado ar = abrir(maria, "Ar-condicionado pingando",
                "O ar-condicionado da recepção está pingando água no chão.",
                TipoChamado.MANUTENCAO, Categoria.PREDIAL, Prioridade.MEDIA, "Recepção", null);
        atribuirAutomaticamente(ar);
        chamados.alterarStatus(ar.getId(), StatusChamado.RESOLVIDO, "Dreno desentupido.", ATENDENTE);

        LOG.info("Dados de demonstração criados: 3 clientes, 3 atendentes e 5 chamados.");
    }

    private Cliente cliente(String nome, String email, String telefone, String documento, String empresa,
                            boolean vip) {
        DadosCliente dados = new DadosCliente(nome, new Email(email), new Telefone(telefone),
                new Documento(documento), empresa, vip);
        return clientes.cadastrar(dados);
    }

    private Chamado abrir(Cliente cliente, String titulo, String descricao, TipoChamado tipo, Categoria categoria,
                          Prioridade prioridade, String local, BigDecimal valor) {
        DadosAbertura dados = new DadosAbertura(titulo, descricao, tipo, categoria, prioridade, local, valor);
        return chamados.abrir(cliente.getId(), dados);
    }

    private void atribuirAutomaticamente(Chamado chamado) {
        atribuicao.atribuir(chamado.getId(), Optional.empty());
    }

    private void conversar(Chamado chamado, String mensagem) {
        chamados.registrarInteracao(chamado.getId(), ATENDENTE, TipoAutor.ATENDENTE, mensagem);
    }
}
