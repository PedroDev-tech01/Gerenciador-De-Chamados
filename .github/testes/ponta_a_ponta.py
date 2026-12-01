"""Teste ponta a ponta: com o sistema ligado em localhost:8080, passa por todos os
endpoints da API e depois usa a tela num navegador de verdade (Chrome).

Uso: python3 ponta_a_ponta.py [caminho do Chrome]
"""
import json
from datetime import datetime
import sys
import urllib.error
import urllib.request

BASE = "http://localhost:8080"
falhas = []


def chamar(metodo, caminho, corpo=None, token=None):
    cabecalhos = {"Content-Type": "application/json"}
    if token:
        cabecalhos["Authorization"] = f"Bearer {token}"
    dados = None if corpo is None else json.dumps(corpo).encode()
    pedido = urllib.request.Request(BASE + caminho, data=dados, headers=cabecalhos, method=metodo)
    try:
        with urllib.request.urlopen(pedido) as resposta:
            texto = resposta.read().decode(errors="ignore")
            return resposta.status, (json.loads(texto) if texto.startswith(("{", "[")) else texto), resposta.headers
    except urllib.error.HTTPError as erro:
        texto = erro.read().decode(errors="ignore")
        return erro.code, (json.loads(texto) if texto.startswith(("{", "[")) else texto), erro.headers


def conferir(descricao, esperado, metodo, caminho, corpo=None, token=None):
    codigo, dados, cabecalhos = chamar(metodo, caminho, corpo, token)
    situacao = "ok" if codigo == esperado else "FALHOU"
    print(f"[{situacao}] {codigo} {metodo} {caminho}  {descricao}")
    if codigo != esperado:
        falhas.append(f"{descricao}: esperado {esperado}, veio {codigo} {dados}")
    return dados, cabecalhos


def verdade(descricao, condicao):
    print(f"[{'ok' if condicao else 'FALHOU'}] {descricao}")
    if not condicao:
        falhas.append(descricao)


def testar_api():
    print("\n== Acesso ==")
    conferir("tela inicial é pública", 200, "GET", "/")
    conferir("Swagger está no ar", 200, "GET", "/v3/api-docs")
    conferir("ícone vermelho do site", 200, "GET", "/favicon.ico")
    conferir("sem token a API recusa", 401, "GET", "/api/chamados")
    conferir("senha errada", 401, "POST", "/api/auth/token", {"login": "admin", "senha": "errada"})
    conferir("login vazio", 400, "POST", "/api/auth/token", {"login": "", "senha": ""})
    admin = conferir("login do admin", 200, "POST", "/api/auth/token", {"login": "admin", "senha": "admin123"})[0]["token"]
    atendente = conferir("login do atendente", 200, "POST", "/api/auth/token",
                         {"login": "atendente", "senha": "atendente123"})[0]["token"]

    print("\n== Dados de exemplo ==")
    ind = conferir("indicadores do painel", 200, "GET", "/api/chamados/indicadores", token=admin)[0]
    verdade("21 chamados de exemplo", ind["total"] == 21)
    verdade("contagem por status confere",
            ind["porStatus"] == {"ABERTO": 5, "EM_ATENDIMENTO": 5, "AGUARDANDO_CLIENTE": 3,
                                 "RESOLVIDO": 2, "FECHADO": 4, "CANCELADO": 2})
    clientes = conferir("lista de clientes", 200, "GET", "/api/clientes?size=100&sort=nome", token=admin)[0]
    verdade("10 clientes de exemplo", clientes["totalElementos"] == 10)
    atendentes = conferir("lista de atendentes", 200, "GET", "/api/atendentes?size=100&sort=nome", token=admin)[0]
    verdade("7 atendentes de exemplo", atendentes["totalElementos"] == 7)

    print("\n== Clientes ==")
    cliente = {"nome": "Teste Ponta a Ponta", "email": "e2e@teste.com", "telefone": "(11) 91234-0000",
               "documento": "390.533.447-05", "empresa": None, "vip": True, "canalPreferido": "SMS"}
    novo, cab = conferir("cadastrar cliente", 201, "POST", "/api/clientes", cliente, admin)
    verdade("cadastro devolve Location", "/api/clientes/" in (cab.get("Location") or ""))
    conferir("e-mail repetido", 409, "POST", "/api/clientes", cliente, admin)
    conferir("CPF inválido", 422, "POST", "/api/clientes", {**cliente, "email": "x@teste.com", "documento": "111.222.333-44"}, admin)
    conferir("nome vazio", 400, "POST", "/api/clientes", {**cliente, "nome": ""}, admin)
    conferir("buscar cliente", 200, "GET", f"/api/clientes/{novo['id']}", token=admin)
    conferir("cliente inexistente", 404, "GET", "/api/clientes/nao-existe", token=admin)
    alterado = conferir("atualizar cliente", 200, "PUT", f"/api/clientes/{novo['id']}", {**cliente, "nome": "Teste Alterado"}, admin)[0]
    verdade("nome foi atualizado", alterado["nome"] == "Teste Alterado")
    conferir("chamados do cliente (1:N)", 200, "GET", f"/api/clientes/{clientes['conteudo'][0]['id']}/chamados", token=admin)
    conferir("chamados de cliente inexistente", 404, "GET", "/api/clientes/nao-existe/chamados", token=admin)

    print("\n== Atendentes ==")
    tecnico = {"nome": "Técnico Teste", "email": "tec@teste.com", "matricula": "T900", "especialidade": "MANUTENCAO"}
    conferir("perfil ATENDENTE não cadastra atendente", 403, "POST", "/api/atendentes", tecnico, atendente)
    tec = conferir("cadastrar atendente", 201, "POST", "/api/atendentes", tecnico, admin)[0]
    conferir("matrícula repetida", 409, "POST", "/api/atendentes", {**tecnico, "email": "outro@teste.com"}, admin)
    conferir("e-mail repetido", 409, "POST", "/api/atendentes", {**tecnico, "matricula": "T901"}, admin)
    conferir("buscar atendente", 200, "GET", f"/api/atendentes/{tec['id']}", token=admin)
    conferir("atendente inexistente", 404, "GET", "/api/atendentes/nao-existe", token=admin)
    conferir("chamados do atendente (1:N)", 200, "GET", f"/api/atendentes/{atendentes['conteudo'][0]['id']}/chamados", token=admin)

    print("\n== Chamados ==")
    base = {"clienteId": novo["id"], "titulo": "Teste do fluxo completo", "descricao": "Aberto pelo teste",
            "tipo": "MANUTENCAO", "categoria": "REDE", "prioridade": "ALTA", "localAtendimento": None, "valorEstimado": None}
    conferir("categoria de vendas em chamado de manutenção", 422, "POST", "/api/chamados", {**base, "categoria": "ORCAMENTO"}, admin)
    conferir("cliente inexistente", 404, "POST", "/api/chamados", {**base, "clienteId": "nao-existe"}, admin)
    conferir("título vazio", 400, "POST", "/api/chamados", {**base, "titulo": ""}, admin)
    ch, cab = conferir("abrir chamado", 201, "POST", "/api/chamados", base, admin)
    verdade("protocolo no formato CHaaaammdd-XXXXXX", ch["protocolo"].startswith("CH") and len(ch["protocolo"]) == 17)
    verdade("chamado nasce ABERTO e sem atendente", ch["status"] == "ABERTO" and ch["atendenteId"] is None)
    horas = (datetime.fromisoformat(ch["prazoAtendimento"][:19]) - datetime.fromisoformat(ch["dataAbertura"][:19])).total_seconds() / 3600
    verdade(f"Decorator: ALTA (24h) com cliente VIP (metade) dá 12h, mais dias se for fim de semana ({horas:.0f}h)",
            round(horas) in (12, 36, 60))
    cid = ch["id"]
    conferir("buscar chamado", 200, "GET", f"/api/chamados/{cid}", token=admin)
    conferir("chamado inexistente", 404, "GET", "/api/chamados/nao-existe", token=admin)
    conferir("status inexistente no filtro", 400, "GET", "/api/chamados?status=XYZ", token=admin)
    filtrado = conferir("filtro por status", 200, "GET", "/api/chamados?status=AGUARDANDO_CLIENTE&size=100", token=admin)[0]
    verdade("filtro devolve só AGUARDANDO_CLIENTE", filtrado["totalElementos"] == 3
            and all(c["status"] == "AGUARDANDO_CLIENTE" for c in filtrado["conteudo"]))
    filtrado = conferir("filtro por tipo e prioridade", 200, "GET", "/api/chamados?tipo=VENDAS&prioridade=BAIXA&size=100", token=admin)[0]
    verdade("filtro combinado funciona", all(c["tipo"] == "VENDAS" and c["prioridade"] == "BAIXA" for c in filtrado["conteudo"]))
    conferir("iniciar sem atendente", 422, "POST", f"/api/chamados/{cid}/acoes/iniciar-atendimento", {}, admin)
    conferir("ação que não existe", 404, "POST", f"/api/chamados/{cid}/acoes/voar", {}, admin)
    conferir("fechar sem resolver", 422, "POST", f"/api/chamados/{cid}/acoes/fechar", {}, admin)

    print("\n== Atribuição (Strategy) ==")
    vendedor = next(a for a in atendentes["conteudo"] if a["especialidade"] == "VENDAS")
    conferir("vendedor em chamado de manutenção", 422, "POST", f"/api/chamados/{cid}/atribuicao", {"atendenteId": vendedor["id"]}, admin)
    conferir("atendente inexistente", 404, "POST", f"/api/chamados/{cid}/atribuicao", {"atendenteId": "nao-existe"}, admin)
    atribuido = conferir("atribuição automática", 200, "POST", f"/api/chamados/{cid}/atribuicao", {}, admin)[0]
    verdade("atribuir inicia o atendimento", atribuido["status"] == "EM_ATENDIMENTO" and atribuido["atendenteId"])
    conferir("desativar atendente com perfil ATENDENTE", 403, "DELETE", f"/api/atendentes/{tec['id']}", token=atendente)
    conferir("desativar atendente", 204, "DELETE", f"/api/atendentes/{tec['id']}", token=admin)
    conferir("atendente inativo não recebe chamado", 422, "POST", f"/api/chamados/{cid}/atribuicao", {"atendenteId": tec["id"]}, admin)

    print("\n== Histórico (1:N) ==")
    conferir("mensagem do atendente", 201, "POST", f"/api/chamados/{cid}/interacoes", {"tipoAutor": "ATENDENTE", "mensagem": "Indo ao local"}, admin)
    conferir("mensagem como SISTEMA é recusada", 422, "POST", f"/api/chamados/{cid}/interacoes", {"tipoAutor": "SISTEMA", "mensagem": "x"}, admin)
    conferir("mensagem vazia", 400, "POST", f"/api/chamados/{cid}/interacoes", {"tipoAutor": "CLIENTE", "mensagem": ""}, admin)
    historico = conferir("listar histórico", 200, "GET", f"/api/chamados/{cid}/interacoes", token=admin)[0]
    verdade("histórico tem abertura, atribuição, avisos e a mensagem", len(historico) >= 5
            and any(i["mensagem"] == "Indo ao local" for i in historico))

    print("\n== Ações (Command + State) ==")
    for acao, status in [("aguardar-cliente", "AGUARDANDO_CLIENTE"), ("iniciar-atendimento", "EM_ATENDIMENTO"),
                         ("resolver", "RESOLVIDO"), ("reabrir", "EM_ATENDIMENTO"), ("resolver", "RESOLVIDO")]:
        dados = conferir(f"ação {acao}", 200, "POST", f"/api/chamados/{cid}/acoes/{acao}", {"observacao": f"teste {acao}"}, admin)[0]
        verdade(f"status virou {status}", dados.get("status") == status)
    conferir("avaliação antes de existir", 404, "GET", f"/api/chamados/{cid}/avaliacao", token=admin)

    print("\n== Avaliação (1:1) ==")
    conferir("nota fora de 1 a 5", 400, "POST", f"/api/chamados/{cid}/avaliacao", {"nota": 9, "problemaResolvido": True}, admin)
    conferir("avaliar", 201, "POST", f"/api/chamados/{cid}/avaliacao", {"nota": 5, "comentario": "Ótimo", "problemaResolvido": True}, admin)
    conferir("avaliar de novo", 409, "POST", f"/api/chamados/{cid}/avaliacao", {"nota": 4, "problemaResolvido": True}, admin)
    fechado = conferir("chamado fechado", 200, "GET", f"/api/chamados/{cid}", token=admin)[0]
    verdade("avaliar fecha o chamado", fechado["status"] == "FECHADO" and fechado["avaliado"] and fechado["dataFechamento"])
    conferir("buscar avaliação", 200, "GET", f"/api/chamados/{cid}/avaliacao", token=admin)
    conferir("mensagem em chamado fechado", 422, "POST", f"/api/chamados/{cid}/interacoes", {"tipoAutor": "ATENDENTE", "mensagem": "x"}, admin)

    print("\n== Vendas e cancelamento ==")
    venda = conferir("abrir chamado de vendas", 201, "POST", "/api/chamados",
                     {**base, "tipo": "VENDAS", "categoria": "ORCAMENTO", "valorEstimado": 1500}, admin)[0]
    conferir("valor negativo", 400, "POST", "/api/chamados", {**base, "tipo": "VENDAS", "categoria": "ORCAMENTO", "valorEstimado": -1}, admin)
    cancelado = conferir("cancelar", 200, "POST", f"/api/chamados/{venda['id']}/acoes/cancelar", {}, admin)[0]
    verdade("cancelado não tem mais ações", cancelado["status"] == "CANCELADO" and cancelado["acoesPermitidas"] == [])

    print("\n== Exclusão lógica de cliente ==")
    conferir("desativar cliente com perfil ATENDENTE", 403, "DELETE", f"/api/clientes/{novo['id']}", token=atendente)
    conferir("desativar cliente", 204, "DELETE", f"/api/clientes/{novo['id']}", token=admin)
    conferir("cliente inativo não abre chamado", 422, "POST", "/api/chamados", base, admin)
    verdade("cliente continua existindo, só inativo",
            chamar("GET", f"/api/clientes/{novo['id']}", token=admin)[1]["ativo"] is False)


def testar_tela(chrome):
    from playwright.sync_api import sync_playwright

    print("\n== Tela no navegador ==")
    erros = []
    with sync_playwright() as p:
        navegador = p.chromium.launch(executable_path=chrome, args=["--no-sandbox"])
        pagina = navegador.new_page(viewport={"width": 1400, "height": 900})
        pagina.on("pageerror", lambda e: erros.append(f"erro de script: {e}"))
        pagina.on("console", lambda m: m.type == "error" and "401" not in m.text and erros.append(f"console: {m.text}"))
        pagina.goto(BASE + "/")

        pagina.fill("input[name=senha]", "errada")
        pagina.click("#form-login button[type=submit]")
        pagina.wait_for_selector("#erro-login:not([hidden])")
        verdade("tela: senha errada mostra aviso", "inválidos" in pagina.inner_text("#erro-login"))

        pagina.fill("input[name=senha]", "admin123")
        pagina.click("#form-login button[type=submit]")
        pagina.wait_for_selector("#indicadores .indicador")
        total = pagina.inner_text("#indicadores .indicador:first-child .indicador__numero")
        verdade("tela: painel mostra o total de chamados", int(total) >= 21)
        cartoes = pagina.locator("#painel-lista .cartao-chamado").count()
        verdade("tela: quadro mostra os chamados em andamento", cartoes >= 13)

        pagina.click("[data-tela=chamados]")
        pagina.wait_for_selector("#lista-chamados tbody tr")
        verdade("tela: lista de chamados", pagina.locator("#lista-chamados tbody tr").count() >= 21)
        pagina.select_option("#filtro-status", "CANCELADO")
        pagina.wait_for_function("[...document.querySelectorAll('#lista-chamados tbody tr')].length > 0 && "
                                 "[...document.querySelectorAll('#lista-chamados tbody tr')].every(l => l.innerText.includes('Cancelado'))")
        verdade("tela: filtro por status", True)
        pagina.select_option("#filtro-status", "")

        pagina.click("#chamados [data-acao=novo-chamado]")
        pagina.fill("#form-chamado input[name=titulo]", "Chamado aberto pela tela")
        pagina.fill("#form-chamado textarea[name=descricao]", "Teste do navegador")
        pagina.click("#form-chamado button.botao--primario")
        pagina.wait_for_selector("#botao-atribuir")
        pagina.click("#botao-atribuir")
        pagina.wait_for_selector("[data-acao-chamado=resolver]")
        pagina.fill("#form-interacao input[name=mensagem]", "Mensagem pela tela")
        pagina.click("#form-interacao button")
        pagina.wait_for_selector("text=Mensagem pela tela")
        pagina.click("[data-acao-chamado=resolver]")
        pagina.wait_for_selector("#form-avaliacao")
        pagina.click("#form-avaliacao button")
        pagina.wait_for_selector(".estrelas")
        verdade("tela: abrir, atribuir, conversar, resolver e avaliar", "Fechado" in pagina.inner_text(".etapa--atual"))
        pagina.click(".modal__topo [data-acao=fechar-modal]")

        pagina.click("[data-tela=clientes]")
        pagina.wait_for_selector("#lista-clientes tbody tr")
        verdade("tela: lista de clientes", pagina.locator("#lista-clientes tbody tr").count() >= 10)
        pagina.click("#lista-clientes [data-ver-chamados]")
        pagina.wait_for_selector("#modal:not([hidden])")
        pagina.click(".modal__topo [data-acao=fechar-modal]")

        pagina.click("[data-tela=atendentes]")
        pagina.wait_for_selector("#lista-atendentes tbody tr")
        verdade("tela: lista de atendentes", pagina.locator("#lista-atendentes tbody tr").count() >= 7)

        pagina.click("[data-tela=api]")
        pagina.frame_locator("#quadro-api").locator(".swagger-ui .opblock").first.wait_for()
        verdade("tela: aba API mostra o Swagger", True)
        try:
            pagina.wait_for_function("() => { const ui = document.querySelector('#quadro-api').contentWindow.ui;"
                                     " return ui && ui.authSelectors.authorized() && ui.authSelectors.authorized().size > 0; }",
                                     timeout=20000)
            verdade("tela: Swagger recebe o token de quem está logado", True)
        except Exception:
            estado_ui = pagina.evaluate("() => { const ui = document.querySelector('#quadro-api').contentWindow.ui;"
                                        " return ui ? JSON.stringify(ui.authSelectors.definitionsToAuthorize()) : 'sem ui'; }")
            verdade(f"tela: Swagger recebe o token de quem está logado ({estado_ui})", False)

        pagina.click(".menu .tema button[data-tema=claro]")
        verdade("tela: troca para o tema claro", pagina.evaluate("document.documentElement.dataset.tema") == "claro")
        pagina.click("#botao-sair")
        verdade("tela: sair volta para o login", pagina.is_visible("#tela-login"))
        navegador.close()

    verdade("tela: nenhum erro no console do navegador", not erros)
    for erro in erros:
        falhas.append(erro)


if __name__ == "__main__":
    try:
        testar_api()
        if len(sys.argv) > 1:
            testar_tela(sys.argv[1])
    except Exception as erro:
        falhas.append(f"o teste parou no meio: {type(erro).__name__}: {erro}")
    print()
    if falhas:
        print(f"{len(falhas)} FALHA(S):")
        for falha in falhas:
            print(" -", falha)
        resumo = "%0A".join(f.replace("%", "%25").replace("\n", " ") for f in falhas)
        print(f"::error title={len(falhas)} falha(s) no teste ponta a ponta::{resumo}"[:6000])
        sys.exit(1)
    print("TUDO OK")
