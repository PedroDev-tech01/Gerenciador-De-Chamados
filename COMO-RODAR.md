# Como rodar o sistema no IntelliJ

Precisa só do IntelliJ IDEA e do Java 21. Não precisa instalar banco de dados: o MongoDB sobe embutido junto com o sistema.

## 1. Baixar o projeto

Na tela inicial do IntelliJ, clique em **Clone Repository**, cole o endereço abaixo e clique em **Clone**:

```
https://github.com/PedroDev-tech01/Gerenciador-De-Chamados.git
```

Se ele perguntar se você confia no projeto, clique em **Trust Project**. Na primeira vez ele baixa as bibliotecas do Maven, o que leva alguns minutos.

## 2. Configurar o Java (só se ele pedir)

Se aparecer o aviso de que o JDK não está configurado, vá em **File > Project Structure > Project**, em **SDK** escolha **Download JDK**, versão **21**, e confirme.

## 3. Rodar

Abra `src/main/java/umc/devapp/gerenciadorChamados/GerenciadorChamadosApplication.java` e clique no triângulo verde ao lado de `public class`, depois em **Run**.

Quando aparecer `Started GerenciadorChamadosApplication` no painel de baixo, abra no navegador:

- Sistema: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html

Usuários: **admin / admin123** ou **atendente / atendente123**. O sistema já sobe com dados de exemplo.

Na primeira execução ele baixa o MongoDB embutido, então precisa de internet e demora um pouco mais.

## 4. Rodar os testes

Clique com o botão direito na pasta `src/test/java` e escolha **Run 'All Tests'**.

## 5. Parar

Clique no quadrado vermelho no topo do IntelliJ.

## Problemas comuns

- **Porta 8080 em uso**: já tem outra cópia do sistema rodando. Pare a outra antes.
- **Erro de JDK**: confira se o projeto está usando o Java 21 (passo 2).
