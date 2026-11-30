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
| **Decorator (sem framework)** | [`dominio/sla`](src/main/java/br/com/chamados/dominio/sla): `PrazoSla`, `PrazoSlaDecorator` e 4 decorators concretos, empilhados com `new` em `PrazoSlaFactory` |
| Demais Designs | State (`StatusChamado`), Strategy (`EstrategiaAtribuicao`), Factory (`ChamadoFactory`), Template Method, Repository e DTO |
| SOLID | [Seção SOLID](#-solid) |
| Calistenia de Objetos | [Seção Calistenia](#-calistenia-de-objetos) |
| Testes unitários automatizados | [`src/test`](src/test/java/br/com/chamados): **60+ testes** (JUnit 5, Mockito, MockMvc) + cobertura com JaCoCo |
| GitHub + README | Este arquivo, além da CI em [`.github/workflows/ci.yml`](.github/workflows/ci.yml) |
| Padrões REST API | [Seção API REST](#-api-rest): recursos no plural, verbos e códigos HTTP corretos, `Location`, paginação, sub-recursos e erros no formato RFC 7807 |
| Relacionamentos 1:1 e 1:n | [Seção Entidades](#-entidades-e-relacionamentos) |
| Diagramas de Classes e de Sequência | [`docs/diagramas.md`](docs/diagramas.md): 2 de classes, 4 de sequência e 1 de estados |
| Entidade com 10+ atributos | `Chamado` tem **17 atributos** |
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
- 📨 **Abertura de chamado** com **protocolo** (`CH20261125-A1B2C3`) e **prazo de SLA automático**.
- ⏱️ **SLA combinável (Decorator)**: prioridade → vendas (−25%) → VIP (−50%) → fim de semana (+dias) → mínimo de 2h.
- 🎯 **Atribuição automática** (Strategy): escolhe o atendente da especialidade certa com **menos chamados ativos**.
- 🔄 **Fluxo de status** (State): transições inválidas são recusadas.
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
src/main/java/br/com/chamados
├── dominio/                 ← regras de negócio em Java puro (sem Spring)
│   ├── modelo/              ← Chamado, Cliente, Atendente, Avaliacao, Interacao(ões), enums, ChamadoFactory
│   ├── valor/               ← Value Objects: Email, Telefone, Documento, Protocolo, Nota
│   ├── sla/                 ← DECORATOR do prazo de atendimento
│   ├── atribuicao/          ← STRATEGY de escolha do atendente
│   └── excecao/             ← RegraNegocioException
├── aplicacao/               ← casos de uso (services), um por responsabilidade
├── api/                     ← controllers REST, DTOs e tratamento de erros
└── infraestrutura/
    ├── persistencia/        ← repositórios Spring Data MongoDB
    ├── seguranca/           ← Spring Security, JWT e usuários
    └── config/              ← liga o domínio ao Spring, Swagger e dados de demonstração

src/main/resources/static     ← tela web (index.html, css/, js/)
```

A dependência vai sempre **de fora para dentro**: `api → aplicacao → dominio`.
O domínio não conhece Spring, HTTP nem MongoDB. As únicas exceções são as anotações de mapeamento (`@Document`, `@Id`), que não carregam comportamento.
Por isso as regras de negócio são testadas com JUnit puro, sem subir o Spring.

---

## 🗂️ Entidades e relacionamentos

```mermaid
erDiagram
    CLIENTE ||--o{ CHAMADO : "solicita (1:n)"
    ATENDENTE ||--o{ CHAMADO : "atende (1:n)"
    CHAMADO ||--|{ INTERACAO : "histórico (1:n)"
    CHAMADO ||--o| AVALIACAO : "avaliado por (1:1)"
```

| Relacionamento | Tipo | Implementação no MongoDB | Endpoint |
|---|---|---|---|
| Cliente → Chamado | **1:n** | referência `clienteId` com índice | `GET /api/clientes/{id}/chamados` |
| Atendente → Chamado | **1:n** | referência `atendenteId` com índice | `GET /api/atendentes/{id}/chamados` |
| Chamado → Interação | **1:n** | documentos embutidos (composição), encapsulados na coleção de primeira classe `Interacoes` | `GET/POST /api/chamados/{id}/interacoes` |
| Chamado → Avaliação | **1:1** | coleção própria com **índice único** em `chamadoId`. O banco impede uma 2ª avaliação, e o serviço devolve 409 | `GET/POST /api/chamados/{id}/avaliacao` |

**Chamado (17 atributos):** `id`, `protocolo`, `titulo`, `descricao`, `tipo`, `categoria`, `prioridade`, `status`, `clienteId`, `atendenteId`, `localAtendimento`, `valorEstimado`, `dataAbertura`, `prazoAtendimento`, `dataAtualizacao`, `dataFechamento`, `interacoes`.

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

### State — fluxo do status

`StatusChamado` é um enum em que **cada constante declara para onde pode ir**. `irPara()` recusa transições inválidas (por exemplo, ABERTO → RESOLVIDO) com `TransicaoStatusInvalidaException` (HTTP 422).

### Strategy — escolha do atendente

`EstrategiaAtribuicao` define o contrato e `AtribuicaoPorMenorCarga` é a implementação atual. Outras regras, como rodízio ou região, podem ser implementadas sem tocar no `AtribuicaoService`.

### Factory

- `ChamadoFactory`: concentra as regras de criação (cliente ativo, categoria compatível com o tipo, protocolo e SLA).
- `PrazoSlaFactory`: monta a pilha de decorators.

### Outros

- **Repository** (Spring Data MongoDB), incluindo um fragmento customizado para a consulta com filtros (`ChamadoConsultaRepositoryImpl`).
- **DTO** (records em `api/dto`): a API nunca expõe as entidades diretamente.
- **Value Object**: `Email`, `Telefone`, `Documento`, `Protocolo` e `Nota` validam a si mesmos.

---

## 🧱 SOLID

| Princípio | Aplicação |
|---|---|
| **S** — Responsabilidade única | Um service por caso de uso: `ChamadoService` (ciclo de vida), `AtribuicaoService` (atribuição), `AvaliacaoService` (avaliação), `ClienteService` e `AtendenteService`. Cada decorator cuida de **uma** regra de SLA |
| **O** — Aberto/Fechado | Novas regras de SLA são novos decorators. Novas formas de atribuição são novas estratégias. Novos status só exigem mudar o enum State |
| **L** — Substituição de Liskov | Qualquer `PrazoSla` (base ou decorado) pode substituir outro, e o mesmo vale para qualquer `EstrategiaAtribuicao`. Os testes usam até lambdas no lugar do componente |
| **I** — Segregação de interfaces | Interfaces pequenas: `PrazoSla` tem 1 método e `EstrategiaAtribuicao` tem 1 método. A consulta com filtros fica num fragmento separado (`ChamadoConsultaRepository`) |
| **D** — Inversão de dependência | Os services dependem de abstrações (`EstrategiaAtribuicao`, `PrazoSla`, repositórios e `Clock`) injetadas pelo construtor. O domínio não depende do Spring |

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
| 8. No máximo duas variáveis de instância | Seguida nos decorators, na factory, nos value objects e nas estratégias. **Exceção consciente:** as entidades persistidas (a especificação exige 10+ atributos) |
| 9. Sem getters/setters | **Não há setters**: o estado só muda por métodos de negócio (`atribuirA`, `alterarStatus`, `registrarInteracao`, `desativar`). Os getters existem apenas para montar os DTOs de resposta |

---

## 🌐 API REST

Base: `/api` · Documentação interativa: `/swagger-ui.html` · Todas as rotas, exceto o login, exigem `Authorization: Bearer <token>`.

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
| PATCH | `/chamados/{id}/status` | Muda status (com observação opcional) | 200 |
| POST | `/chamados/{id}/atribuicao` | Atribui atendente (vazio = automático) | 200 |
| GET / POST | `/chamados/{id}/interacoes` | Histórico (1:n) | 200 / 201 |
| GET / POST | `/chamados/{id}/avaliacao` | Avaliação (1:1) | 200 / 201 |

**Códigos de erro**, sempre no formato `application/problem+json` (RFC 7807):

| Código | Quando |
|---|---|
| 400 | Corpo inválido (com a lista dos campos com erro) |
| 401 | Sem token, token inválido ou login incorreto |
| 403 | Perfil sem permissão (por exemplo, ATENDENTE tentando cadastrar atendente) |
| 404 | Recurso não existe |
| 409 | Duplicidade (e-mail, CPF/CNPJ, matrícula ou segunda avaliação) |
| 422 | Regra de negócio violada (transição de status inválida, categoria incompatível...) |

```json
{
  "type": "about:blank",
  "title": "Regra de negócio violada",
  "status": 422,
  "detail": "Não é permitido mudar o chamado de ABERTO para RESOLVIDO.",
  "instance": "/api/chamados/9f1c.../status"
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

| Camada | Arquivos | O que testa |
|---|---|---|
| Domínio (JUnit puro) | `PrazoSlaDecoratorTest`, `StatusChamadoTest`, `ChamadoTest`, `ChamadoFactoryTest`, `InteracoesTest`, `ObjetosDeValorTest`, `AtribuicaoPorMenorCargaTest` | Cada decorator isolado e a pilha completa, transições de status, regras do chamado, CPF/CNPJ e a estratégia de atribuição |
| Aplicação (Mockito) | `ChamadoServiceTest`, `AtribuicaoServiceTest`, `AvaliacaoServiceTest`, `ClienteServiceTest` | Casos de uso com repositórios simulados, conflitos (409) e o relacionamento 1:1 |
| API (MockMvc) | `ChamadoControllerTest`, `AtendenteControllerTest` | Códigos HTTP (201, 400, 401, 403, 404 e 422), cabeçalho `Location`, autor vindo do token e autorização por perfil |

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

A cada `push` na `main`, o GitHub Actions **compila, roda todos os testes, publica a cobertura e valida a imagem Docker**.

---

## 📐 Diagramas

Versão editável (Mermaid) em [`docs/diagramas.md`](docs/diagramas.md). Imagens PNG em [`docs/imagens`](docs/imagens).

### Diagrama de classes — entidades e relacionamentos
![Diagrama de classes do domínio](docs/imagens/1-classes-dominio.png)

### Diagrama de classes — padrões de projeto (Decorator, Strategy, Factory)
![Diagrama de classes dos padrões](docs/imagens/2-classes-padroes.png)

### Diagrama de sequência — abrir chamado
![Sequência: abrir chamado](docs/imagens/3-sequencia-abrir-chamado.png)

### Diagrama de sequência — atribuição automática
![Sequência: atribuição](docs/imagens/4-sequencia-atribuicao.png)

### Diagrama de sequência — avaliação (1:1)
![Sequência: avaliação](docs/imagens/5-sequencia-avaliacao.png)

### Diagrama de sequência — login com JWT
![Sequência: login](docs/imagens/6-sequencia-login.png)

### Diagrama de estados — fluxo do chamado
![Estados do chamado](docs/imagens/7-estados-chamado.png)

A proposta de funcionalidades apresentada ao professor está em [`docs/PROPOSTA.md`](docs/PROPOSTA.md).
