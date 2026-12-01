# Especificação dos endpoints

Para cada endpoint: url, verbo HTTP e retorno (código e JSON).

- Base: `http://localhost:8080/api`
- Todas as rotas, exceto o login, exigem o cabeçalho `Authorization: Bearer <token>`. Sem ele, o retorno é **401**.
- Erros vêm sempre no formato `application/problem+json` (RFC 7807), por exemplo:

```json
{ "type": "about:blank", "title": "Recurso não encontrado", "status": 404, "detail": "Chamado não encontrado: 123", "instance": "/api/chamados/123" }
```

Os ids e datas abaixo são de exemplo.

---

## Autenticação

### Gerar token (login)

| | |
|---|---|
| **url** | `/api/auth/token` |
| **verbo HTTP** | POST |
| **corpo** | `{ "login": "admin", "senha": "admin123" }` |
| **retorno** | **200**: `{ "token": "eyJhbGciOiJIUzI1NiJ9...", "tipo": "Bearer", "expiraEmSegundos": 28800 }` |
| | **401**: login ou senha incorretos |

---

## Clientes

### Cadastrar cliente

| | |
|---|---|
| **url** | `/api/clientes` |
| **verbo HTTP** | POST |
| **corpo** | `{ "nome": "Maria Souza", "email": "maria@empresa.com", "telefone": "(11) 98765-4321", "documento": "529.982.247-25", "empresa": "Empresa X", "vip": true, "canalPreferido": "WHATSAPP" }` |
| **retorno** | **201** + cabeçalho `Location: /api/clientes/6751a0c2` |
| | **400**: campo obrigatório vazio ou e-mail fora do formato · **422**: CPF/CNPJ ou telefone inválido |
| | **409**: e-mail ou documento já cadastrado |

```json
{
  "id": "6751a0c2",
  "nome": "Maria Souza",
  "email": "maria@empresa.com",
  "telefone": "11987654321",
  "documento": "52998224725",
  "empresa": "Empresa X",
  "vip": true,
  "canalPreferido": "WHATSAPP",
  "ativo": true,
  "dataCadastro": "2026-11-25T10:00:00"
}
```

### Listar clientes

| | |
|---|---|
| **url** | `/api/clientes?page=0&size=20` |
| **verbo HTTP** | GET |
| **retorno** | **200**: `{ "conteudo": [ {cliente}, ... ], "pagina": 0, "tamanho": 20, "totalElementos": 10, "totalPaginas": 1 }` |

### Buscar cliente por id

| | |
|---|---|
| **url** | `/api/clientes/{id}` |
| **verbo HTTP** | GET |
| **retorno** | **200**: JSON do cliente (igual ao do cadastro) |
| | **404**: id inexistente |

### Atualizar cliente

| | |
|---|---|
| **url** | `/api/clientes/{id}` |
| **verbo HTTP** | PUT |
| **corpo** | mesmo do cadastro |
| **retorno** | **200**: JSON do cliente atualizado · **404**: id inexistente · **409**: e-mail/documento de outro cliente |

### Desativar cliente (somente ADMIN)

| | |
|---|---|
| **url** | `/api/clientes/{id}` |
| **verbo HTTP** | DELETE |
| **retorno** | **204**: sem corpo · **403**: perfil ATENDENTE · **404**: id inexistente |

### Chamados do cliente (relacionamento 1:N)

| | |
|---|---|
| **url** | `/api/clientes/{id}/chamados?page=0&size=20` |
| **verbo HTTP** | GET |
| **retorno** | **200**: página de chamados (JSON do chamado abaixo) · **404**: cliente inexistente |

---

## Atendentes

### Cadastrar atendente (somente ADMIN)

| | |
|---|---|
| **url** | `/api/atendentes` |
| **verbo HTTP** | POST |
| **corpo** | `{ "nome": "João Técnico", "email": "joao@suporte.com", "matricula": "T001", "especialidade": "MANUTENCAO" }` |
| **retorno** | **201** + `Location` · **403**: perfil ATENDENTE · **409**: e-mail ou matrícula repetidos |

```json
{ "id": "6751a0d9", "nome": "João Técnico", "email": "joao@suporte.com", "matricula": "T001", "especialidade": "MANUTENCAO", "ativo": true, "dataCadastro": "2026-11-25T10:00:00" }
```

### Listar / buscar / desativar / chamados do atendente

| url | verbo HTTP | retorno |
|---|---|---|
| `/api/atendentes` | GET | **200**: página de atendentes |
| `/api/atendentes/{id}` | GET | **200**: JSON do atendente · **404** |
| `/api/atendentes/{id}` | DELETE | **204** · **403** · **404** |
| `/api/atendentes/{id}/chamados` | GET | **200**: página de chamados (1:N) |

---

## Chamados

### Abrir chamado

| | |
|---|---|
| **url** | `/api/chamados` |
| **verbo HTTP** | POST |
| **corpo** | ver abaixo |
| **retorno** | **201** + `Location: /api/chamados/{id}` |
| | **400**: campos obrigatórios · **404**: cliente inexistente · **422**: categoria não combina com o tipo, ou cliente desativado |

```json
{
  "clienteId": "6751a0c2",
  "titulo": "Impressora não liga",
  "descricao": "A impressora do financeiro não liga desde ontem.",
  "tipo": "MANUTENCAO",
  "categoria": "HARDWARE",
  "prioridade": "ALTA",
  "localAtendimento": "Financeiro - 2º andar",
  "valorEstimado": null
}
```

Resposta (o mesmo formato é usado em todos os endpoints que devolvem chamado):

```json
{
  "id": "6751a1f0",
  "protocolo": "CH20261125-A1B2C3",
  "titulo": "Impressora não liga",
  "descricao": "A impressora do financeiro não liga desde ontem.",
  "tipo": "MANUTENCAO",
  "categoria": "HARDWARE",
  "prioridade": "ALTA",
  "status": "ABERTO",
  "clienteId": "6751a0c2",
  "clienteNome": "Maria Souza",
  "atendenteId": null,
  "atendenteNome": null,
  "localAtendimento": "Financeiro - 2º andar",
  "valorEstimado": null,
  "dataAbertura": "2026-11-25T10:00:00",
  "prazoAtendimento": "2026-11-25T22:00:00",
  "dataAtualizacao": "2026-11-25T10:00:00",
  "dataFechamento": null,
  "atrasado": false,
  "quantidadeInteracoes": 2,
  "avaliado": false,
  "acoesPermitidas": ["cancelar"]
}
```

### Listar chamados (com filtros)

| | |
|---|---|
| **url** | `/api/chamados?status=ABERTO&tipo=VENDAS&prioridade=ALTA&page=0&size=20` (todos os filtros são opcionais) |
| **verbo HTTP** | GET |
| **retorno** | **200**: `{ "conteudo": [ {chamado}, ... ], "pagina": 0, "tamanho": 20, "totalElementos": 21, "totalPaginas": 1 }` |

### Buscar chamado por id

| | |
|---|---|
| **url** | `/api/chamados/{id}` |
| **verbo HTTP** | GET |
| **retorno** | **200**: JSON do chamado · **404**: id inexistente |

### Indicadores

| | |
|---|---|
| **url** | `/api/chamados/indicadores` |
| **verbo HTTP** | GET |
| **retorno** | **200**: `{ "porStatus": { "ABERTO": 5, "EM_ATENDIMENTO": 5, "AGUARDANDO_CLIENTE": 3, "RESOLVIDO": 2, "FECHADO": 4, "CANCELADO": 2 }, "atrasados": 0, "total": 21 }` |

### Atribuir atendente (Strategy)

| | |
|---|---|
| **url** | `/api/chamados/{id}/atribuicao` |
| **verbo HTTP** | POST |
| **corpo** | `{ "atendenteId": "6751a0d9" }` ou `{}` para escolha automática (menor carga) |
| **retorno** | **200**: chamado com `status: "EM_ATENDIMENTO"` e `atendenteNome` preenchido |
| | **404**: chamado ou atendente inexistente · **422**: nenhum atendente disponível, atendente inativo ou especialidade errada |

### Executar ação no chamado (Command + Factory)

| | |
|---|---|
| **url** | `/api/chamados/{id}/acoes/{acao}` |
| **verbo HTTP** | POST |
| **corpo** (opcional) | `{ "observacao": "Fonte substituída, impressora funcionando." }` |
| **retorno** | **200**: chamado com o novo status e as novas `acoesPermitidas` |
| | **404**: chamado inexistente ou ação inexistente · **422**: ação não permitida no status atual |

| `{acao}` | Status de destino | Permitida quando o chamado está em |
|---|---|---|
| `iniciar-atendimento` | EM_ATENDIMENTO | AGUARDANDO_CLIENTE (com atendente) |
| `aguardar-cliente` | AGUARDANDO_CLIENTE | EM_ATENDIMENTO |
| `resolver` | RESOLVIDO | EM_ATENDIMENTO |
| `reabrir` | EM_ATENDIMENTO | RESOLVIDO |
| `fechar` | FECHADO | RESOLVIDO |
| `cancelar` | CANCELADO | ABERTO, EM_ATENDIMENTO, AGUARDANDO_CLIENTE |

### Interações (relacionamento 1:N)

| url | verbo HTTP | corpo | retorno |
|---|---|---|---|
| `/api/chamados/{id}/interacoes` | GET | |  **200**: `[ { "autor": "ana", "tipoAutor": "ATENDENTE", "mensagem": "Troquei o cabo.", "dataHora": "2026-11-25T11:00:00" } ]` |
| `/api/chamados/{id}/interacoes` | POST | `{ "tipoAutor": "CLIENTE", "mensagem": "Pode vir à tarde?" }` | **201**: interação criada (o autor vem do token) · **422**: chamado fechado/cancelado ou tipoAutor SISTEMA |

### Avaliação (relacionamento 1:1)

| url | verbo HTTP | corpo | retorno |
|---|---|---|---|
| `/api/chamados/{id}/avaliacao` | POST | `{ "nota": 5, "comentario": "Atendimento rápido!", "problemaResolvido": true }` | **201**: `{ "chamadoId": "6751a1f0", "nota": 5, "comentario": "Atendimento rápido!", "problemaResolvido": true, "dataAvaliacao": "2026-11-25T15:00:00" }` e o chamado vai para FECHADO · **409**: já avaliado · **422**: chamado ainda não resolvido |
| `/api/chamados/{id}/avaliacao` | GET | |  **200**: JSON da avaliação · **404**: chamado ainda sem avaliação |

---

## Resumo dos códigos HTTP

| Código | Significado no sistema |
|---|---|
| 200 | Consulta ou alteração feita |
| 201 | Recurso criado (com `Location`) |
| 204 | Removido/desativado, sem corpo |
| 400 | Corpo inválido, o JSON traz `campos` com o erro de cada um |
| 401 | Sem token, token vencido ou login errado |
| 403 | Perfil sem permissão |
| 404 | Id inexistente (chamado, cliente, atendente, ação, avaliação) |
| 409 | Duplicidade (e-mail, documento, matrícula, segunda avaliação) |
| 422 | Regra de negócio (ação fora do fluxo, categoria incompatível, cliente desativado, CPF/CNPJ inválido) |
