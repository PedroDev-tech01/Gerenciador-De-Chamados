# Diagramas

Todos os diagramas estão no arquivo **[`diagramas.drawio`](diagramas.drawio)**, feito no **draw.io** (diagrams.net), com **uma aba por diagrama**.

**Como abrir e editar:** entre em [app.diagrams.net](https://app.diagrams.net), clique em *Abrir diagrama existente* e escolha o arquivo `docs/diagramas.drawio`. No VS Code, também dá para abrir com a extensão **Draw.io Integration**. As abas ficam embaixo da tela.

As imagens PNG de cada aba estão em [`docs/imagens`](imagens), prontas para os slides.

Os diagramas de sequência seguem o modelo da **Aula10 (DS - Cadastrar Produto)**, no estilo de robustez (ICONIX):

**Ator → Boundary (tela) → Control (controller) → Entity / Repository (DAO) → Boundary (tela de resultado)**,

com a moldura `sd`, as mensagens numeradas (1, 1.1, 1.1.1 …), a assinatura completa e `«create»` quando um objeto é criado.

| Aba | Diagrama | Tipo |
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

![1-classes-entidades](imagens/1-classes-entidades.png)

**Relacionamentos** — como na Aula09 (`Funcionario.endereco` e `Departamento.funcionarios`), são **referências entre objetos**, não ids soltos:

| Relacionamento | Cardinalidade | No código |
|---|---|---|
| Chamado → Avaliação | **1:1** | atributo `Avaliacao avaliacao` dentro de `Chamado` |
| Cliente → Chamado | **1:N** | `Chamado.cliente` (objeto) e `Cliente.listarChamados()` (lista) |
| Atendente → Chamado | **1:N** | `Chamado.atendente` (objeto) |
| Chamado → Interação | **1:N** | coleção de primeira classe `Interacoes` (composição) |

---

## 2. Diagrama de classes — camadas (Controller, Service, Repository, DTO)

![2-classes-camadas](imagens/2-classes-camadas.png)

---

## 3. Diagrama de classes — padrões de projeto

![3-classes-padroes](imagens/3-classes-padroes.png)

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

![4-sequencia-abrir-chamado](imagens/4-sequencia-abrir-chamado.png)

---

## 5. Diagrama de sequência — atribuir atendente (Strategy)

![5-sequencia-atribuicao](imagens/5-sequencia-atribuicao.png)

---

## 6. Diagrama de sequência — executar ação "resolver" (Command + Factory)

![6-sequencia-acao](imagens/6-sequencia-acao.png)

---

## 7. Diagrama de sequência — avaliar chamado (1:1)

![7-sequencia-avaliacao](imagens/7-sequencia-avaliacao.png)

---

## 8. Diagrama de sequência — login (Spring Security + JWT)

![8-sequencia-login](imagens/8-sequencia-login.png)

---

## 9. Ciclo de vida do chamado (State)

Cada seta é uma **ação** (Command) que o usuário pode executar em `POST /api/chamados/{id}/acoes/{acao}`.

![9-estados-chamado](imagens/9-estados-chamado.png)
