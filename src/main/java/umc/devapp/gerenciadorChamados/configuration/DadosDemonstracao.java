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
        Cliente padaria = cliente("Padaria Pão Quente", "gerencia@paoquente.com.br", "1147485522",
                "99.351.819/0001-60", "Pão Quente Panificadora Ltda", false, CanalNotificacao.EMAIL);
        Cliente clinica = cliente("Clínica Sorriso", "recepcao@clinicasorriso.com.br", "1146913300",
                "09.378.657/0001-61", "Clínica Odontológica Sorriso Ltda", true, CanalNotificacao.WHATSAPP);
        Cliente escola = cliente("Escola Novo Saber", "secretaria@novosaber.edu.br", "1147527788",
                "97.543.231/0001-83", "Colégio Novo Saber Ltda", false, CanalNotificacao.EMAIL);
        Cliente autoPecas = cliente("Auto Peças Suzano", "compras@autopecassuzano.com.br", "1147441290",
                "94.875.749/0001-26", "Auto Peças Suzano Ltda", true, CanalNotificacao.WHATSAPP);
        Cliente fernanda = cliente("Fernanda Alves", "fernanda.alves@email.com", "11976543210", "526.018.159-06",
                null, false, CanalNotificacao.WHATSAPP);
        Cliente roberto = cliente("Roberto Dias", "roberto.dias@email.com", "11965432109", "083.016.613-05",
                null, false, CanalNotificacao.SMS);
        Cliente juliana = cliente("Juliana Costa", "juliana.costa@email.com", "11954321098", "186.091.390-34",
                null, false, CanalNotificacao.EMAIL);

        atendentes.cadastrar("João Técnico", new Email("joao@suporte.com"), "T001", TipoChamado.MANUTENCAO);
        atendentes.cadastrar("Carla Redes", new Email("carla@suporte.com"), "T002", TipoChamado.MANUTENCAO);
        atendentes.cadastrar("Bruno Oliveira", new Email("bruno@suporte.com"), "T003", TipoChamado.MANUTENCAO);
        atendentes.cadastrar("Paula Sistemas", new Email("paula@suporte.com"), "T004", TipoChamado.MANUTENCAO);
        atendentes.cadastrar("Ana Vendas", new Email("ana@vendas.com"), "V001", TipoChamado.VENDAS);
        atendentes.cadastrar("Diego Ramos", new Email("diego@vendas.com"), "V002", TipoChamado.VENDAS);
        atendentes.cadastrar("Larissa Mendes", new Email("larissa@vendas.com"), "V003", TipoChamado.VENDAS);

        // Abertos, ainda sem atendente
        abrir(maria, "Orçamento de 20 notebooks",
                "Quero orçamento de 20 notebooks para a equipe comercial, com entrega em janeiro.",
                TipoChamado.VENDAS, Categoria.ORCAMENTO, Prioridade.MEDIA, null, new BigDecimal("85000.00"));
        abrir(escola, "Projetor da sala 12 sem imagem",
                "O projetor liga, mas não aparece imagem. Já trocamos o cabo HDMI.",
                TipoChamado.MANUTENCAO, Categoria.HARDWARE, Prioridade.MEDIA, "Sala 12", null);
        abrir(juliana, "Dúvida sobre garantia estendida",
                "Comprei um monitor mês passado e quero saber se ainda dá para contratar garantia estendida.",
                TipoChamado.VENDAS, Categoria.POS_VENDA, Prioridade.BAIXA, null, new BigDecimal("350.00"));
        abrir(clinica, "Sistema de agenda travando",
                "O sistema de agendamento trava toda vez que abrimos a agenda da semana.",
                TipoChamado.MANUTENCAO, Categoria.SOFTWARE, Prioridade.ALTA, "Recepção", null);
        abrir(autoPecas, "Orçamento de leitor de código de barras",
                "Precisamos de 6 leitores de código de barras sem fio para o estoque.",
                TipoChamado.VENDAS, Categoria.ORCAMENTO, Prioridade.MEDIA, null, new BigDecimal("4800.00"));

        // Em atendimento
        Chamado caixa = abrir(mercado, "Computador do caixa 2 não liga",
                "O computador do caixa 2 desligou sozinho e não liga mais. Fila grande na loja.",
                TipoChamado.MANUTENCAO, Categoria.HARDWARE, Prioridade.ALTA, "Loja - Caixa 2", null);
        atribuirAutomaticamente(caixa);
        chamados.registrarInteracao(caixa.getId(), ATENDENTE, TipoAutor.ATENDENTE,
                "Já estou a caminho com uma fonte reserva.");

        Chamado wifi = abrir(padaria, "Wi-Fi dos clientes fora do ar",
                "A rede Wi-Fi aberta para os clientes parou de funcionar hoje de manhã.",
                TipoChamado.MANUTENCAO, Categoria.REDE, Prioridade.MEDIA, "Salão", null);
        atribuirAutomaticamente(wifi);

        Chamado servidor = abrir(clinica, "Backup do servidor falhando",
                "O backup noturno do servidor está dando erro há três dias.",
                TipoChamado.MANUTENCAO, Categoria.SOFTWARE, Prioridade.CRITICA, "Sala do servidor", null);
        atribuirAutomaticamente(servidor);
        chamados.registrarInteracao(servidor.getId(), "Clínica Sorriso", TipoAutor.CLIENTE,
                "Os prontuários estão nesse servidor, é urgente.");
        chamados.registrarInteracao(servidor.getId(), ATENDENTE, TipoAutor.ATENDENTE,
                "O disco de backup está cheio. Vou liberar espaço e rodar de novo hoje.");

        Chamado frota = abrir(autoPecas, "Negociação de 15 computadores",
                "Queremos trocar os computadores do balcão. Aceitamos os antigos como parte do pagamento?",
                TipoChamado.VENDAS, Categoria.NEGOCIACAO, Prioridade.ALTA, null, new BigDecimal("52000.00"));
        atribuirAutomaticamente(frota);
        chamados.registrarInteracao(frota.getId(), ATENDENTE, TipoAutor.ATENDENTE,
                "Mandei a proposta com desconto de 8% na troca dos usados.");

        Chamado lampadas = abrir(escola, "Lâmpadas queimadas no corredor",
                "Quatro lâmpadas do corredor do segundo andar estão queimadas.",
                TipoChamado.MANUTENCAO, Categoria.PREDIAL, Prioridade.BAIXA, "Corredor 2º andar", null);
        atribuirAutomaticamente(lampadas);

        // Aguardando o cliente
        Chamado internet = abrir(carlos, "Internet caindo no escritório",
                "A internet cai várias vezes por dia desde segunda-feira.",
                TipoChamado.MANUTENCAO, Categoria.REDE, Prioridade.CRITICA, "Escritório - sala 3", null);
        atribuirAutomaticamente(internet);
        chamados.executarAcao(internet.getId(), "aguardar-cliente", "Pode me enviar uma foto do roteador?", ATENDENTE);

        Chamado impressora = abrir(fernanda, "Impressora não conecta no notebook",
                "A impressora nova não aparece na lista do notebook.",
                TipoChamado.MANUTENCAO, Categoria.HARDWARE, Prioridade.BAIXA, null, null);
        atribuirAutomaticamente(impressora);
        chamados.executarAcao(impressora.getId(), "aguardar-cliente",
                "Qual é o modelo da impressora e a versão do Windows?", ATENDENTE);

        Chamado desconto = abrir(padaria, "Desconto para 3 balanças",
                "Vamos comprar 3 balanças eletrônicas. Tem desconto à vista?",
                TipoChamado.VENDAS, Categoria.NEGOCIACAO, Prioridade.MEDIA, null, new BigDecimal("7500.00"));
        atribuirAutomaticamente(desconto);
        chamados.executarAcao(desconto.getId(), "aguardar-cliente",
                "Consigo 5% à vista. Fecha assim?", ATENDENTE);

        // Resolvidos, esperando avaliação
        Chamado ar = abrir(maria, "Ar-condicionado pingando",
                "O ar-condicionado da recepção está pingando água no chão.",
                TipoChamado.MANUTENCAO, Categoria.PREDIAL, Prioridade.MEDIA, "Recepção", null);
        atribuirAutomaticamente(ar);
        chamados.executarAcao(ar.getId(), "resolver", "Dreno desentupido.", ATENDENTE);

        Chamado email = abrir(roberto, "Não consigo enviar e-mail",
                "Os e-mails ficam parados na caixa de saída.",
                TipoChamado.MANUTENCAO, Categoria.SOFTWARE, Prioridade.MEDIA, null, null);
        atribuirAutomaticamente(email);
        chamados.executarAcao(email.getId(), "resolver", "Senha do e-mail atualizada no Outlook.", ATENDENTE);

        // Fechados com avaliação
        Chamado troca = abrir(mercado, "Troca de impressora com defeito",
                "A impressora fiscal comprada semana passada veio com defeito.",
                TipoChamado.VENDAS, Categoria.TROCA_DEVOLUCAO, Prioridade.BAIXA, null, new BigDecimal("1200.00"));
        atribuirAutomaticamente(troca);
        chamados.executarAcao(troca.getId(), "resolver", "Impressora trocada por uma nova.", ATENDENTE);
        chamados.avaliar(troca.getId(), new AvaliacaoRequest(5, "Troca rápida, muito bom!", true));

        Chamado cabos = abrir(escola, "Cabo de rede rompido no laboratório",
                "Três computadores do laboratório ficaram sem rede depois da reforma.",
                TipoChamado.MANUTENCAO, Categoria.REDE, Prioridade.ALTA, "Laboratório de informática", null);
        atribuirAutomaticamente(cabos);
        chamados.executarAcao(cabos.getId(), "resolver", "Cabos refeitos e testados.", ATENDENTE);
        chamados.avaliar(cabos.getId(), new AvaliacaoRequest(4, "Resolveu, mas demorou um pouco.", true));

        Chamado mouse = abrir(juliana, "Mouse com defeito",
                "O mouse sem fio comprado aqui para de funcionar toda hora.",
                TipoChamado.VENDAS, Categoria.TROCA_DEVOLUCAO, Prioridade.BAIXA, null, new BigDecimal("120.00"));
        atribuirAutomaticamente(mouse);
        chamados.executarAcao(mouse.getId(), "resolver", "Mouse trocado na loja.", ATENDENTE);
        chamados.avaliar(mouse.getId(), new AvaliacaoRequest(3, "Precisei ir duas vezes na loja.", false));

        Chamado pos = abrir(autoPecas, "Instalação dos computadores novos",
                "Os computadores comprados chegaram e precisam ser instalados.",
                TipoChamado.VENDAS, Categoria.POS_VENDA, Prioridade.MEDIA, null, new BigDecimal("0.00"));
        atribuirAutomaticamente(pos);
        chamados.executarAcao(pos.getId(), "resolver", "Instalação feita e equipe treinada.", ATENDENTE);
        chamados.avaliar(pos.getId(), new AvaliacaoRequest(5, "Equipe muito atenciosa.", true));

        // Cancelados
        Chamado duplicado = abrir(fernanda, "Notebook esquentando",
                "O notebook está esquentando muito.",
                TipoChamado.MANUTENCAO, Categoria.HARDWARE, Prioridade.MEDIA, null, null);
        chamados.executarAcao(duplicado.getId(), "cancelar", "Chamado aberto em duplicidade.", ATENDENTE);

        Chamado desistiu = abrir(roberto, "Orçamento de impressora multifuncional",
                "Quero saber o preço de uma multifuncional a laser.",
                TipoChamado.VENDAS, Categoria.ORCAMENTO, Prioridade.BAIXA, null, new BigDecimal("2300.00"));
        atribuirAutomaticamente(desistiu);
        chamados.executarAcao(desistiu.getId(), "cancelar", "Cliente desistiu da compra.", ATENDENTE);

        LOG.info("Dados de demonstração criados: 10 clientes, 7 atendentes e 21 chamados.");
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
