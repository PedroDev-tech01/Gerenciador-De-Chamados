# ▶ Como rodar o sistema no VS Code

Não precisa de Docker e não precisa instalar banco de dados. O MongoDB sobe sozinho.

## 1. Abrir o projeto
Dê **dois cliques no arquivo `gerenciador-chamados.code-workspace`**. O VS Code abre com o projeto.

Se o VS Code perguntar *"Do you trust the authors?"*, clique em **Yes, I trust the authors**.

## 2. Instalar as extensões (só na primeira vez)
No canto de baixo aparece o aviso *"Do you want to install the recommended extensions?"*. Clique em **Install**.

A principal é o **Extension Pack for Java**. Se o VS Code disser que não encontrou o Java (JDK), clique no botão que ele oferece para **instalar o JDK 21**.

Espere 1 a 2 minutos enquanto ele carrega o projeto. Aparece "Java: Ready" na barra de baixo.

## 3. Rodar
1. Clique no ícone de **▶ com o inseto** na barra da esquerda (*Run and Debug*).
2. No topo, escolha **"▶ Rodar o sistema"** e clique no **▶ verde**.
3. Espere aparecer `Started GerenciadorChamadosApplication` no terminal.
   Na primeira vez demora mais, porque ele baixa as bibliotecas e o MongoDB.

## 4. Usar
Abra no navegador: **http://localhost:8080**

| Usuário | Senha | Perfil |
|---|---|---|
| `admin` | `admin123` | Administrador (pode tudo) |
| `atendente` | `atendente123` | Atendente |

O sistema já vem com **clientes, atendentes e chamados de exemplo**.

A documentação técnica da API (Swagger) fica em **http://localhost:8080/swagger-ui.html**.

## 5. Rodar os testes
Clique no ícone do **frasco 🧪** (*Testing*) na barra da esquerda e depois em **▶ Run Tests**.

## Para parar
Clique no **quadrado vermelho ⏹** que aparece no topo do VS Code.

---

**Deu erro?** Copie a mensagem vermelha do terminal (ou tire um print) e peça ajuda a um colega do grupo.
