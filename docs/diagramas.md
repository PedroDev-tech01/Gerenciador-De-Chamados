# Diagramas

Os diagramas estão em [Mermaid](https://mermaid.js.org/), que o GitHub desenha automaticamente.
Também há uma **imagem PNG de cada diagrama** na pasta [`docs/imagens`](imagens), pronta para usar nos slides.

---

## 1. Diagrama de classes — domínio e relacionamentos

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
        -LocalDateTime dataCadastro
        +atualizar(DadosCliente)
        +desativar()
        +exigirAtivo()
    }

    class Atendente {
        -String id
        -String nome
        -Email email
        -String matricula
        -TipoChamado especialidade
        -boolean ativo
        -LocalDateTime dataCadastro
        +podeAtender(TipoChamado) boolean
        +desativar()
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
        -String clienteId
        -String atendenteId
        -String localAtendimento
        -BigDecimal valorEstimado
        -LocalDateTime dataAbertura
        -LocalDateTime prazoAtendimento
        -LocalDateTime dataAtualizacao
        -LocalDateTime dataFechamento
        -Interacoes interacoes
        +atribuirA(Atendente, LocalDateTime)
        +alterarStatus(StatusChamado, LocalDateTime)
        +registrarInteracao(Interacao)
        +exigirAvaliavel()
        +atrasado(LocalDateTime) boolean
    }

    class Interacoes {
        <<first-class collection>>
        -List~Interacao~ itens
        +com(Interacao) Interacoes
        +listar() List~Interacao~
        +quantidade() int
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
        -String id
        -String chamadoId
        -Nota nota
        -String comentario
        -boolean problemaResolvido
        -LocalDateTime dataAvaliacao
    }

    class StatusChamado {
        <<enumeration / State>>
        ABERTO
        EM_ATENDIMENTO
        AGUARDANDO_CLIENTE
        RESOLVIDO
        FECHADO
        CANCELADO
        +irPara(StatusChamado) StatusChamado
        +podeIrPara(StatusChamado) boolean
        +finalizado() boolean
    }

    class TipoChamado {
        <<enumeration>>
        MANUTENCAO
        VENDAS
    }

    class Categoria {
        <<enumeration>>
        HARDWARE
        SOFTWARE
        REDE
        PREDIAL
        ORCAMENTO
        NEGOCIACAO
        POS_VENDA
        TROCA_DEVOLUCAO
        +pertenceA(TipoChamado) boolean
    }

    class Prioridade {
        <<enumeration>>
        BAIXA
        MEDIA
        ALTA
        CRITICA
        +prazoBase() Duration
    }

    Cliente "1" --> "0..*" Chamado : solicita
    Atendente "1" --> "0..*" Chamado : atende
    Chamado "1" *-- "1" Interacoes
    Interacoes "1" *-- "1..*" Interacao : histórico
    Chamado "1" -- "0..1" Avaliacao : avaliado por
    Chamado --> StatusChamado
    Chamado --> TipoChamado
    Chamado --> Categoria
    Chamado --> Prioridade
```

🖼️ Imagem PNG: [`imagens/1-classes-dominio.png`](imagens/1-classes-dominio.png)

**Relacionamentos (critério "Implementação correta dos relacionamentos")**

| Relacionamento | Cardinalidade | Como foi implementado no MongoDB |
|---|---|---|
| Cliente → Chamado | 1:n | Referência `chamado.clienteId` (índice) + `GET /api/clientes/{id}/chamados` |
| Atendente → Chamado | 1:n | Referência `chamado.atendenteId` (índice) + `GET /api/atendentes/{id}/chamados` |
| Chamado → Interação | 1:n | Documentos embutidos (composição: a interação não existe sem o chamado) |
| Chamado → Avaliação | 1:1 | Coleção `avaliacoes` com **índice único** em `chamadoId` + sub-recurso singular `/api/chamados/{id}/avaliacao` |

---

## 2. Diagrama de classes — padrões de projeto

```mermaid
classDiagram
    direction TB

    class PrazoSla {
        <<interface>>
        +calcular(ContextoSla) Duration
    }
    class PrazoPorPrioridade {
        +calcular(ContextoSla) Duration
    }
    class PrazoSlaDecorator {
        <<abstract>>
        -PrazoSla envolvido
        +calcular(ContextoSla) Duration
        #ajustar(Duration, ContextoSla) Duration
    }
    class VendasPrioritariasDecorator {
        #ajustar(Duration, ContextoSla) Duration
    }
    class ClienteVipDecorator {
        #ajustar(Duration, ContextoSla) Duration
    }
    class FimDeSemanaDecorator {
        #ajustar(Duration, ContextoSla) Duration
    }
    class PrazoMinimoDecorator {
        -Duration minimo
        #ajustar(Duration, ContextoSla) Duration
    }
    class PrazoSlaFactory {
        +padrao()$ PrazoSla
    }
    class ContextoSla {
        <<record>>
        Prioridade prioridade
        TipoChamado tipo
        LocalDateTime abertura
        boolean clienteVip
    }

    PrazoSla <|.. PrazoPorPrioridade
    PrazoSla <|.. PrazoSlaDecorator
    PrazoSlaDecorator o--> PrazoSla : envolvido
    PrazoSlaDecorator <|-- VendasPrioritariasDecorator
    PrazoSlaDecorator <|-- ClienteVipDecorator
    PrazoSlaDecorator <|-- FimDeSemanaDecorator
    PrazoSlaDecorator <|-- PrazoMinimoDecorator
    PrazoSlaFactory ..> PrazoSla : monta a pilha
    PrazoSla ..> ContextoSla

    class EstrategiaAtribuicao {
        <<interface / Strategy>>
        +escolher(TipoChamado, List~CargaAtendente~) Optional~Atendente~
    }
    class AtribuicaoPorMenorCarga
    EstrategiaAtribuicao <|.. AtribuicaoPorMenorCarga

    class ChamadoFactory {
        <<Factory>>
        -PrazoSla prazoSla
        -Clock relogio
        +abrir(DadosAbertura, Cliente) Chamado
    }
    ChamadoFactory --> PrazoSla

    class ChamadoService
    class AtribuicaoService
    class AvaliacaoService
    class ClienteService
    class AtendenteService

    ChamadoService --> ChamadoFactory
    ChamadoService --> ClienteService
    AtribuicaoService --> EstrategiaAtribuicao
    AtribuicaoService --> ChamadoService
    AtribuicaoService --> AtendenteService
    AvaliacaoService --> ChamadoService
```

🖼️ Imagem PNG: [`imagens/2-classes-padroes.png`](imagens/2-classes-padroes.png)

---

## 3. Diagrama de sequência — abrir chamado (com o Decorator de SLA)

```mermaid
sequenceDiagram
    autonumber
    actor U as Atendente (usuário)
    participant C as ChamadoController
    participant S as ChamadoService
    participant CS as ClienteService
    participant F as ChamadoFactory
    participant SLA as PrazoSla (pilha de decorators)
    participant R as ChamadoRepository
    participant DB as MongoDB

    U->>C: POST /api/chamados (Bearer JWT + JSON)
    C->>C: valida o corpo (Bean Validation)
    C->>S: abrir(clienteId, dadosAbertura)
    S->>CS: buscar(clienteId)
    CS-->>S: Cliente (ou 404)
    S->>F: abrir(dados, cliente)
    F->>F: cliente.exigirAtivo() e categoria pertence ao tipo
    F->>SLA: calcular(ContextoSla)
    Note over SLA: PrazoMinimo → FimDeSemana → ClienteVip<br/>→ VendasPrioritarias → PrazoPorPrioridade
    SLA-->>F: Duration (prazo)
    F-->>S: new Chamado(ABERTO, protocolo, prazo)
    S->>R: save(chamado)
    R->>DB: insert em "chamados"
    S-->>C: Chamado
    C-->>U: 201 Created + Location + ChamadoResponse
```

🖼️ Imagem PNG: [`imagens/3-sequencia-abrir-chamado.png`](imagens/3-sequencia-abrir-chamado.png)

---

## 4. Diagrama de sequência — atribuição automática (Strategy)

```mermaid
sequenceDiagram
    autonumber
    actor U as Atendente (usuário)
    participant C as ChamadoController
    participant A as AtribuicaoService
    participant S as ChamadoService
    participant AS as AtendenteService
    participant E as EstrategiaAtribuicao
    participant CH as Chamado
    participant R as ChamadoRepository

    U->>C: POST /api/chamados/{id}/atribuicao (sem corpo)
    C->>A: atribuir(id, Optional.empty())
    A->>S: buscar(id)
    S-->>A: Chamado
    A->>AS: cargasAtivas()
    AS-->>A: List<CargaAtendente>
    A->>E: escolher(tipo, cargas)
    E-->>A: atendente com menor carga
    A->>CH: atribuirA(atendente, agora)
    CH->>CH: valida especialidade e muda ABERTO → EM_ATENDIMENTO (State)
    A->>R: save(chamado)
    A-->>C: Chamado
    C-->>U: 200 OK + ChamadoResponse
```

🖼️ Imagem PNG: [`imagens/4-sequencia-atribuicao.png`](imagens/4-sequencia-atribuicao.png)

---

## 5. Diagrama de sequência — avaliar chamado (relacionamento 1:1)

```mermaid
sequenceDiagram
    autonumber
    actor U as Atendente (usuário)
    participant C as AvaliacaoController
    participant AV as AvaliacaoService
    participant S as ChamadoService
    participant AR as AvaliacaoRepository
    participant CH as Chamado
    participant R as ChamadoRepository

    U->>C: POST /api/chamados/{id}/avaliacao {nota, comentario}
    C->>AV: avaliar(id, Nota, comentario, resolvido)
    AV->>S: buscar(id)
    S-->>AV: Chamado
    AV->>AR: existsByChamadoId(id)
    alt já avaliado
        AR-->>AV: true
        AV-->>C: ConflitoException
        C-->>U: 409 Conflict
    else ainda não avaliado
        AR-->>AV: false
        AV->>CH: exigirAvaliavel() (status RESOLVIDO?)
        AV->>AR: save(new Avaliacao(...))
        AV->>CH: alterarStatus(FECHADO)
        AV->>R: save(chamado)
        AV-->>C: Avaliacao
        C-->>U: 201 Created + AvaliacaoResponse
    end
```

🖼️ Imagem PNG: [`imagens/5-sequencia-avaliacao.png`](imagens/5-sequencia-avaliacao.png)

---

## 6. Diagrama de sequência — login e uso do token JWT

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant AC as AutenticacaoController
    participant AM as AuthenticationManager
    participant UR as UsuarioRepository
    participant T as EmissorDeToken
    participant F as Filtro JWT (Spring Security)

    U->>AC: POST /api/auth/token {login, senha}
    AC->>AM: authenticate(login, senha)
    AM->>UR: findByLogin(login)
    UR-->>AM: Usuario (hash BCrypt)
    AM->>AM: confere a senha com BCrypt
    AM-->>AC: Authentication (perfis)
    AC->>T: emitir(authentication)
    T-->>AC: JWT assinado (HS256, expira em 2h)
    AC-->>U: 200 {token, tipo: Bearer}
    U->>F: GET /api/chamados (Authorization: Bearer ...)
    F->>F: valida assinatura, validade e perfis
    F-->>U: 200 OK (ou 401 / 403)
```

🖼️ Imagem PNG: [`imagens/6-sequencia-login.png`](imagens/6-sequencia-login.png)

---

## 7. Fluxo de status (State)

```mermaid
stateDiagram-v2
    [*] --> ABERTO
    ABERTO --> EM_ATENDIMENTO : atribuir atendente
    ABERTO --> CANCELADO
    EM_ATENDIMENTO --> AGUARDANDO_CLIENTE
    EM_ATENDIMENTO --> RESOLVIDO
    EM_ATENDIMENTO --> CANCELADO
    AGUARDANDO_CLIENTE --> EM_ATENDIMENTO
    AGUARDANDO_CLIENTE --> CANCELADO
    RESOLVIDO --> EM_ATENDIMENTO : reabrir
    RESOLVIDO --> FECHADO : avaliação ou fechamento
    FECHADO --> [*]
    CANCELADO --> [*]
```

🖼️ Imagem PNG: [`imagens/7-estados-chamado.png`](imagens/7-estados-chamado.png)
