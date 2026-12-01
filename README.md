# Gerenciador de Chamados

Sistema para abrir e acompanhar chamados de manutenção (hardware, software, rede e predial) e de vendas (orçamento, negociação, pós-venda e troca).
Trabalho da disciplina de Padrões de Projeto (5B ES).

Feito em Java 21 com Spring Boot 3.5, MongoDB e Spring Security.

## Sumário

1. [Como rodar](#1-como-rodar)
2. [O sistema](#2-o-sistema)
3. [Decorator](#3-decorator)
4. [Outros padrões de projeto](#4-outros-padrões-de-projeto)
5. [SOLID](#5-solid)
6. [Calistenia de Objetos](#6-calistenia-de-objetos)
7. [Testes automatizados](#7-testes-automatizados)
8. [API REST](#8-api-rest)
9. [Relacionamentos](#9-relacionamentos)
10. [Diagramas de classes e de sequência](#10-diagramas-de-classes-e-de-sequência)
11. [Banco NoSQL (MongoDB)](#11-banco-nosql-mongodb)
12. [Segurança (Spring Security)](#12-segurança-spring-security)

## 1. Como rodar

Precisa do IntelliJ e do Java 21. Não precisa instalar banco: o MongoDB sobe embutido junto com o sistema.

1. No IntelliJ, clique em Clone Repository e cole o endereço deste repositório.
2. Se pedir o JDK, vá em File > Project Structure > Project e baixe a versão 21.
3. Rode a classe `GerenciadorChamadosApplication` pelo triângulo verde.
4. Abra http://localhost:8080 no navegador.

- Sistema: http://localhost:8080
- Usuários: `admin` / `admin123` ou `atendente` / `atendente123`
- Documentação da API (Swagger): http://localhost:8080/swagger-ui.html

O sistema já sobe com clientes, atendentes e chamados de exemplo. Na primeira vez ele baixa as bibliotecas e o banco embutido, então precisa de internet e demora um pouco mais.

## 2. O sistema

A entidade principal é o **Chamado**, com 18 atributos: id, protocolo, titulo, descricao, tipo, categoria, prioridade, status, cliente, atendente, localAtendimento, valorEstimado, dataAbertura, prazoAtendimento, dataAtualizacao, dataFechamento, interacoes e avaliacao.

O que dá para fazer:

- Cadastrar clientes e atendentes.
- Abrir chamado. O sistema gera o protocolo e calcula o prazo de atendimento sozinho.
- Atribuir um atendente, escolhido na mão ou automaticamente.
- Executar ações no chamado: iniciar atendimento, aguardar cliente, resolver, reabrir, fechar e cancelar.
- Trocar mensagens no histórico do chamado.
- Avisar o cliente por e-mail, WhatsApp ou SMS.
- Avaliar o atendimento com nota de 1 a 5, o que fecha o chamado.

A lista completa está em [docs/PROPOSTA.md](docs/PROPOSTA.md).

Estrutura do código, em `src/main/java/umc/devapp/gerenciadorChamados`:

```
configuration/   configurações e dados de exemplo
controller/      endpoints da API
dto/             records de entrada e saída
entity/          Chamado, Cliente, Atendente, Avaliacao, Interacao, ChamadoBuilder
repository/      acesso ao banco
service/         regras de negócio
decorator/       Decorator
command/         Command e Factory
strategy/        Strategy
notificacao/     DIP
security/        login e JWT
exception/       erros de negócio
```

## 3. Decorator

Abrir no código: [PrazoSla](src/main/java/umc/devapp/gerenciadorChamados/decorator/PrazoSla.java), [PrazoPorPrioridade](src/main/java/umc/devapp/gerenciadorChamados/decorator/PrazoPorPrioridade.java), [PrazoSlaDecorator](src/main/java/umc/devapp/gerenciadorChamados/decorator/PrazoSlaDecorator.java), [ClienteVipDecorator](src/main/java/umc/devapp/gerenciadorChamados/decorator/ClienteVipDecorator.java), [PrazoSlaFactory](src/main/java/umc/devapp/gerenciadorChamados/decorator/PrazoSlaFactory.java).

Pasta `decorator/`. Calcula o prazo de atendimento do chamado. Cada regra é um decorator que envolve a anterior, sem framework, montados com `new` em `PrazoSlaFactory`:

```java
PrazoSla prazo = new PrazoPorPrioridade();      // BAIXA 72h, MEDIA 48h, ALTA 24h, CRITICA 4h
prazo = new VendasPrioritariasDecorator(prazo); // vendas: 25% a menos
prazo = new ClienteVipDecorator(prazo);         // cliente VIP: metade do prazo
prazo = new FimDeSemanaDecorator(prazo);        // aberto no fim de semana: conta a partir de segunda
return new PrazoMinimoDecorator(prazo, Duration.ofHours(2));
```

| Papel no padrão | Classe |
|---|---|
| Componente (interface) | `PrazoSla` |
| Componente concreto | `PrazoPorPrioridade` |
| Decorator abstrato | `PrazoSlaDecorator` |
| Decorators concretos | `ClienteVipDecorator`, `VendasPrioritariasDecorator`, `FimDeSemanaDecorator`, `PrazoMinimoDecorator` |

Exemplo: chamado de vendas, prioridade ALTA, cliente VIP, aberto numa quarta: 24h x 0,75 / 2 = 9h.

## 4. Outros padrões de projeto

Abrir no código: [ChamadoBuilder](src/main/java/umc/devapp/gerenciadorChamados/entity/ChamadoBuilder.java), [ICommand](src/main/java/umc/devapp/gerenciadorChamados/command/ICommand.java), [ResolverChamadoAction](src/main/java/umc/devapp/gerenciadorChamados/command/ResolverChamadoAction.java), [AcaoChamadoFactory](src/main/java/umc/devapp/gerenciadorChamados/command/AcaoChamadoFactory.java), [EstrategiaAtribuicao](src/main/java/umc/devapp/gerenciadorChamados/strategy/EstrategiaAtribuicao.java), [StatusChamado](src/main/java/umc/devapp/gerenciadorChamados/entity/StatusChamado.java).

| Padrão | Onde | Para que serve |
|---|---|---|
| Builder | `entity/ChamadoBuilder` | Monta o chamado: `new ChamadoBuilder().comTitulo(...).doCliente(...).constroi()` |
| Command | `command/ICommand` e as classes `ResolverChamadoAction`, `FecharChamadoAction` etc. | Cada ação do chamado é uma classe |
| Factory Method | `command/AcaoChamadoFactory`, `notificacao/ServicoNotificacaoFactory`, `decorator/PrazoSlaFactory` | Cria o objeto certo a partir de um nome ou canal |
| Strategy | `strategy/EstrategiaAtribuicao` e `AtribuicaoPorMenorCarga` | Regra que escolhe o atendente com menos chamados |
| State | `entity/StatusChamado` | Cada status define para quais pode ir |
| Repository (DAO) | `repository/` | Acesso ao banco separado das regras |
| DTO | `dto/` (records) | A API não expõe as entidades |
| MVC | `controller`, `service`, `entity` | Camadas separadas |

## 5. SOLID

Abrir no código: [NotificadorDeChamado](src/main/java/umc/devapp/gerenciadorChamados/notificacao/NotificadorDeChamado.java), [ServicoNotificacao](src/main/java/umc/devapp/gerenciadorChamados/notificacao/ServicoNotificacao.java), [ChamadoService](src/main/java/umc/devapp/gerenciadorChamados/service/ChamadoService.java).

| Princípio | No projeto |
|---|---|
| S: responsabilidade única | Cada service cuida de uma parte: `ChamadoService`, `AtribuicaoService`, `ClienteService`, `AtendenteService`. Cada decorator cuida de uma regra e cada command de uma ação. |
| O: aberto para extensão | Regra nova de prazo, ação nova ou canal novo de aviso entram como classes novas, sem mexer nas existentes. |
| L: substituição de Liskov | Qualquer `PrazoSla`, decorado ou não, pode ser usado no lugar de outro. |
| I: interfaces pequenas | `PrazoSla`, `EstrategiaAtribuicao` e `ServicoNotificacao` têm poucos métodos. |
| D: inversão de dependência | `NotificadorDeChamado` depende da interface `ServicoNotificacao`, não de `EmailService`, `WhatsAppService` ou `SmsService`. Tudo chega pelo construtor. |

## 6. Calistenia de Objetos

Abrir no código: [Interacoes](src/main/java/umc/devapp/gerenciadorChamados/entity/Interacoes.java), [Documento](src/main/java/umc/devapp/gerenciadorChamados/entity/valor/Documento.java), [Email](src/main/java/umc/devapp/gerenciadorChamados/entity/valor/Email.java), [Chamado](src/main/java/umc/devapp/gerenciadorChamados/entity/Chamado.java).

- Sem `else` no projeto, só retorno antecipado.
- Entidades sem setters: o estado muda por métodos como `atribuirA`, `alterarStatus` e `avaliar`.
- Dados importantes viraram classes: `Email`, `Telefone`, `Documento` (valida CPF e CNPJ), `Protocolo` e `Nota`, em `entity/valor/`.
- Coleção de primeira classe: o histórico fica em `Interacoes`.
- Nomes completos, sem abreviação, e métodos curtos.

## 7. Testes automatizados

Abrir no código: [ChamadoServiceTest](src/test/java/umc/devapp/gerenciadorChamados/service/ChamadoServiceTest.java), [ChamadoRepositoryTest](src/test/java/umc/devapp/gerenciadorChamados/repository/ChamadoRepositoryTest.java), [PrazoSlaDecoratorTest](src/test/java/umc/devapp/gerenciadorChamados/decorator/PrazoSlaDecoratorTest.java), [application-test.properties](src/test/resources/application-test.properties).

São 118 testes em `src/test/java`, com JUnit 5, Mockito e AssertJ. Para rodar: botão direito em `src/test/java` e depois Run 'All Tests'.

- Padrão AAA em todos: `// Arrange`, `// Act`, `// Assert`.
- Services: um teste de sucesso e um de erro para cada método (`service/`).
- Repository: testes com banco embutido e o perfil `src/test/resources/application-test.properties` (`repository/`).
- Entidades e padrões: Builder, Decorator, Command, State, Strategy e DIP.
- Controllers: códigos HTTP 201, 400, 401, 403, 404 e 422.

O GitHub Actions roda os testes a cada envio para o repositório. Depois ele liga o sistema de verdade e roda o teste ponta a ponta ([.github/testes/ponta_a_ponta.py](.github/testes/ponta_a_ponta.py)): passa por todos os endpoints conferindo os códigos HTTP e usa a tela no Chrome, do login até avaliar um chamado.

## 8. API REST

Abrir no código: [ChamadoController](src/main/java/umc/devapp/gerenciadorChamados/controller/ChamadoController.java), [ManipuladorDeErros](src/main/java/umc/devapp/gerenciadorChamados/controller/ManipuladorDeErros.java), [ENDPOINTS.md](docs/ENDPOINTS.md).

Todos os endpoints, com URL, verbo HTTP e retorno (código e JSON), estão em [docs/ENDPOINTS.md](docs/ENDPOINTS.md).

| Verbo | URL | O que faz |
|---|---|---|
| POST | /api/auth/token | Login |
| POST | /api/clientes | Cadastra cliente |
| GET | /api/clientes/{id}/chamados | Chamados do cliente |
| POST | /api/chamados | Abre chamado |
| GET | /api/chamados | Lista chamados com filtros |
| GET | /api/chamados/{id} | Busca chamado (404 se não existir) |
| POST | /api/chamados/{id}/atribuicao | Atribui atendente |
| POST | /api/chamados/{id}/acoes/{acao} | Executa uma ação |
| POST | /api/chamados/{id}/avaliacao | Avalia o atendimento |

Códigos usados: 200, 201 (com cabeçalho `Location`), 204, 400, 401, 403, 404, 409 e 422. Os erros vêm no formato padrão `application/problem+json`.

## 9. Relacionamentos

Abrir no código: [Chamado](src/main/java/umc/devapp/gerenciadorChamados/entity/Chamado.java), [Cliente](src/main/java/umc/devapp/gerenciadorChamados/entity/Cliente.java), [Avaliacao](src/main/java/umc/devapp/gerenciadorChamados/entity/Avaliacao.java).

| Tipo | Relacionamento | No código |
|---|---|---|
| 1:1 | Chamado e Avaliação | o chamado tem o atributo `avaliacao` |
| 1:N | Cliente e Chamado | o chamado tem o atributo `cliente`, e o cliente tem `listarChamados()` |
| 1:N | Atendente e Chamado | o chamado tem o atributo `atendente` |
| 1:N | Chamado e Interação | o histórico fica em `interacoes` |

## 10. Diagramas de classes e de sequência

Todos foram feitos no draw.io e ficam na pasta [docs/diagramas](docs/diagramas).

- Arquivo com todos, um por aba: [diagramas.drawio](docs/diagramas/diagramas.drawio). [Abrir direto no draw.io](https://app.diagrams.net/#Uhttps%3A%2F%2Fraw.githubusercontent.com%2FPedroDev-tech01%2FGerenciador-De-Chamados%2Fmain%2Fdocs%2Fdiagramas%2Fdiagramas.drawio)
- Cada imagem abaixo também pode ser aberta e editada no draw.io (arquivos `.drawio.png`).

Os de sequência seguem o modelo "Cadastrar Produto" visto em aula: ator, tela (boundary), controle (control), entidade e tela de resultado, com as mensagens numeradas 1, 1.1, 1.1.1.

### Classes: entidades e relacionamentos
![Entidades](docs/diagramas/1-classes-entidades.drawio.png)

### Classes: camadas e DTOs
![Camadas](docs/diagramas/2-classes-camadas.drawio.png)

### Classes: padrões de projeto
![Padrões](docs/diagramas/3-classes-padroes.drawio.png)

### Sequência: abrir chamado
![Abrir chamado](docs/diagramas/4-sequencia-abrir-chamado.drawio.png)

### Sequência: atribuir atendente
![Atribuir atendente](docs/diagramas/5-sequencia-atribuir-atendente.drawio.png)

### Sequência: executar ação
![Executar ação](docs/diagramas/6-sequencia-executar-acao.drawio.png)

### Sequência: avaliar chamado
![Avaliar chamado](docs/diagramas/7-sequencia-avaliar-chamado.drawio.png)

### Sequência: login
![Login](docs/diagramas/8-sequencia-login.drawio.png)

### Estados do chamado
![Estados](docs/diagramas/9-estados-do-chamado.drawio.png)

## 11. Banco NoSQL (MongoDB)

Abrir no código: [ChamadoRepository](src/main/java/umc/devapp/gerenciadorChamados/repository/ChamadoRepository.java), [application.yml](src/main/resources/application.yml).

Os dados ficam no MongoDB, com Spring Data MongoDB. Os chamados são documentos, e o histórico de mensagens e a avaliação ficam dentro do próprio chamado. Ao rodar pela IDE, o MongoDB sobe embutido, sem instalar nada.

## 12. Segurança (Spring Security)

Abrir no código: [SegurancaConfig](src/main/java/umc/devapp/gerenciadorChamados/security/SegurancaConfig.java), [EmissorDeToken](src/main/java/umc/devapp/gerenciadorChamados/security/EmissorDeToken.java).

- O login devolve um token JWT que vale 8 horas.
- As senhas são salvas com BCrypt.
- Há dois perfis: ADMIN e ATENDENTE. Só o ADMIN cadastra atendentes e desativa registros; o ATENDENTE recebe 403.
- Toda a API, menos o login, exige o token.
