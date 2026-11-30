# Diagramas

Feitos em [Mermaid](https://mermaid.js.org/) (o GitHub desenha automaticamente). Há uma **imagem PNG de cada um** em [`docs/imagens`](imagens), pronta para os slides.

Os diagramas de sequência seguem o modelo da **Aula10 (DS - Cadastrar Produto)**, no estilo de robustez (ICONIX):

**Ator → Boundary (tela) → Control (controller) → Entity / Repository (DAO) → Boundary (tela de resultado)**,

com as mensagens numeradas (1, 1.1, 1.1.1 …), a assinatura completa e `<<create>>` quando um objeto é criado.

| # | Diagrama | Tipo |
|---|---|---|
| 1 | Entidades e relacionamentos (model) | Classes |
| 2 | Camadas: Controller → Service → Repository e DTOs | Classes |
| 3 | Padrões de projeto (Decorator, Builder, Command + Factory, Strategy, DIP) | Classes |
| 4 | Abrir chamado | Sequência |
| 5 | Atribuir atendente | Sequência |
| 6 | Executar ação no chamado (resolver) | Sequência |
| 7 | Avaliar chamado | Sequência |
| 8 | Login (JWT) | Sequência |
| 9 | Ciclo de vida do chamado (State) | Estados |

---

## 1. Diagrama de classes — entidades e relacionamentos

```mermaid
classDiagram
    direction LR

    class Cliente {
        -String id
        -String nome
        -Email email
        -Telefone telefone
        -Documento documento
        -String empresa
        -boolean vip
        -boolean ativo
        -CanalNotificacao canalPreferido
        -LocalDateTime dataCadastro
        -List~Chamado~ chamados
        +atualizar(dados: DadosCliente) void
        +desativar() void
        +exigirAtivo() void
        +listarChamados() List~Chamado~
    }

    class Atendente {
        -String id
        -String nome
        -Email email
        -String matricula
        -TipoChamado especialidade
        -boolean ativo
        -LocalDateTime dataCadastro
        +podeAtender(tipo: TipoChamado) boolean
        +desativar() void
    }

    class Chamado {
        -String id
        -Protocolo protocolo
        -String titulo
        -String descricao
        -TipoChamado tipo
        -Categoria categoria
        -Prioridade prioridade
        -StatusChamado status
        -Cliente cliente
        -Atendente atendente
        -String localAtendimento
        -BigDecimal valorEstimado
        -LocalDateTime dataAbertura
        -LocalDateTime prazoAtendimento
        -LocalDateTime dataFechamento
        -Interacoes interacoes
        -Avaliacao avaliacao
        +Chamado(builder: ChamadoBuilder)
        +atribuirA(atendente: Atendente, agora: LocalDateTime) void
        +alterarStatus(novo: StatusChamado, agora: LocalDateTime) void
        +registrarInteracao(interacao: Interacao) void
        +avaliar(avaliacao: Avaliacao) void
        +atrasado(agora: LocalDateTime) boolean
    }

    class Interacoes {
        <<first-class collection>>
        -List~Interacao~ itens
        +com(interacao: Interacao) Interacoes
        +listar() List~Interacao~
        +ultima() Optional~Interacao~
    }

    class Interacao {
        <<record>>
        String autor
        TipoAutor tipoAutor
        String mensagem
        LocalDateTime dataHora
    }

    class Avaliacao {
        <<record>>
        Nota nota
        String comentario
        boolean problemaResolvido
        LocalDateTime dataAvaliacao
    }

    class StatusChamado {
        <<enumeration>>
        ABERTO
        EM_ATENDIMENTO
        AGUARDANDO_CLIENTE
        RESOLVIDO
        FECHADO
        CANCELADO
    }

    class CanalNotificacao {
        <<enumeration>>
        EMAIL
        WHATSAPP
        SMS
    }

    Cliente "1" <--> "0..*" Chamado : solicita
    Atendente "1" <-- "0..*" Chamado : atendido por
    Chamado "1" *-- "1" Interacoes
    Interacoes "1" *-- "0..*" Interacao : histórico
    Chamado "1" *-- "0..1" Avaliacao : avaliado por
    Chamado --> StatusChamado
    Cliente --> CanalNotificacao
```

🖼️ [`imagens/1-classes-entidades.png`](imagens/1-classes-entidades.png)

**Relacionamentos** — como na Aula09 (`Funcionario.endereco` e `Departamento.funcionarios`), são **referências entre objetos**, não ids soltos:

| Relacionamento | Cardinalidade | No código |
|---|---|---|
| Chamado → Avaliação | **1:1** | atributo `Avaliacao avaliacao` dentro de `Chamado` |
| Cliente → Chamado | **1:N** | `Chamado.cliente` (objeto) e `Cliente.listarChamados()` (lista) |
| Atendente → Chamado | **1:N** | `Chamado.atendente` (objeto) |
| Chamado → Interação | **1:N** | coleção de primeira classe `Interacoes` (composição) |

---

## 2. Diagrama de classes — camadas (Controller, Service, Repository, DTO)

```mermaid
classDiagram
    direction LR

    class ChamadoController {
        <<RestController>>
        +abrir(req: AbrirChamadoRequest) ResponseEntity~ChamadoResponse~
        +listar(status, tipo, prioridade, pageable) PaginaResposta~ChamadoResponse~
        +buscar(id: String) ChamadoResponse
        +executarAcao(id: String, acao: String, req: AcaoRequest) ChamadoResponse
        +atribuir(id: String, req: AtribuirRequest) ChamadoResponse
        +registrarInteracao(id: String, req: InteracaoRequest) ResponseEntity~InteracaoResponse~
        +indicadores() IndicadoresChamados
    }

    class AvaliacaoController {
        <<RestController>>
        +avaliar(id: String, req: AvaliacaoRequest) ResponseEntity~AvaliacaoResponse~
        +buscar(id: String) AvaliacaoResponse
    }

    class ChamadoService {
        <<Service>>
        +abrir(req: AbrirChamadoRequest) Chamado
        +buscar(id: String) Chamado
        +listar(filtro: FiltroChamado, pageable) Page~Chamado~
        +executarAcao(id, acao, observacao, autor) Chamado
        +acoesPermitidas(chamado: Chamado) List~String~
        +registrarInteracao(id, autor, tipoAutor, mensagem) Chamado
        +avaliar(id: String, req: AvaliacaoRequest) Avaliacao
        +indicadores() IndicadoresChamados
    }

    class AtribuicaoService {
        <<Service>>
        +atribuir(id: String, atendenteId: Optional~String~) Chamado
    }

    class ClienteService {
        <<Service>>
        +cadastrar(req: ClienteRequest) Cliente
        +buscar(id: String) Cliente
    }

    class ChamadoRepository {
        <<interface MongoRepository>>
        +buscarPorCliente(clienteId, pageable) Page~Chamado~
        +buscarPorAtendente(atendenteId, pageable) Page~Chamado~
        +contarPorAtendenteEStatus(atendenteId, status) long
        +countByStatus(status) long
    }

    class ClienteRepository {
        <<interface MongoRepository>>
        +existsByEmailEndereco(email) boolean
    }

    class AbrirChamadoRequest {
        <<record DTO>>
        String clienteId
        String titulo
        String descricao
        TipoChamado tipo
        Categoria categoria
        Prioridade prioridade
    }

    class ChamadoResponse {
        <<record DTO>>
        String id
        String protocolo
        StatusChamado status
        String clienteNome
        String atendenteNome
        LocalDateTime prazoAtendimento
        List~String~ acoesPermitidas
        +de(chamado, agora, acoes) ChamadoResponse
    }

    ChamadoController --> ChamadoService
    ChamadoController --> AtribuicaoService
    AvaliacaoController --> ChamadoService
    ChamadoController ..> AbrirChamadoRequest
    ChamadoController ..> ChamadoResponse
    ChamadoService --> ChamadoRepository
    ChamadoService --> ClienteService
    AtribuicaoService --> ChamadoService
    ClienteService --> ClienteRepository
```

🖼️ [`imagens/2-classes-camadas.png`](imagens/2-classes-camadas.png)

---

## 3. Diagrama de classes — padrões de projeto

```mermaid
classDiagram
    direction TB

    %% Decorator (obrigatório, sem framework)
    class PrazoSla {
        <<interface>>
        +calcular(contexto: ContextoSla) Duration
    }
    class PrazoPorPrioridade
    class PrazoSlaDecorator {
        <<abstract>>
        #PrazoSla envolvido
        +calcular(contexto) Duration
        #ajustar(prazo, contexto) Duration
    }
    class ClienteVipDecorator
    class VendasPrioritariasDecorator
    class FimDeSemanaDecorator
    class PrazoMinimoDecorator
    PrazoSla <|.. PrazoPorPrioridade
    PrazoSla <|.. PrazoSlaDecorator
    PrazoSlaDecorator o-- PrazoSla : envolve
    PrazoSlaDecorator <|-- ClienteVipDecorator
    PrazoSlaDecorator <|-- VendasPrioritariasDecorator
    PrazoSlaDecorator <|-- FimDeSemanaDecorator
    PrazoSlaDecorator <|-- PrazoMinimoDecorator

    %% Builder (interface fluente)
    class ChamadoBuilder {
        +comTitulo(titulo) ChamadoBuilder
        +comTipo(tipo) ChamadoBuilder
        +doCliente(cliente) ChamadoBuilder
        +comPrazoAtendimento(prazo) ChamadoBuilder
        +constroi() Chamado
    }
    ChamadoBuilder ..> Chamado : <<create>>

    %% Command + Factory
    class ICommand {
        <<interface>>
        +executar(chamado, dados: DadosAcao) void
        +podeExecutar(chamado) boolean
    }
    class AlterarStatusAction {
        <<abstract>>
        +executar(chamado, dados) void
    }
    class ResolverChamadoAction
    class FecharChamadoAction
    class CancelarChamadoAction
    class AcaoChamadoFactory {
        +criar(nome: String) ICommand
        +acoesPermitidas(chamado) List~String~
    }
    ICommand <|.. AlterarStatusAction
    AlterarStatusAction <|-- ResolverChamadoAction
    AlterarStatusAction <|-- FecharChamadoAction
    AlterarStatusAction <|-- CancelarChamadoAction
    AcaoChamadoFactory ..> ICommand : cria

    %% Strategy
    class EstrategiaAtribuicao {
        <<interface>>
        +escolher(tipo, candidatos) Optional~Atendente~
    }
    class AtribuicaoPorMenorCarga
    EstrategiaAtribuicao <|.. AtribuicaoPorMenorCarga

    %% DIP — notificação (igual ao ProcessadorDePedido da aula)
    class NotificadorDeChamado {
        +notificar(chamado, mensagem) void
    }
    class ServicoNotificacao {
        <<interface>>
        +canal() CanalNotificacao
        +enviar(cliente, mensagem) void
    }
    class EmailService
    class WhatsAppService
    class SmsService
    class ServicoNotificacaoFactory {
        +criar(canal) ServicoNotificacao
    }
    NotificadorDeChamado --> ServicoNotificacaoFactory
    ServicoNotificacaoFactory ..> ServicoNotificacao
    ServicoNotificacao <|.. EmailService
    ServicoNotificacao <|.. WhatsAppService
    ServicoNotificacao <|.. SmsService

    class Chamado
```

🖼️ [`imagens/3-classes-padroes.png`](imagens/3-classes-padroes.png)

| Padrão | Onde | Para quê |
|---|---|---|
| **Decorator** (obrigatório) | `decorator/` | Cada regra soma ou ajusta o prazo de SLA: VIP, vendas, fim de semana, prazo mínimo |
| **Builder** | `ChamadoBuilder` | Monta o chamado com interface fluente (`comTitulo(...).constroi()`) |
| **Command + Factory** | `command/` | Cada ação do chamado é uma classe; a fábrica escolhe pelo nome da URL |
| **Strategy** | `strategy/` | Regra de escolha do atendente pode ser trocada sem mexer no serviço |
| **State** | `StatusChamado` | Cada status sabe para quais pode ir |
| **DIP** | `notificacao/` | O notificador depende da interface `ServicoNotificacao`, não do e-mail/WhatsApp/SMS |

---

## 4. Diagrama de sequência — abrir chamado

```mermaid
sequenceDiagram
    autonumber off
    actor Atendente
    participant Tela as «boundary»<br/>TelaAbrirChamado
    participant Ctrl as «control»<br/>ChamadoController
    participant Serv as «control»<br/>ChamadoService
    participant CliServ as «control»<br/>ClienteService
    participant Bld as «entity»<br/>ChamadoBuilder
    participant Ch as «entity»<br/>Chamado
    participant Sla as «control»<br/>PrazoSla (Decorators)
    participant Not as «control»<br/>NotificadorDeChamado
    participant Rep as «entity»<br/>ChamadoRepository
    participant Res as «boundary»<br/>TelaResultado

    Atendente->>Tela: 1: abrirChamado(): void
    activate Tela
    Tela->>Ctrl: 1.1: abrir(req: AbrirChamadoRequest): ResponseEntity
    activate Ctrl
    Ctrl->>Serv: 1.1.1: abrir(req: AbrirChamadoRequest): Chamado
    activate Serv
    Serv->>CliServ: 1.1.1.1: buscar(clienteId: String): Cliente
    Serv-->>Bld: 1.1.1.2: <<create>> ChamadoBuilder()
    Serv->>Sla: 1.1.1.3: calcular(contexto: ContextoSla): Duration
    Note right of Sla: Prioridade → VIP → Vendas<br/>→ Fim de semana → Mínimo
    Serv->>Bld: 1.1.1.4: comTitulo(...).doCliente(cliente).comPrazoAtendimento(prazo)
    Serv->>Bld: 1.1.1.5: constroi(): Chamado
    Bld-->>Ch: 1.1.1.5.1: <<create>> Chamado(builder)
    Serv->>Not: 1.1.1.6: notificar(chamado: Chamado, mensagem: String): void
    Serv->>Rep: 1.1.1.7: save(chamado: Chamado): Chamado
    Serv-->>Ctrl: chamado
    deactivate Serv
    Ctrl-->>Tela: 201 Created + ChamadoResponse
    deactivate Ctrl
    Tela->>Res: 1.2: exibir(resposta: ChamadoResponse): void
    deactivate Tela
```

🖼️ [`imagens/4-sequencia-abrir-chamado.png`](imagens/4-sequencia-abrir-chamado.png)

---

## 5. Diagrama de sequência — atribuir atendente (Strategy)

```mermaid
sequenceDiagram
    actor Atendente
    participant Tela as «boundary»<br/>TelaDetalheChamado
    participant Ctrl as «control»<br/>ChamadoController
    participant Atr as «control»<br/>AtribuicaoService
    participant Serv as «control»<br/>ChamadoService
    participant AtServ as «control»<br/>AtendenteService
    participant Est as «control»<br/>EstrategiaAtribuicao
    participant Ch as «entity»<br/>Chamado
    participant Rep as «entity»<br/>ChamadoRepository
    participant Res as «boundary»<br/>TelaResultado

    Atendente->>Tela: 1: atribuirAutomaticamente(): void
    activate Tela
    Tela->>Ctrl: 1.1: atribuir(id: String, req: AtribuirRequest): ChamadoResponse
    activate Ctrl
    Ctrl->>Atr: 1.1.1: atribuir(id: String, atendenteId: Optional): Chamado
    activate Atr
    Atr->>Serv: 1.1.1.1: buscar(id: String): Chamado
    Atr->>AtServ: 1.1.1.2: cargasAtivas(): List~CargaAtendente~
    Atr->>Est: 1.1.1.3: escolher(tipo: TipoChamado, candidatos: List): Optional~Atendente~
    Atr->>Ch: 1.1.1.4: atribuirA(atendente: Atendente, agora: LocalDateTime): void
    Note right of Ch: status → EM_ATENDIMENTO
    Atr->>Rep: 1.1.1.5: save(chamado: Chamado): Chamado
    Atr-->>Ctrl: chamado
    deactivate Atr
    Ctrl-->>Tela: 200 OK + ChamadoResponse
    deactivate Ctrl
    Tela->>Res: 1.2: exibir(resposta: ChamadoResponse): void
    deactivate Tela
```

🖼️ [`imagens/5-sequencia-atribuicao.png`](imagens/5-sequencia-atribuicao.png)

---

## 6. Diagrama de sequência — executar ação "resolver" (Command + Factory)

```mermaid
sequenceDiagram
    actor Atendente
    participant Tela as «boundary»<br/>TelaDetalheChamado
    participant Ctrl as «control»<br/>ChamadoController
    participant Serv as «control»<br/>ChamadoService
    participant Fab as «control»<br/>AcaoChamadoFactory
    participant Cmd as «control»<br/>ResolverChamadoAction
    participant Ch as «entity»<br/>Chamado
    participant Rep as «entity»<br/>ChamadoRepository
    participant Res as «boundary»<br/>TelaResultado

    Atendente->>Tela: 1: resolver(observacao: String): void
    activate Tela
    Tela->>Ctrl: 1.1: executarAcao(id: String, acao: "resolver", req: AcaoRequest): ChamadoResponse
    activate Ctrl
    Ctrl->>Serv: 1.1.1: executarAcao(id, acao, observacao, autor): Chamado
    activate Serv
    Serv->>Rep: 1.1.1.1: findById(id: String): Optional~Chamado~
    Serv->>Fab: 1.1.1.2: criar(nome: String): ICommand
    Fab-->>Cmd: 1.1.1.2.1: <<create>> ResolverChamadoAction()
    Serv->>Cmd: 1.1.1.3: executar(chamado: Chamado, dados: DadosAcao): void
    activate Cmd
    Cmd->>Cmd: 1.1.1.3.1: podeExecutar(chamado: Chamado): boolean
    Cmd->>Ch: 1.1.1.3.2: registrarInteracao(interacao: Interacao): void
    Cmd->>Ch: 1.1.1.3.3: alterarStatus(RESOLVIDO, agora): void
    deactivate Cmd
    Serv->>Rep: 1.1.1.4: save(chamado: Chamado): Chamado
    Serv-->>Ctrl: chamado
    deactivate Serv
    Ctrl-->>Tela: 200 OK (ou 422 se a ação não for permitida)
    deactivate Ctrl
    Tela->>Res: 1.2: exibir(resposta: ChamadoResponse): void
    deactivate Tela
```

🖼️ [`imagens/6-sequencia-acao.png`](imagens/6-sequencia-acao.png)

---

## 7. Diagrama de sequência — avaliar chamado (1:1)

```mermaid
sequenceDiagram
    actor Cliente
    participant Tela as «boundary»<br/>TelaAvaliacao
    participant Ctrl as «control»<br/>AvaliacaoController
    participant Serv as «control»<br/>ChamadoService
    participant Rep as «entity»<br/>ChamadoRepository
    participant Av as «entity»<br/>Avaliacao
    participant Ch as «entity»<br/>Chamado
    participant Res as «boundary»<br/>TelaResultado

    Cliente->>Tela: 1: avaliar(nota: int, comentario: String): void
    activate Tela
    Tela->>Ctrl: 1.1: avaliar(id: String, req: AvaliacaoRequest): ResponseEntity
    activate Ctrl
    Ctrl->>Serv: 1.1.1: avaliar(id: String, req: AvaliacaoRequest): Avaliacao
    activate Serv
    Serv->>Rep: 1.1.1.1: findById(id: String): Optional~Chamado~
    Serv->>Ch: 1.1.1.2: foiAvaliado(): boolean
    Note right of Ch: se true → 409 Conflict
    Serv-->>Av: 1.1.1.3: <<create>> Avaliacao(nota, comentario, resolvido, agora)
    Serv->>Ch: 1.1.1.4: avaliar(avaliacao: Avaliacao): void
    Note right of Ch: exige RESOLVIDO<br/>status → FECHADO
    Serv->>Rep: 1.1.1.5: save(chamado: Chamado): Chamado
    Serv-->>Ctrl: avaliacao
    deactivate Serv
    Ctrl-->>Tela: 201 Created + AvaliacaoResponse
    deactivate Ctrl
    Tela->>Res: 1.2: exibir(resposta: AvaliacaoResponse): void
    deactivate Tela
```

🖼️ [`imagens/7-sequencia-avaliacao.png`](imagens/7-sequencia-avaliacao.png)

---

## 8. Diagrama de sequência — login (Spring Security + JWT)

```mermaid
sequenceDiagram
    actor Usuario as Usuário
    participant Tela as «boundary»<br/>TelaLogin
    participant Ctrl as «control»<br/>AutenticacaoController
    participant Auth as «control»<br/>AuthenticationManager
    participant UsRep as «entity»<br/>UsuarioRepository
    participant Emi as «control»<br/>EmissorDeToken
    participant Res as «boundary»<br/>TelaPrincipal

    Usuario->>Tela: 1: entrar(login: String, senha: String): void
    activate Tela
    Tela->>Ctrl: 1.1: emitirToken(req: LoginRequest): TokenResponse
    activate Ctrl
    Ctrl->>Auth: 1.1.1: authenticate(credenciais): Authentication
    Auth->>UsRep: 1.1.1.1: findByLogin(login: String): Optional~Usuario~
    Note right of Auth: senha conferida com BCrypt<br/>(errada → 401)
    Ctrl->>Emi: 1.1.2: emitir(autenticacao: Authentication): TokenEmitido
    Note right of Emi: JWT HS256, validade 8h,<br/>papel ADMIN ou ATENDENTE
    Ctrl-->>Tela: 200 OK + TokenResponse
    deactivate Ctrl
    Tela->>Res: 1.2: exibir(): void
    Note over Tela,Res: próximas chamadas levam<br/>Authorization: Bearer <token>
    deactivate Tela
```

🖼️ [`imagens/8-sequencia-login.png`](imagens/8-sequencia-login.png)

---

## 9. Ciclo de vida do chamado (State)

Cada seta é uma **ação** (Command) que o usuário pode executar em `POST /api/chamados/{id}/acoes/{acao}`.

```mermaid
stateDiagram-v2
    [*] --> ABERTO : abrir chamado
    ABERTO --> EM_ATENDIMENTO : atribuição
    AGUARDANDO_CLIENTE --> EM_ATENDIMENTO : iniciar-atendimento
    EM_ATENDIMENTO --> AGUARDANDO_CLIENTE : aguardar-cliente
    EM_ATENDIMENTO --> RESOLVIDO : resolver
    RESOLVIDO --> EM_ATENDIMENTO : reabrir
    RESOLVIDO --> FECHADO : fechar / avaliação
    ABERTO --> CANCELADO : cancelar
    EM_ATENDIMENTO --> CANCELADO : cancelar
    AGUARDANDO_CLIENTE --> CANCELADO : cancelar
    FECHADO --> [*]
    CANCELADO --> [*]
```

🖼️ [`imagens/9-estados-chamado.png`](imagens/9-estados-chamado.png)
