# Gerenciador de Chamados

Sistema para abrir e acompanhar chamados de manutenção (hardware, software, rede e predial) e de vendas (orçamento, negociação, pós-venda e troca).
Trabalho da disciplina de Padrões de Projeto (5B ES).

## Integrantes

| Nome | RA | GitHub |
|---|---|---|
| _Integrante 1_ | _RA_ | _@usuario_ |
| _Integrante 2_ | _RA_ | _@usuario_ |
| _Integrante 3_ | _RA_ | _@usuario_ |

## Tecnologias

- Java 21 e Spring Boot 3.5
- MongoDB (Spring Data MongoDB)
- Spring Security com JWT
- JUnit 5, Mockito e AssertJ
- Swagger (springdoc)
- Docker e GitHub Actions

## O que o sistema faz

- Login com usuário e senha. Existem dois perfis: ADMIN e ATENDENTE.
- Cadastro de clientes (com validação de CPF/CNPJ, e-mail e telefone) e de atendentes.
- Abertura de chamado com protocolo e prazo de atendimento (SLA) calculado automaticamente.
- Atribuição do chamado a um atendente, escolhido na mão ou automaticamente (quem tem menos chamados).
- Ações no chamado: iniciar atendimento, aguardar cliente, resolver, reabrir, fechar e cancelar.
- Histórico de mensagens do chamado.
- Aviso para o cliente por e-mail, WhatsApp ou SMS, conforme o que ele escolheu no cadastro.
- Avaliação do atendimento (nota de 1 a 5), que fecha o chamado.
- Painel com total de chamados por status e quantos estão atrasados.

Também tem uma tela web simples (HTML, CSS e JavaScript) em `src/main/resources/static`.

## Como rodar

Não precisa instalar banco: no perfil padrão o MongoDB sobe embutido junto com a aplicação.

No VS Code:

1. Abra o arquivo `gerenciador-chamados.code-workspace` e instale as extensões recomendadas.
2. Vá em Run and Debug e escolha "Rodar o sistema".
3. Acesse http://localhost:8080

O passo a passo detalhado está em [COMO-RODAR.md](COMO-RODAR.md).

Pelo terminal:

```bash
mvn spring-boot:run
```

Com Docker:

```bash
docker compose up --build
```

Endereços:

- Tela do sistema: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health

Usuários de teste:

| Login | Senha | Perfil |
|---|---|---|
| admin | admin123 | ADMIN |
| atendente | atendente123 | ATENDENTE |

O sistema já sobe com alguns clientes, atendentes e chamados de exemplo. O arquivo [api.http](api.http) tem uma sequência de requisições para testar a API pelo VS Code (extensão REST Client).

## Estrutura do projeto

```
src/main/java/umc/devapp/gerenciadorChamados
  configuration/   configurações, beans e dados de exemplo
  controller/      controllers REST e tratamento de erros
  dto/             records de entrada e saída da API
  entity/          Chamado, Cliente, Atendente, Avaliacao, Interacao, ChamadoBuilder e enums
  entity/valor/    Email, Telefone, Documento, Protocolo e Nota
  repository/      acesso ao banco (Spring Data)
  service/         regras de negócio
  decorator/       cálculo do prazo de SLA
  strategy/        escolha do atendente
  command/         ações do chamado
  notificacao/     envio de avisos ao cliente
  security/        login e JWT
  exception/       exceções de negócio
```

O fluxo segue o MVC visto em aula: controller chama o service, que usa o repository. A API recebe e devolve DTOs, nunca as entidades.

## Entidades e relacionamentos

![Entidades](docs/imagens/1-classes-entidades.png)

- Chamado e Avaliação: 1:1. O chamado guarda a sua avaliação.
- Cliente e Chamado: 1:N. O chamado aponta para o cliente e o cliente lista os seus chamados.
- Atendente e Chamado: 1:N.
- Chamado e Interação: 1:N (histórico de mensagens).

A entidade principal é o Chamado, com 18 atributos: id, protocolo, titulo, descricao, tipo, categoria, prioridade, status, cliente, atendente, localAtendimento, valorEstimado, dataAbertura, prazoAtendimento, dataAtualizacao, dataFechamento, interacoes e avaliacao.

## Padrões de projeto

### Decorator (cálculo do SLA)

O prazo do chamado depende de várias regras. Cada regra virou um decorator que envolve a anterior, montados sem framework na classe `PrazoSlaFactory`:

```java
PrazoSla prazo = new PrazoPorPrioridade();      // BAIXA 72h, MEDIA 48h, ALTA 24h, CRITICA 4h
prazo = new VendasPrioritariasDecorator(prazo); // vendas: 25% a menos
prazo = new ClienteVipDecorator(prazo);         // cliente VIP: metade do prazo
prazo = new FimDeSemanaDecorator(prazo);        // aberto no sábado ou domingo: soma os dias até segunda
return new PrazoMinimoDecorator(prazo, Duration.ofHours(2));
```

`PrazoSla` é a interface (componente), `PrazoPorPrioridade` é o componente concreto e `PrazoSlaDecorator` é o decorator abstrato.
Exemplo: chamado de vendas, prioridade ALTA, cliente VIP, aberto numa quarta: 24h x 0,75 / 2 = 9h.

### Builder

O chamado é criado com o `ChamadoBuilder`, usando interface fluente:

```java
Chamado chamado = new ChamadoBuilder()
        .comTitulo("Impressora não liga")
        .comDescricao("Não liga desde ontem")
        .comTipo(TipoChamado.MANUTENCAO)
        .comCategoria(Categoria.HARDWARE)
        .doCliente(cliente)
        .comPrazoAtendimento(prazo)
        .constroi();
```

### Command e Factory

Cada ação do chamado é uma classe que implementa `ICommand` (`ResolverChamadoAction`, `FecharChamadoAction`, `CancelarChamadoAction` etc.). A `AcaoChamadoFactory` cria a ação a partir do nome que vem na URL, por exemplo `POST /api/chamados/{id}/acoes/resolver`. Assim o controller não precisa de um if para cada ação.

### DIP (notificações)

O `NotificadorDeChamado` depende só da interface `ServicoNotificacao`. As implementações são `EmailService`, `WhatsAppService` e `SmsService`, e chegam pelo construtor. Para colocar outro canal basta criar outra implementação.

### State

O enum `StatusChamado` define para quais status cada um pode ir. Se tentar, por exemplo, fechar um chamado que ainda está em atendimento, a API responde 422.

### Strategy

`EstrategiaAtribuicao` é a interface da regra que escolhe o atendente. A implementação usada é `AtribuicaoPorMenorCarga`.

Também usamos Repository (papel do DAO), DTO com records e objetos de valor (`Email`, `Telefone`, `Documento`, `Protocolo`, `Nota`).

## SOLID

- S: cada service cuida de uma parte (chamados, atribuição, clientes, atendentes). Cada decorator cuida de uma regra e cada command de uma ação.
- O: regra nova de SLA, ação nova ou canal novo de aviso entram como classes novas, sem alterar as que já existem.
- L: qualquer `PrazoSla`, decorado ou não, pode ser usado no lugar de outro.
- I: as interfaces são pequenas (`PrazoSla` e `EstrategiaAtribuicao` têm um método só).
- D: os services recebem abstrações pelo construtor (`PrazoSla`, `EstrategiaAtribuicao`, `ServicoNotificacao`, repositórios).

## Calistenia de Objetos

- Não usamos `else` no projeto, só retorno antecipado.
- As entidades não têm setters. O estado muda só por métodos como `atribuirA`, `alterarStatus` e `desativar`.
- Dados primitivos importantes viraram classes: `Email`, `Telefone`, `Documento` (valida os dígitos do CPF/CNPJ), `Protocolo` e `Nota`.
- A lista de mensagens fica na classe `Interacoes` (coleção de primeira classe).
- Nomes sem abreviação e métodos curtos.

## API

Todas as rotas começam com `/api` e, menos o login, precisam do cabeçalho `Authorization: Bearer <token>`.
A lista completa, com exemplos de JSON e códigos de retorno, está em [docs/ENDPOINTS.md](docs/ENDPOINTS.md).

Principais rotas:

| Verbo | Rota | O que faz |
|---|---|---|
| POST | /auth/token | Login |
| POST | /clientes | Cadastra cliente |
| GET | /clientes/{id}/chamados | Chamados do cliente |
| POST | /chamados | Abre chamado |
| GET | /chamados | Lista com filtros (status, tipo, prioridade) |
| GET | /chamados/{id} | Busca chamado (404 se não existir) |
| POST | /chamados/{id}/atribuicao | Atribui atendente |
| POST | /chamados/{id}/acoes/{acao} | Executa uma ação |
| POST | /chamados/{id}/interacoes | Adiciona mensagem |
| POST | /chamados/{id}/avaliacao | Avalia o atendimento |

Os erros voltam no formato `application/problem+json`: 400 para dados inválidos, 401 sem login, 403 sem permissão, 404 para id inexistente, 409 para dado duplicado e 422 para regra de negócio.

## Segurança

O login devolve um token JWT que vale 8 horas. As senhas são salvas com BCrypt. Só o ADMIN pode cadastrar atendentes e desativar registros. O autor das mensagens do chamado é pego do token, e não do corpo da requisição.

Em produção, as senhas e o segredo do JWT devem ser trocados pelas variáveis de ambiente (ver `.env.example`).

## Testes

```bash
mvn test
```

Os testes seguem o padrão AAA (Arrange, Act, Assert). Para cada método dos services tem um teste de sucesso e um de erro. Também tem testes das entidades e dos padrões, testes do repository com banco embutido (perfil `test`, em `src/test/resources/application-test.properties`) e testes dos controllers com MockMvc.

A cobertura sai em `target/site/jacoco/index.html`. O GitHub Actions roda os testes a cada push.

## Diagramas

Os diagramas foram feitos no draw.io e estão no arquivo [docs/diagramas.drawio](docs/diagramas.drawio), um por aba. Para abrir, use https://app.diagrams.net ou a extensão do draw.io no VS Code. As imagens ficam em [docs/imagens](docs/imagens).

Diagramas de classes:

![Camadas](docs/imagens/2-classes-camadas.png)

![Padrões](docs/imagens/3-classes-padroes.png)

Diagramas de sequência:

![Abrir chamado](docs/imagens/4-sequencia-abrir-chamado.png)

![Atribuir atendente](docs/imagens/5-sequencia-atribuicao.png)

![Executar ação](docs/imagens/6-sequencia-acao.png)

![Avaliar chamado](docs/imagens/7-sequencia-avaliacao.png)

![Login](docs/imagens/8-sequencia-login.png)

Estados do chamado:

![Estados](docs/imagens/9-estados-chamado.png)

## Deploy

O projeto tem `Dockerfile` e `docker-compose.yml`. Para publicar, dá para usar o Render com um banco gratuito no MongoDB Atlas, configurando as variáveis `SPRING_DATA_MONGODB_URI`, `JWT_SEGREDO`, `ADMIN_SENHA` e `ATENDENTE_SENHA`.

A proposta de funcionalidades está em [docs/PROPOSTA.md](docs/PROPOSTA.md).
