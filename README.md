# 🛠️ Gerenciador de Chamados — Manutenção e Vendas

[![CI](https://github.com/PedroDev-tech01/Gerenciador-De-Chamados/actions/workflows/ci.yml/badge.svg)](https://github.com/PedroDev-tech01/Gerenciador-De-Chamados/actions/workflows/ci.yml)

API REST para **abrir, acompanhar e avaliar chamados** de manutenção (hardware, software, rede e predial) e de vendas (orçamento, negociação, pós-venda e troca).
O projeto foi desenvolvido para a disciplina de **Padrões de Projeto (M2 — 5B ES)**.

![Java](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen) ![MongoDB](https://img.shields.io/badge/MongoDB-7-green) ![JWT](https://img.shields.io/badge/Auth-JWT-blue)

## 👥 Integrantes

| Nome | RA | GitHub |
|---|---|---|
| _Integrante 1_ | _RA_ | _@usuario_ |
| _Integrante 2_ | _RA_ | _@usuario_ |
| _Integrante 3_ | _RA_ | _@usuario_ |

---

## Sumário

1. [Critérios de avaliação → onde estão no projeto](#-critérios-de-avaliação--onde-estão-no-projeto)
2. [Funcionalidades](#-funcionalidades)
3. [Como executar](#-como-executar)
4. [Arquitetura](#-arquitetura)
5. [Entidades e relacionamentos](#-entidades-e-relacionamentos)
6. [Padrões de projeto](#-padrões-de-projeto)
7. [SOLID](#-solid)
8. [Calistenia de Objetos](#-calistenia-de-objetos)
9. [API REST](#-api-rest)
10. [Segurança](#-segurança)
11. [Testes](#-testes)
12. [Deploy](#-deploy)
13. [Diagramas](#-diagramas)

---

## ✅ Critérios de avaliação → onde estão no projeto

| Critério | Onde ver |
|---|---|
| **Decorator (sem framework)** | [`decorator/`](src/main/java/umc/devapp/gerenciadorChamados/decorator): `PrazoSla`, `PrazoSlaDecorator` e 4 decorators concretos, empilhados com `new` em `PrazoSlaFactory` |
| Demais Designs (do material da disciplina) | **Builder** (`ChamadoBuilder`), **Command + Factory** (`command/`), **DIP** nas notificações (`notificacao/`), **Strategy**, **State**, Template Method, Repository (DAO) e DTO |
| SOLID | [Seção SOLID](#-solid) |
| Calistenia de Objetos | [Seção Calistenia](#-calistenia-de-objetos) |
| Testes unitários automatizados | [`src/test`](src/test/java/umc/devapp/gerenciadorChamados): **110+ testes** no padrão **AAA**, com cenário **positivo e negativo para cada método dos Services**, testes de **repository** com banco embutido (perfil `test`) e JaCoCo |
| GitHub + README | Este arquivo, além da CI em [`.github/workflows/ci.yml`](.github/workflows/ci.yml) |
| Padrões REST API | [`docs/ENDPOINTS.md`](docs/ENDPOINTS.md) (url, verbo HTTP e retorno, como na aula): recursos no plural, códigos HTTP corretos, `Location`, paginação, sub-recursos, **404 para id inexistente** e erros RFC 7807 |
| Relacionamentos 1:1 e 1:n | [Seção Entidades](#-entidades-e-relacionamentos) |
| Diagramas de Classes e de Sequência | [`docs/diagramas.drawio`](docs/diagramas.drawio) (draw.io, uma aba por diagrama): **3 de classes** (entidades, camadas/DTOs, padrões) e **5 de sequência** no formato da Aula10 (Ator → Boundary → Control → Entity → Boundary, mensagens numeradas) |
| Entidade com 10+ atributos | `Chamado` tem **18 atributos** |
| ⭐ Bônus NoSQL | MongoDB com Spring Data, incluindo índices únicos e consultas com filtros |
| ⭐ Bônus Segurança | Spring Security, JWT, BCrypt, perfis, CORS e erros sem stack trace |
| ⭐ Bônus Deploy | Dockerfile multi-stage, Docker Compose, health check, CI e [guia de deploy](#-deploy) |

---

## ✨ Funcionalidades

- 🖥️ **Tela web** (site) com painel de indicadores, lista com filtros, detalhe do chamado, clientes e atendentes. Fica em `src/main/resources/static`, feita em HTML/CSS/JavaScript puro e consumindo a própria API REST.
- 📊 **Indicadores** (`GET /api/chamados/indicadores`): total por status e chamados atrasados.
- 🧪 **Dados de demonstração** criados automaticamente na primeira execução.
- 🔐 **Login** com usuário e senha, que devolve um token **JWT** (perfis ADMIN e ATENDENTE).
- 👤 **Clientes**: CRUD com validação real de **CPF/CNPJ**, e-mail e telefone. A exclusão é lógica.
- 🧑‍🔧 **Atendentes**: técnicos (manutenção) e vendedores (vendas).
- 📨 **Abertura de chamado** montada com **Builder**, com **protocolo** (`CH20261125-A1B2C3`) e **prazo de SLA automático**.
- ⏱️ **SLA combinável (Decorator)**: prioridade → vendas (−25%) → VIP (−50%) → fim de semana (+dias) → mínimo de 2h.
- 🎯 **Atribuição automática** (Strategy): escolhe o atendente da especialidade certa com **menos chamados ativos**.
- 🔄 **Ações do chamado** (Command + Factory): iniciar atendimento, aguardar cliente, resolver, reabrir, fechar e cancelar. A API devolve em cada chamado a lista de **ações permitidas** naquele momento (State).
- 📣 **Aviso ao cliente** pelo canal que ele escolheu — e-mail, WhatsApp ou SMS (DIP: o serviço depende só da interface `ServicoNotificacao`).
- 💬 **Histórico de interações** de cada chamado.
- ⭐ **Avaliação** (nota de 1 a 5) que **fecha o chamado**. É permitida uma única avaliação por chamado.
- 🔎 **Consultas paginadas** com filtros por status, tipo e prioridade, além da indicação de chamados **atrasados**.

---

## 🚀 Como executar

### Opção 1 — VS Code (recomendado: sem Docker e sem instalar banco)

Passo a passo completo em [`COMO-RODAR.md`](COMO-RODAR.md). Resumo:

1. Dê dois cliques em **`gerenciador-chamados.code-workspace`** e instale as extensões recomendadas (Extension Pack for Java).
2. Em **Run and Debug**, escolha **▶ Rodar o sistema**.
3. Abra **<http://localhost:8080>**. O sistema já vem com dados de exemplo.

No perfil Maven padrão (`local`), um **MongoDB embutido** (Flapdoodle) sobe sozinho junto com a aplicação.

### Opção 2 — Docker (produção / deploy)

```bash
docker compose up --build
```

O Dockerfile compila com `-P producao` (sem banco embutido) e conecta no MongoDB do Compose.

### Endereços

| O quê | Endereço |
|---|---|
| 🖥️ Tela do sistema (site) | <http://localhost:8080> |
| 📘 Swagger (testar a API) | <http://localhost:8080/swagger-ui.html> |
| ❤️ Health check | <http://localhost:8080/actuator/health> |

### Usuários iniciais

| Login | Senha (padrão de desenvolvimento) | Perfil |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `atendente` | `atendente123` | ATENDENTE |

> ⚠️ Em produção, troque as senhas e o segredo do JWT pelas variáveis de ambiente (veja [`.env.example`](.env.example)).

### Roteiro de demonstração

O arquivo [`api.http`](api.http) traz **15 requisições em ordem**: login, cadastros, abertura, atribuição, interação, erros esperados (401, 409 e 422), resolução e avaliação.
Ele funciona com a extensão *REST Client* do VS Code ou direto no IntelliJ.
Se preferir, use o Swagger: chame `POST /api/auth/token`, clique em **Authorize** e cole o token.

---

## 🏗️ Arquitetura

```
src/main/java/umc/devapp/gerenciadorChamados    ← mesmo padrão de pacotes das aulas (umc.devapp.<projeto>)
├── configuration/   ← beans, Swagger e dados de demonstração
├── controller/      ← controllers REST e tratamento de erros (ManipuladorDeErros)
├── dto/             ← records de entrada (Request) e saída (Response)
├── entity/          ← Chamado, Cliente, Atendente, Avaliacao, Interacao(ões), ChamadoBuilder, enums
│   └── valor/       ← Value Objects: Email, Telefone, Documento, Protocolo, Nota
├── repository/      ← Spring Data MongoDB (papel do DAO)
├── service/         ← regras de uso: ChamadoService, AtribuicaoService, ClienteService, AtendenteService
├── decorator/       ← DECORATOR do prazo de SLA
├── strategy/        ← STRATEGY de escolha do atendente
├── command/         ← COMMAND + FACTORY das ações do chamado
├── notificacao/     ← DIP: ServicoNotificacao + EmailService / WhatsAppService / SmsService
├── security/        ← Spring Security, JWT e usuários
└── exception/       ← exceções de negócio (422, 404, 409)

src/main/resources/static     ← tela web (index.html, css/, js/)
src/test/resources/application-test.properties  ← perfil de testes
```

Fluxo das camadas (MVC da Aula05): **controller → service → repository**, com **DTOs** na entrada e na saída.
As entidades não têm setters: o estado só muda por métodos de negócio, por isso as regras são testadas com JUnit puro.

---

## 🗂️ Entidades e relacionamentos

![Classes: entidades e relacionamentos](docs/imagens/1-classes-entidades.png)

| Relacionamento | Tipo | No código (referência entre objetos, como na Aula09) | Endpoint |
|---|---|---|---|
| Chamado → Avaliação | **1:1** | atributo `Avaliacao avaliacao` dentro do `Chamado` | `GET/POST /api/chamados/{id}/avaliacao` |
| Cliente → Chamado | **1:n** | `Chamado.cliente` (objeto `Cliente`) e `Cliente.listarChamados()` | `GET /api/clientes/{id}/chamados` |
| Atendente → Chamado | **1:n** | `Chamado.atendente` (objeto `Atendente`) | `GET /api/atendentes/{id}/chamados` |
| Chamado → Interação | **1:n** | coleção de primeira classe `Interacoes` (composição) | `GET/POST /api/chamados/{id}/interacoes` |

**Chamado (18 atributos):** `id`, `protocolo`, `titulo`, `descricao`, `tipo`, `categoria`, `prioridade`, `status`, `cliente`, `atendente`, `localAtendimento`, `valorEstimado`, `dataAbertura`, `prazoAtendimento`, `dataAtualizacao`, `dataFechamento`, `interacoes`, `avaliacao`.

---

## 🧩 Padrões de projeto

### Decorator — cálculo do SLA (obrigatório, sem framework)

O prazo de atendimento depende de várias regras que se combinam. Em vez de um método cheio de `if`, cada regra é um **decorator** que envolve a anterior:

```
PrazoMinimo( FimDeSemana( ClienteVip( VendasPrioritarias( PrazoPorPrioridade ))))
```

```java
// PrazoSlaFactory.java — montagem manual, sem Spring, sem AOP, sem anotações
PrazoSla prazo = new PrazoPorPrioridade();          // BAIXA 72h | MEDIA 48h | ALTA 24h | CRITICA 4h
prazo = new VendasPrioritariasDecorator(prazo);     // vendas: −25%
prazo = new ClienteVipDecorator(prazo);             // VIP: −50%
prazo = new FimDeSemanaDecorator(prazo);            // sábado +2 dias, domingo +1 dia
return new PrazoMinimoDecorator(prazo, Duration.ofHours(2)); // piso de 2h
```

| Papel no padrão | Classe |
|---|---|
| Componente | `PrazoSla` (interface) |
| Componente concreto | `PrazoPorPrioridade` |
| Decorator abstrato | `PrazoSlaDecorator`: guarda o `envolvido`, delega e depois chama `ajustar()` (Template Method) |
| Decorators concretos | `VendasPrioritariasDecorator`, `ClienteVipDecorator`, `FimDeSemanaDecorator`, `PrazoMinimoDecorator` |

**Exemplo:** chamado de vendas, prioridade ALTA, cliente VIP, aberto numa quarta → 24h × 0,75 ÷ 2 = **9h**.
Uma regra nova (por exemplo, feriados) entra como mais um decorator, **sem mexer nas classes existentes**.

### Builder — montagem do chamado (interface fluente, Aula06)

```java
Chamado chamado = new ChamadoBuilder()
        .comTitulo("Impressora não liga")
        .comDescricao("Não liga desde ontem")
        .comTipo(TipoChamado.MANUTENCAO)
        .comCategoria(Categoria.HARDWARE)
        .comPrioridade(Prioridade.ALTA)
        .doCliente(cliente)
        .comPrazoAtendimento(prazo)
        .constroi();          // valida tudo no construtor do Chamado
```

### Command + Factory — ações do chamado

Como no exemplo `ICommand` / `CadastrarVeiculoAction` da aula: cada ação é uma classe que implementa `ICommand`, e a `AcaoChamadoFactory` escolhe a classe pelo nome que vem na URL (`POST /api/chamados/{id}/acoes/resolver`). Assim o controller não tem nenhum `if`/`switch` por ação.

| Nome na URL | Classe |
|---|---|
| `iniciar-atendimento` | `IniciarAtendimentoAction` |
| `aguardar-cliente` | `AguardarClienteAction` |
| `resolver` | `ResolverChamadoAction` |
| `reabrir` | `ReabrirChamadoAction` |
| `fechar` | `FecharChamadoAction` |
| `cancelar` | `CancelarChamadoAction` |

### DIP — notificação ao cliente

Igual ao `ProcessadorDePedido` da aula: `NotificadorDeChamado` recebe pelo construtor uma fábrica de `ServicoNotificacao` e não conhece as classes concretas (`EmailService`, `WhatsAppService`, `SmsService`). Para adicionar Telegram, basta criar mais uma implementação.

### State — fluxo do status

`StatusChamado` é um enum em que **cada constante declara para onde pode ir**. Uma ação fora do fluxo (por exemplo, fechar um chamado em atendimento) é recusada com `TransicaoStatusInvalidaException` (HTTP 422).

### Strategy — escolha do atendente

`EstrategiaAtribuicao` define o contrato e `AtribuicaoPorMenorCarga` é a implementação atual. Outras regras, como rodízio ou região, podem ser implementadas sem tocar no `AtribuicaoService`.

### Outros

- **Factory Method**: `PrazoSlaFactory` (monta a pilha de decorators), `AcaoChamadoFactory` e `ServicoNotificacaoFactory`.
- **Repository / DAO** (Spring Data MongoDB), incluindo um fragmento customizado para a consulta com filtros (`ChamadoConsultaRepositoryImpl`).
- **DTO** (records em `dto/`): a API nunca expõe as entidades diretamente.
- **Value Object**: `Email`, `Telefone`, `Documento`, `Protocolo` e `Nota` validam a si mesmos.

---

## 🧱 SOLID

| Princípio | Aplicação |
|---|---|
| **S** — Responsabilidade única | Um service por caso de uso: `ChamadoService` (ciclo de vida), `AtribuicaoService` (atribuição), `ClienteService` e `AtendenteService`. Cada decorator cuida de **uma** regra de SLA e cada Command de **uma** ação |
| **O** — Aberto/Fechado | Novas regras de SLA são novos decorators, novas ações são novos Commands, novos canais de aviso são novas implementações de `ServicoNotificacao` |
| **L** — Substituição de Liskov | Qualquer `PrazoSla` (base ou decorado) pode substituir outro, e o mesmo vale para qualquer `EstrategiaAtribuicao`. Os testes usam até lambdas no lugar do componente |
| **I** — Segregação de interfaces | Interfaces pequenas: `PrazoSla` tem 1 método e `EstrategiaAtribuicao` tem 1 método. A consulta com filtros fica num fragmento separado (`ChamadoConsultaRepository`) |
| **D** — Inversão de dependência | Os services dependem de abstrações (`EstrategiaAtribuicao`, `PrazoSla`, `ServicoNotificacao`, `ICommand`, repositórios e `Clock`) injetadas pelo construtor |

---

## 🤸 Calistenia de Objetos

| Regra | Como foi aplicada |
|---|---|
| 1. Um nível de indentação por método | Os métodos do domínio têm no máximo um nível. A lógica foi quebrada em métodos privados (`iniciarAtendimentoSeAberto`, `registrar`...) |
| 2. Não use `else` | **Nenhum `else` no projeto**. Usamos *guard clauses* (`RegraNegocioException.exigir(...)`, retorno antecipado) e polimorfismo (State, Decorator) |
| 3. Encapsule primitivos e strings | `Email`, `Telefone`, `Documento` (com dígitos verificadores), `Protocolo` e `Nota` |
| 4. Coleções de primeira classe | `Interacoes` encapsula a `List<Interacao>` e é imutável |
| 5. Um ponto por linha | Respeitado no domínio. Ficam de fora as APIs fluentes (streams, builders do Spring), onde a cadeia é idiomática |
| 6. Não abrevie | Nomes completos: `prazoAtendimento`, `chamadosAtivos`, `relogio`, `paginacao`... |
| 7. Entidades pequenas | Classes curtas e focadas. A maior é `Chamado`, por concentrar o ciclo de vida da entidade principal |
| 8. No máximo duas variáveis de instância | Seguida nos decorators, nos commands, nas factories, nos value objects e nas estratégias. **Exceção consciente:** as entidades persistidas (a especificação exige 10+ atributos) |
| 9. Sem getters/setters | **Não há setters**: o estado só muda por métodos de negócio (`atribuirA`, `alterarStatus`, `registrarInteracao`, `desativar`). Os getters existem apenas para montar os DTOs de resposta |

---

## 🌐 API REST

Base: `/api` · Documentação interativa: `/swagger-ui.html` · **Especificação completa com exemplos de JSON: [`docs/ENDPOINTS.md`](docs/ENDPOINTS.md)** · Todas as rotas, exceto o login, exigem `Authorization: Bearer <token>`.

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/auth/token` | Login e devolução do JWT | 200 |
| POST | `/clientes` | Cadastra cliente | **201** + `Location` |
| GET | `/clientes?page=&size=&sort=` | Lista paginada | 200 |
| GET | `/clientes/{id}` | Consulta | 200 |
| PUT | `/clientes/{id}` | Atualiza | 200 |
| DELETE | `/clientes/{id}` | Desativa (ADMIN) | **204** |
| GET | `/clientes/{id}/chamados` | Chamados do cliente (1:n) | 200 |
| POST | `/atendentes` | Cadastra atendente (ADMIN) | 201 |
| GET | `/atendentes`, `/atendentes/{id}` | Consultas | 200 |
| DELETE | `/atendentes/{id}` | Desativa (ADMIN) | 204 |
| GET | `/atendentes/{id}/chamados` | Chamados do atendente (1:n) | 200 |
| POST | `/chamados` | Abre chamado | 201 |
| GET | `/chamados?status=&tipo=&prioridade=` | Lista com filtros e paginação | 200 |
| GET | `/chamados/indicadores` | Totais por status e atrasados | 200 |
| GET | `/chamados/{id}` | Consulta | 200 |
| POST | `/chamados/{id}/acoes/{acao}` | Executa uma ação (Command) com observação opcional | 200 |
| POST | `/chamados/{id}/atribuicao` | Atribui atendente (vazio = automático) | 200 |
| GET / POST | `/chamados/{id}/interacoes` | Histórico (1:n) | 200 / 201 |
| GET / POST | `/chamados/{id}/avaliacao` | Avaliação (1:1) | 200 / 201 |

**Códigos de erro**, sempre no formato `application/problem+json` (RFC 7807):

| Código | Quando |
|---|---|
| 400 | Corpo inválido (com a lista dos campos com erro) |
| 401 | Sem token, token inválido ou login incorreto |
| 403 | Perfil sem permissão (por exemplo, ATENDENTE tentando cadastrar atendente) |
| 404 | Id inexistente ou ação inexistente |
| 409 | Duplicidade (e-mail, CPF/CNPJ, matrícula ou segunda avaliação) |
| 422 | Regra de negócio violada (transição de status inválida, categoria incompatível...) |

```json
{
  "type": "about:blank",
  "title": "Regra de negócio violada",
  "status": 422,
  "detail": "Não é permitido mudar o chamado de ABERTO para RESOLVIDO.",
  "instance": "/api/chamados/9f1c.../acoes/resolver"
}
```

---

## 🔒 Segurança

- **Spring Security** stateless com **JWT** (HMAC-SHA256), com validade configurável (padrão: 8h).
- Senhas guardadas com **BCrypt**. Nenhuma senha fica em texto puro no banco.
- **Autorização por perfil**: só ADMIN cadastra atendentes e faz exclusões.
- O **autor das interações vem do token**, não do corpo da requisição, o que impede alguém de se passar por outra pessoa.
- **Validação de entrada** em duas camadas: Bean Validation nos DTOs e Value Objects no domínio.
- **Erros sem stack trace** nem detalhes internos (`server.error.include-stacktrace: never`).
- **CORS** restrito às origens configuradas.
- **Segredos por variável de ambiente**: a aplicação não sobe se o segredo do JWT tiver menos de 32 caracteres.
- A imagem Docker roda com **usuário sem privilégios** (não root).
- CSRF fica desabilitado **de propósito**: a API não usa cookies de sessão, só o cabeçalho `Authorization`.

---

## 🧪 Testes

```bash
mvn test
# relatório de cobertura: target/site/jacoco/index.html
```

Todos seguem o padrão **AAA** (Arrange, Act, Assert — comentado em cada teste). Nos **Services há um cenário positivo e um negativo para cada método**, como pedido em aula.

| Camada | Arquivos | O que testa |
|---|---|---|
| Entidades e padrões (JUnit puro) | `ChamadoTest`, `ChamadoBuilderTest`, `PrazoSlaDecoratorTest`, `StatusChamadoTest`, `AcaoChamadoFactoryTest`, `NotificadorDeChamadoTest`, `InteracoesTest`, `ObjetosDeValorTest`, `AtribuicaoPorMenorCargaTest` | Builder, cada decorator e a pilha completa, Commands, DIP, transições de status, CPF/CNPJ |
| Services (Mockito) | `ChamadoServiceTest`, `AtribuicaoServiceTest`, `ClienteServiceTest`, `AtendenteServiceTest` | Positivo + negativo por método: 404, 409, 422, nada salvo quando dá erro |
| Repository (banco embutido, perfil `test`) | `ChamadoRepositoryTest`, `ClienteRepositoryTest` | Consultas, filtros e os relacionamentos gravados e lidos do banco |
| Controller (MockMvc) | `ChamadoControllerTest`, `AtendenteControllerTest` | Códigos HTTP (201, 400, 401, 403, 404 e 422), `Location`, autor vindo do token, perfis |

O **relógio é injetado** (`java.time.Clock`), então os testes de prazo e de fim de semana são determinísticos.

---

## ☁️ Deploy

### Render + MongoDB Atlas (gratuito)

1. Crie um cluster gratuito no [MongoDB Atlas](https://www.mongodb.com/atlas) e copie a *connection string*.
2. No [Render](https://render.com), crie um **Web Service** a partir deste repositório. O Render detecta o `Dockerfile` sozinho.
3. Configure as variáveis de ambiente:

   | Variável | Exemplo |
   |---|---|
   | `MONGODB_URI` | `mongodb+srv://usuario:senha@cluster.mongodb.net/chamados` |
   | `JWT_SEGREDO` | 32+ caracteres aleatórios |
   | `ADMIN_SENHA` / `ATENDENTE_SENHA` | senhas fortes |
   | `CORS_ORIGENS` | URL do front-end, se houver |

4. Em *Health Check Path*, use `/actuator/health`.

A porta é lida da variável `PORT`, que o Render, o Railway e o Heroku definem automaticamente.

### Esteira de CI

A cada `push` na `main`, o GitHub Actions **compila, roda todos os testes, publica a cobertura e valida a imagem Docker**. Um segundo job **sobe o sistema de verdade** e testa o fluxo completo pela API (login, abrir, atribuir, ações, avaliar, 401/403/409/422).

---

## 📐 Diagramas

Arquivo editável do **draw.io** em [`docs/diagramas.drawio`](docs/diagramas.drawio) (uma aba por diagrama; abra em [app.diagrams.net](https://app.diagrams.net)). Explicação em [`docs/diagramas.md`](docs/diagramas.md) e imagens PNG em [`docs/imagens`](docs/imagens).

### Classes — entidades e relacionamentos
![Classes: entidades](docs/imagens/1-classes-entidades.png)

### Classes — camadas (Controller, Service, Repository e DTOs)
![Classes: camadas](docs/imagens/2-classes-camadas.png)

### Classes — padrões de projeto
![Classes: padrões](docs/imagens/3-classes-padroes.png)

### Sequência — abrir chamado
![Sequência: abrir chamado](docs/imagens/4-sequencia-abrir-chamado.png)

### Sequência — atribuir atendente
![Sequência: atribuição](docs/imagens/5-sequencia-atribuicao.png)

### Sequência — executar ação (resolver)
![Sequência: ação](docs/imagens/6-sequencia-acao.png)

### Sequência — avaliar chamado (1:1)
![Sequência: avaliação](docs/imagens/7-sequencia-avaliacao.png)

### Sequência — login com JWT
![Sequência: login](docs/imagens/8-sequencia-login.png)

### Estados — ciclo de vida do chamado
![Estados do chamado](docs/imagens/9-estados-chamado.png)

A proposta de funcionalidades apresentada ao professor está em [`docs/PROPOSTA.md`](docs/PROPOSTA.md).
