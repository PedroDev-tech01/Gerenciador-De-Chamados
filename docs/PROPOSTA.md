# Proposta de projeto: Gerenciador de Chamados

> Funcionalidades propostas pelo grupo para aprovação do professor.

**Disciplina:** Padrões de Projeto, 5B ES

## 1. Tema

API REST para **abertura e acompanhamento de chamados** de uma empresa que presta dois tipos de atendimento:

- **Manutenção**: hardware, software, rede e predial. Quem atende é um técnico.
- **Vendas**: orçamento, negociação, pós-venda e troca/devolução. Quem atende é um vendedor.

Cada chamado recebe um **protocolo**, um **prazo de atendimento (SLA)** calculado automaticamente, um **responsável**, um **histórico de interações** e, ao final, uma **avaliação** do atendimento.

## 2. Entidades de informação

| Entidade | Atributos | Qtde |
|---|---|---|
| **Chamado** (principal) | id, protocolo, titulo, descricao, tipo, categoria, prioridade, status, cliente, atendente, localAtendimento, valorEstimado, dataAbertura, prazoAtendimento, dataAtualizacao, dataFechamento, interacoes, avaliacao | **18** |
| Cliente | id, nome, email, telefone, documento (CPF/CNPJ), empresa, vip, canalPreferido, ativo, dataCadastro, chamados | 11 |
| Atendente | id, nome, email, matricula, especialidade, ativo, dataCadastro | 7 |
| Interação | autor, tipoAutor, mensagem, dataHora | 4 |
| Avaliação | nota, comentario, problemaResolvido, dataAvaliacao | 4 |

## 3. Relacionamentos

| Relacionamento | Tipo |
|---|---|
| Cliente → Chamados | **1:n** |
| Atendente → Chamados | **1:n** |
| Chamado → Interações (histórico) | **1:n** |
| Chamado → Avaliação | **1:1** |

## 4. Funcionalidades propostas

1. Login com usuário e senha, que devolve um token JWT (perfis **ADMIN** e **ATENDENTE**).
2. CRUD de clientes, com validação de CPF/CNPJ, e-mail e telefone. A exclusão é lógica.
3. Cadastro de atendentes (somente ADMIN), cada um com uma especialidade: manutenção ou vendas.
4. Abertura de chamado com geração de protocolo e cálculo automático do prazo (SLA).
5. Regras de SLA combináveis: prioridade, chamado de vendas (−25%), cliente VIP (−50%), abertura no fim de semana (+dias) e prazo mínimo de 2h.
6. Atribuição de atendente: manual ou automática, escolhendo o atendente apto com menor carga.
7. Ações sobre o chamado (iniciar atendimento, aguardar cliente, resolver, reabrir, fechar, cancelar), cada uma liberada só no status certo. O caminho normal é Aberto → Em atendimento → Resolvido → Fechado. Em atendimento pode ir para Aguardando cliente e voltar, Resolvido pode ser reaberto, e o chamado pode ser cancelado enquanto não estiver resolvido.
8. Histórico de interações do chamado.
9. Avaliação do atendimento (nota de 1 a 5), que fecha o chamado. É permitida uma única avaliação por chamado.
10. Consultas paginadas com filtros (status, tipo e prioridade), chamados de um cliente e chamados de um atendente.
11. Indicação de chamado **atrasado** (passou do prazo e ainda não foi finalizado).
12. Aviso ao cliente a cada mudança, pelo canal que ele escolheu (e-mail, WhatsApp ou SMS).
