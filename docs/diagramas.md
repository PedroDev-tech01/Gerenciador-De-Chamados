# Diagramas

Os diagramas foram feitos no draw.io e estão todos no arquivo [diagramas.drawio](diagramas.drawio), um em cada aba.
Para abrir, entre em https://app.diagrams.net e escolha "Abrir diagrama existente", ou use a extensão Draw.io Integration no VS Code.
As imagens de cada aba estão na pasta [imagens](imagens).

Abas do arquivo:

1. Classes: entidades e relacionamentos
2. Classes: camadas (controller, service, repository e DTOs)
3. Classes: padrões de projeto
4. Sequência: abrir chamado
5. Sequência: atribuir atendente
6. Sequência: executar ação (resolver)
7. Sequência: avaliar chamado
8. Sequência: login
9. Estados do chamado

Nos diagramas de sequência usamos o mesmo modelo do exemplo de "Cadastrar Produto" visto em aula: ator, tela (boundary), controle (control), entidades e repositório (entity) e a tela de resultado, com as mensagens numeradas (1, 1.1, 1.1.1...).

## Classes

![Entidades](imagens/1-classes-entidades.png)

Os relacionamentos são feitos com referência entre objetos:

- Chamado e Avaliação (1:1): o chamado tem o atributo `avaliacao`.
- Cliente e Chamado (1:N): o chamado tem o atributo `cliente` e o cliente tem `listarChamados()`.
- Atendente e Chamado (1:N): o chamado tem o atributo `atendente`.
- Chamado e Interação (1:N): o histórico fica na classe `Interacoes`.

![Camadas](imagens/2-classes-camadas.png)

![Padrões](imagens/3-classes-padroes.png)

## Sequência

![Abrir chamado](imagens/4-sequencia-abrir-chamado.png)

![Atribuir atendente](imagens/5-sequencia-atribuicao.png)

![Executar ação](imagens/6-sequencia-acao.png)

![Avaliar chamado](imagens/7-sequencia-avaliacao.png)

![Login](imagens/8-sequencia-login.png)

## Estados

Cada seta é uma ação que pode ser feita pela rota `POST /api/chamados/{id}/acoes/{acao}`.

![Estados](imagens/9-estados-chamado.png)
