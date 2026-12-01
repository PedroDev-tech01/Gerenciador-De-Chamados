/*
 * Central de Chamados: tela web do sistema.
 * JavaScript puro (sem framework): conversa com a API REST em /api usando o token JWT.
 */
'use strict';

// ===================== Textos e regras =====================

const ROTULOS = {
    status: {
        ABERTO: 'Aberto', EM_ATENDIMENTO: 'Em atendimento', AGUARDANDO_CLIENTE: 'Aguardando cliente',
        RESOLVIDO: 'Resolvido', FECHADO: 'Fechado', CANCELADO: 'Cancelado'
    },
    tipo: { MANUTENCAO: 'Manutenção', VENDAS: 'Vendas' },
    prioridade: { BAIXA: 'Baixa', MEDIA: 'Média', ALTA: 'Alta', CRITICA: 'Crítica' },
    categoria: {
        HARDWARE: 'Hardware', SOFTWARE: 'Software', REDE: 'Rede', PREDIAL: 'Predial',
        ORCAMENTO: 'Orçamento', NEGOCIACAO: 'Negociação', POS_VENDA: 'Pós-venda', TROCA_DEVOLUCAO: 'Troca/devolução'
    },
    tipoAutor: { CLIENTE: 'Cliente', ATENDENTE: 'Atendente', SISTEMA: 'Sistema' },
    canal: { EMAIL: 'E-mail', WHATSAPP: 'WhatsApp', SMS: 'SMS' },
    // Ações (padrão Command no back-end: ICommand + AcaoChamadoFactory)
    acao: {
        'iniciar-atendimento': 'Iniciar atendimento', 'aguardar-cliente': 'Aguardar cliente',
        'resolver': 'Resolver', 'reabrir': 'Reabrir', 'fechar': 'Fechar', 'cancelar': 'Cancelar'
    }
};

const CATEGORIAS_POR_TIPO = {
    MANUTENCAO: ['HARDWARE', 'SOFTWARE', 'REDE', 'PREDIAL'],
    VENDAS: ['ORCAMENTO', 'NEGOCIACAO', 'POS_VENDA', 'TROCA_DEVOLUCAO']
};

const STATUS_FINAIS = ['FECHADO', 'CANCELADO'];
const STATUS_ATIVOS = ['ABERTO', 'EM_ATENDIMENTO', 'AGUARDANDO_CLIENTE'];

const CORES_STATUS = {
    ABERTO: 'var(--azul)', EM_ATENDIMENTO: 'var(--amarelo)', AGUARDANDO_CLIENTE: 'var(--roxo)',
    RESOLVIDO: 'var(--verde)', FECHADO: 'var(--cinza)', CANCELADO: 'var(--vermelho)'
};

// ===================== Tema escuro / claro =====================

function aplicarTema(tema) {
    document.documentElement.dataset.tema = tema;
    document.querySelectorAll('.tema button').forEach(botao => {
        botao.setAttribute('aria-pressed', String(botao.dataset.tema === tema));
    });
    try { localStorage.setItem('tema', tema); } catch (e) { /* navegador sem armazenamento */ }
}

document.querySelectorAll('.tema button').forEach(botao => {
    botao.addEventListener('click', () => aplicarTema(botao.dataset.tema));
});
aplicarTema(document.documentElement.dataset.tema || 'escuro');

// ===================== Estado da tela =====================

const estado = {
    token: sessionStorage.getItem('token'),
    clientes: [],
    atendentes: [],
    telaAtual: 'painel'
};

const $ = (seletor, raiz = document) => raiz.querySelector(seletor);
const $$ = (seletor, raiz = document) => [...raiz.querySelectorAll(seletor)];

// ===================== Utilidades =====================

/** Escapa texto antes de colocar no HTML (evita XSS). */
function esc(valor) {
    return String(valor ?? '').replace(/[&<>"']/g, c => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    })[c]);
}

function dataHora(iso) {
    if (!iso) return '-';
    return new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

function dinheiro(valor) {
    if (valor === null || valor === undefined) return '-';
    return Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function duracao(ms) {
    const minutos = Math.round(Math.abs(ms) / 60000);
    const dias = Math.floor(minutos / 1440);
    const horas = Math.floor((minutos % 1440) / 60);
    if (dias > 0) return `${dias}d ${horas}h`;
    if (horas > 0) return `${horas}h ${minutos % 60}min`;
    return `${minutos}min`;
}

// Barra de prazo: quanto do SLA já passou desde a abertura do chamado
function barraDePrazo(c) {
    const data = `<div class="prazo__data">${dataHora(c.prazoAtendimento)}</div>`;
    if (!STATUS_ATIVOS.includes(c.status)) {
        const termino = c.dataFechamento ?? c.dataAtualizacao;
        const noPrazo = new Date(termino).getTime() <= new Date(c.prazoAtendimento).getTime();
        const texto = c.status === 'CANCELADO' ? 'Cancelado' : noPrazo ? 'Concluído no prazo' : 'Concluído com atraso';
        return `<div class="prazo prazo--concluido"><div class="prazo__texto">${texto}</div>
            <div class="prazo__data">em ${dataHora(termino)}</div></div>`;
    }
    const inicio = new Date(c.dataAbertura).getTime();
    const fim = new Date(c.prazoAtendimento).getTime();
    const agora = Date.now();
    const usado = Math.min(1, Math.max(0, (agora - inicio) / Math.max(1, fim - inicio)));
    const restante = fim - agora;
    const situacao = restante <= 0 ? 'prazo--atrasado' : usado > 0.75 ? 'prazo--alerta' : '';
    const texto = restante <= 0 ? `Atrasado há ${duracao(restante)}` : `Faltam ${duracao(restante)}`;
    return `<div class="prazo ${situacao}">
        <div class="prazo__texto">${texto}</div>
        <div class="prazo__barra"><span style="width:${Math.round(usado * 100)}%"></span></div>
        ${data}</div>`;
}

function formatarTelefone(numero) {
    const d = String(numero ?? '').replace(/\D/g, '');
    if (d.length === 11) return `(${d.slice(0, 2)}) ${d.slice(2, 7)}-${d.slice(7)}`;
    if (d.length === 10) return `(${d.slice(0, 2)}) ${d.slice(2, 6)}-${d.slice(6)}`;
    return numero ?? '';
}

function formatarDocumento(numero) {
    const d = String(numero ?? '').replace(/\D/g, '');
    if (d.length === 11) return `${d.slice(0, 3)}.${d.slice(3, 6)}.${d.slice(6, 9)}-${d.slice(9)}`;
    if (d.length === 14) return `${d.slice(0, 2)}.${d.slice(2, 5)}.${d.slice(5, 8)}/${d.slice(8, 12)}-${d.slice(12)}`;
    return numero ?? '';
}

function iniciais(nome) {
    const partes = String(nome ?? '').trim().split(/\s+/).filter(Boolean);
    if (partes.length === 0) return '?';
    return (partes[0][0] + (partes.length > 1 ? partes[partes.length - 1][0] : '')).toUpperCase();
}

function pessoa(nome, vazio = 'Sem atendente') {
    if (!nome) return `<span class="pessoa pessoa--vazia"><span class="avatar">?</span>${esc(vazio)}</span>`;
    return `<span class="pessoa"><span class="avatar">${esc(iniciais(nome))}</span>${esc(nome)}</span>`;
}

function etiqueta(texto, classe = '') {
    return `<span class="etiqueta ${classe}">${esc(texto)}</span>`;
}

function etiquetaStatus(status) {
    return etiqueta(ROTULOS.status[status], `status-${status}`);
}

function etiquetaPrioridade(prioridade) {
    return etiqueta(ROTULOS.prioridade[prioridade], `prioridade-${prioridade}`);
}

function opcoes(mapa, selecionado = '') {
    return Object.entries(mapa)
        .map(([valor, texto]) => `<option value="${valor}" ${valor === selecionado ? 'selected' : ''}>${esc(texto)}</option>`)
        .join('');
}

function avisar(mensagem, erro = false) {
    const aviso = document.createElement('div');
    aviso.className = `aviso ${erro ? 'aviso--erro' : ''}`;
    aviso.textContent = mensagem;
    $('#avisos').appendChild(aviso);
    setTimeout(() => aviso.remove(), erro ? 6000 : 3500);
}

function dadosDoFormulario(formulario) {
    return Object.fromEntries(new FormData(formulario).entries());
}

function nomeCliente(id) {
    return estado.clientes.find(c => c.id === id)?.nome ?? '-';
}

function nomeAtendente(id) {
    if (!id) return 'Sem atendente';
    return estado.atendentes.find(a => a.id === id)?.nome ?? '-';
}

const atendenteDoChamado = c => c.atendenteNome ?? 'Sem atendente';

function perfis() {
    if (!estado.token) return [];
    try {
        const conteudo = JSON.parse(atob(estado.token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
        return conteudo.roles ?? [];
    } catch {
        return [];
    }
}

function usuarioLogado() {
    try {
        return JSON.parse(atob(estado.token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/'))).sub;
    } catch {
        return '';
    }
}

const ehAdmin = () => perfis().includes('ADMIN');

// ===================== Comunicação com a API =====================

async function api(caminho, { metodo = 'GET', corpo } = {}) {
    const cabecalhos = { 'Content-Type': 'application/json' };
    if (estado.token) cabecalhos.Authorization = `Bearer ${estado.token}`;

    const resposta = await fetch(`/api${caminho}`, {
        method: metodo,
        headers: cabecalhos,
        body: corpo === undefined ? undefined : JSON.stringify(corpo)
    });

    if (resposta.status === 401 && caminho !== '/auth/token') {
        sair();
        throw new Error('Sua sessão expirou. Entre novamente.');
    }
    if (resposta.status === 204) return null;

    const texto = await resposta.text();
    const ehJson = (resposta.headers.get('Content-Type') ?? '').includes('json');
    const dados = texto && ehJson ? JSON.parse(texto) : null;
    if (!resposta.ok) {
        const falha = new Error(mensagemDeErro(dados, resposta.status));
        falha.status = resposta.status;
        throw falha;
    }
    return dados;
}

/** Transforma o ProblemDetail (RFC 7807) devolvido pela API numa frase legível. */
function mensagemDeErro(problema, status) {
    if (status === 403) return 'Seu perfil não tem permissão para isso.';
    if (!problema) return `Erro ${status}`;
    const campos = problema.campos
        ? ' ' + Object.entries(problema.campos).map(([campo, erro]) => `${campo}: ${erro}`).join('; ')
        : '';
    return `${problema.detail ?? problema.title ?? 'Erro'}${campos}`;
}

// ===================== Login =====================

$('#form-login').addEventListener('submit', async evento => {
    evento.preventDefault();
    const erro = $('#erro-login');
    erro.hidden = true;
    try {
        const { token } = await api('/auth/token', { metodo: 'POST', corpo: dadosDoFormulario(evento.target) });
        estado.token = token;
        sessionStorage.setItem('token', token);
        await iniciar();
    } catch (falha) {
        erro.textContent = falha.status === 401
            ? 'Usuário ou senha inválidos.'
            : 'Não foi possível conectar ao servidor da API. Verifique se ele está no ar.';
        erro.hidden = false;
    }
});

function sair() {
    estado.token = null;
    sessionStorage.removeItem('token');
    $('#tela-app').hidden = true;
    $('#tela-login').hidden = false;
}

$('#botao-sair').addEventListener('click', sair);

async function iniciar() {
    $('#tela-login').hidden = true;
    $('#tela-app').hidden = false;
    $('#usuario-nome').textContent = usuarioLogado();
    $('#usuario-perfil').textContent = perfis().join(', ');
    $$('.so-admin').forEach(elemento => { elemento.hidden = !ehAdmin(); });
    await carregarCadastros();
    mostrarTela(estado.telaAtual);
}

async function carregarCadastros() {
    const [clientes, atendentes] = await Promise.all([
        api('/clientes?size=100&sort=nome'),
        api('/atendentes?size=100&sort=nome')
    ]);
    estado.clientes = clientes.conteudo;
    estado.atendentes = atendentes.conteudo;
}

// ===================== Documentação da API (Swagger) =====================

// O Swagger abre dentro da tela e já recebe o token de quem está logado.
async function carregarApi() {
    const quadro = $('#quadro-api');
    if (!quadro.getAttribute('src')) {
        quadro.addEventListener('load', () => {
            const estilo = quadro.contentDocument.createElement('style');
            estilo.textContent = '.swagger-ui .topbar { display: none; } .swagger-ui .information-container { padding-top: 8px; }';
            quadro.contentDocument.head.appendChild(estilo);
        });
        quadro.setAttribute('src', '/swagger-ui.html');
    }
    let tentativas = 0;
    const entregarToken = setInterval(() => {
        tentativas += 1;
        const swagger = quadro.contentWindow?.ui;
        swagger?.preauthorizeApiKey?.('bearer', estado.token);
        const logado = swagger?.authSelectors?.authorized()?.size > 0;
        if (logado || tentativas > 240) clearInterval(entregarToken);
    }, 250);
}

// ===================== Navegação =====================

$$('.menu__item').forEach(botao => botao.addEventListener('click', () => mostrarTela(botao.dataset.tela)));

function mostrarTela(nome) {
    estado.telaAtual = nome;
    $$('.tela').forEach(tela => { tela.hidden = tela.id !== nome; });
    $$('.menu__item').forEach(item => item.classList.toggle('ativo', item.dataset.tela === nome));
    const carregar = { painel: carregarPainel, chamados: carregarChamados, clientes: carregarClientes, atendentes: carregarAtendentes, api: carregarApi };
    carregar[nome]().catch(falha => avisar(falha.message, true));
}

// Botões com data-acao em qualquer lugar da página
document.addEventListener('click', evento => {
    const alvo = evento.target.closest('[data-acao]');
    if (!alvo) return;
    const acoes = {
        'novo-chamado': abrirFormularioChamado,
        'novo-cliente': () => abrirFormularioCliente(),
        'novo-atendente': abrirFormularioAtendente,
        'fechar-modal': fecharModal
    };
    acoes[alvo.dataset.acao]?.();
});

document.addEventListener('keydown', evento => {
    if (evento.key === 'Escape') fecharModal();
});

// ===================== Painel =====================

async function carregarPainel() {
    const [indicadores, pagina] = await Promise.all([
        api('/chamados/indicadores'),
        api('/chamados?size=100&sort=prazoAtendimento,asc')
    ]);

    const cartoes = [
        { rotulo: 'Total de chamados', numero: indicadores.total, cor: 'var(--texto)', status: '' },
        ...STATUS_ATIVOS.concat('RESOLVIDO').map(status => ({
            rotulo: ROTULOS.status[status], numero: indicadores.porStatus[status] ?? 0,
            cor: CORES_STATUS[status], status
        })),
        { rotulo: 'Atrasados', numero: indicadores.atrasados, cor: 'var(--vermelho)', status: 'ATRASADOS' }
    ];
    $('#indicadores').innerHTML = cartoes.map(c => `
        <div class="indicador" style="--cor:${c.cor}" data-status="${c.status}">
            <div class="indicador__numero">${c.numero}</div>
            <div class="indicador__rotulo">${esc(c.rotulo)}</div>
        </div>`).join('');
    $$('#indicadores .indicador').forEach(cartao => cartao.addEventListener('click', () => {
        $('#filtro-status').value = cartao.dataset.status;
        mostrarTela('chamados');
    }));

    const ativos = pagina.conteudo.filter(c => STATUS_ATIVOS.includes(c.status));
    const atrasados = ativos.filter(c => c.atrasado).length;
    const hoje = new Date().toLocaleDateString('pt-BR', { weekday: 'long', day: 'numeric', month: 'long' });
    $('#painel-data').textContent = hoje.charAt(0).toUpperCase() + hoje.slice(1);
    $('#painel-resumo').innerHTML = ativos.length === 0
        ? 'Nenhum chamado em andamento.'
        : `${ativos.length} ${ativos.length === 1 ? 'chamado em andamento' : 'chamados em andamento'}`
          + (atrasados > 0 ? `, <b class="texto-atrasado">${atrasados} fora do prazo</b>.` : ', todos dentro do prazo.');
    atualizarContador(ativos.length);
    $('#painel-lista').innerHTML = quadroChamados(ativos);
    ligarLinhasDeChamado('#painel-lista');
}

function atualizarContador(quantidade) {
    const contador = $('#contador-ativos');
    contador.textContent = quantidade;
    contador.hidden = quantidade === 0;
}

// Quadro de ordens de serviço: uma coluna por situação, cartões ordenados pelo prazo
function quadroChamados(chamados) {
    return STATUS_ATIVOS.map(status => {
        const daColuna = chamados.filter(c => c.status === status);
        const cartoes = daColuna.length === 0
            ? '<p class="quadro__vazio">Nada aqui.</p>'
            : daColuna.map(c => `
                <article class="cartao-chamado prioridade-borda-${esc(c.prioridade)}" data-id="${esc(c.id)}" tabindex="0">
                    <div class="cartao-chamado__topo">
                        ${etiquetaPrioridade(c.prioridade)}
                        <span class="protocolo">${esc(c.protocolo)}</span>
                    </div>
                    <h3 class="cartao-chamado__titulo">${esc(c.titulo)}</h3>
                    <p class="cartao-chamado__tipo">${esc(ROTULOS.tipo[c.tipo])}, ${esc(ROTULOS.categoria[c.categoria]).toLowerCase()}</p>
                    <div class="cartao-chamado__pessoas">${pessoa(c.clienteNome)}${pessoa(c.atendenteNome)}</div>
                    ${barraDePrazo(c)}
                </article>`).join('');
        return `<section class="quadro__coluna">
            <header class="quadro__titulo"><span class="etiqueta status-${status}">${esc(ROTULOS.status[status])}</span><span class="quadro__total">${daColuna.length}</span></header>
            ${cartoes}
        </section>`;
    }).join('');
}

// ===================== Chamados =====================

$('#filtro-status').insertAdjacentHTML('beforeend', opcoes(ROTULOS.status) + '<option value="ATRASADOS">Atrasados</option>');
$('#filtro-tipo').insertAdjacentHTML('beforeend', opcoes(ROTULOS.tipo));
$('#filtro-prioridade').insertAdjacentHTML('beforeend', opcoes(ROTULOS.prioridade));
['#filtro-status', '#filtro-tipo', '#filtro-prioridade'].forEach(id =>
    $(id).addEventListener('change', () => carregarChamados().catch(falha => avisar(falha.message, true))));

async function carregarChamados() {
    const parametros = new URLSearchParams({ size: 100, sort: 'dataAbertura,desc' });
    const somenteAtrasados = $('#filtro-status').value === 'ATRASADOS';
    [['status', '#filtro-status'], ['tipo', '#filtro-tipo'], ['prioridade', '#filtro-prioridade']]
        .filter(([, id]) => $(id).value && !(id === '#filtro-status' && somenteAtrasados))
        .forEach(([nome, id]) => parametros.set(nome, $(id).value));
    const pagina = await api(`/chamados?${parametros}`);
    const emAndamento = c => STATUS_ATIVOS.includes(c.status);
    const encontrados = somenteAtrasados ? pagina.conteudo.filter(c => c.atrasado) : pagina.conteudo;
    const chamados = [...encontrados.filter(emAndamento).sort((a, b) => a.prazoAtendimento.localeCompare(b.prazoAtendimento)),
                      ...encontrados.filter(c => !emAndamento(c))];
    $('#lista-chamados').innerHTML = tabelaChamados(chamados, 'Nenhum chamado encontrado com esses filtros.');
    ligarLinhasDeChamado('#lista-chamados');
}

function tabelaChamados(chamados, textoVazio) {
    if (chamados.length === 0) return `<div class="vazio">${esc(textoVazio)}</div>`;
    const linhas = chamados.map(c => `
        <tr class="clicavel linha-prioridade-${esc(c.prioridade)}" data-id="${esc(c.id)}">
            <td><div><b>${esc(c.titulo)}</b></div>
                <div class="sutil tipo-chamado">${esc(ROTULOS.tipo[c.tipo])}, ${esc(ROTULOS.categoria[c.categoria]).toLowerCase()}</div>
                <div class="protocolo">${esc(c.protocolo)}</div></td>
            <td><div class="pessoas"><span class="sutil">Cliente</span>${pessoa(c.clienteNome)}
                <span class="sutil">Atendente</span>${pessoa(c.atendenteNome)}</div></td>
            <td>${etiquetaPrioridade(c.prioridade)}</td>
            <td>${etiquetaStatus(c.status)}</td>
            <td>${barraDePrazo(c)}</td>
        </tr>`).join('');
    return `<table class="tabela">
        <thead><tr><th>Chamado</th><th>Cliente e atendente</th><th>Prioridade</th><th>Status</th><th>Prazo</th></tr></thead>
        <tbody>${linhas}</tbody></table>`;
}

// Etapas do chamado, na ordem em que ele passa por elas
function linhaDoTempo(status) {
    if (status === 'CANCELADO') {
        return `<ol class="etapas"><li class="etapa etapa--feita">Aberto</li><li class="etapa etapa--cancelada">Cancelado</li></ol>`;
    }
    const etapas = ['ABERTO', 'EM_ATENDIMENTO', 'RESOLVIDO', 'FECHADO'];
    const atual = etapas.indexOf(status === 'AGUARDANDO_CLIENTE' ? 'EM_ATENDIMENTO' : status);
    return `<ol class="etapas">${etapas.map((etapa, i) => {
        const classe = i < atual ? 'etapa--feita' : i === atual ? 'etapa--atual' : '';
        const nome = i === atual && status === 'AGUARDANDO_CLIENTE' ? 'Aguardando cliente' : ROTULOS.status[etapa];
        return `<li class="etapa ${classe}">${esc(nome)}</li>`;
    }).join('')}</ol>`;
}

function ligarLinhasDeChamado(container) {
    $$(`${container} [data-id]`).forEach(linha => {
        linha.addEventListener('click', () => abrirDetalheChamado(linha.dataset.id));
        linha.addEventListener('keydown', evento => {
            if (evento.key === 'Enter') abrirDetalheChamado(linha.dataset.id);
        });
    });
}

function abrirFormularioChamado() {
    const clientesAtivos = estado.clientes.filter(c => c.ativo);
    if (clientesAtivos.length === 0) {
        avisar('Cadastre um cliente antes de abrir um chamado.', true);
        return;
    }
    abrirModal('Novo chamado', `
        <form id="form-chamado" class="formulario">
            <label class="inteiro">Cliente
                <select name="clienteId" required>${clientesAtivos.map(c =>
                    `<option value="${esc(c.id)}">${esc(c.nome)}${c.vip ? ' (VIP)' : ''}</option>`).join('')}</select>
            </label>
            <label class="inteiro">Título<input name="titulo" maxlength="120" required placeholder="Ex.: Impressora não liga"></label>
            <label class="inteiro">Descrição<textarea name="descricao" maxlength="4000" required placeholder="Explique o problema ou o pedido"></textarea></label>
            <label>Tipo<select name="tipo" id="campo-tipo">${opcoes(ROTULOS.tipo)}</select></label>
            <label>Categoria<select name="categoria" id="campo-categoria"></select></label>
            <label>Prioridade<select name="prioridade">${opcoes(ROTULOS.prioridade, 'MEDIA')}</select></label>
            <label>Local do atendimento<input name="localAtendimento" maxlength="200" placeholder="Opcional"></label>
            <label id="campo-valor" class="inteiro">Valor estimado (R$)<input name="valorEstimado" type="number" min="0" step="0.01" placeholder="Opcional"></label>
            <div class="acoes">
                <button type="button" class="botao botao--fantasma" data-acao="fechar-modal">Cancelar</button>
                <button class="botao botao--primario">Abrir chamado</button>
            </div>
        </form>`);

    const atualizarCategorias = () => {
        const tipo = $('#campo-tipo').value;
        $('#campo-categoria').innerHTML = CATEGORIAS_POR_TIPO[tipo]
            .map(cat => `<option value="${cat}">${esc(ROTULOS.categoria[cat])}</option>`).join('');
        $('#campo-valor').hidden = tipo !== 'VENDAS';
    };
    $('#campo-tipo').addEventListener('change', atualizarCategorias);
    atualizarCategorias();

    $('#form-chamado').addEventListener('submit', async evento => {
        evento.preventDefault();
        const dados = dadosDoFormulario(evento.target);
        dados.valorEstimado = dados.tipo === 'VENDAS' && dados.valorEstimado ? Number(dados.valorEstimado) : null;
        dados.localAtendimento = dados.localAtendimento || null;
        try {
            const chamado = await api('/chamados', { metodo: 'POST', corpo: dados });
            avisar(`Chamado ${chamado.protocolo} aberto! Prazo: ${dataHora(chamado.prazoAtendimento)}`);
            await abrirDetalheChamado(chamado.id);
            recarregarTelaAtual();
        } catch (falha) {
            avisar(falha.message, true);
        }
    });
}

async function abrirDetalheChamado(id) {
    try {
        const [chamado, interacoes] = await Promise.all([
            api(`/chamados/${id}`),
            api(`/chamados/${id}/interacoes`)
        ]);
        const avaliacao = chamado.status === 'FECHADO'
            ? await api(`/chamados/${id}/avaliacao`).catch(() => null)
            : null;
        abrirModal(chamado.titulo, htmlDetalhe(chamado, interacoes, avaliacao));
        ligarAcoesDoDetalhe(chamado);
    } catch (falha) {
        avisar(falha.message, true);
    }
}

function htmlDetalhe(c, interacoes, avaliacao) {
    const finalizado = STATUS_FINAIS.includes(c.status);
    const cliente = estado.clientes.find(cl => cl.id === c.clienteId);

    const blocoAtribuicao = finalizado ? '' : `
        <div class="bloco">
            <h3>Atendente responsável</h3>
            <div class="linha">
                <select id="campo-atendente">
                    <option value="">Automático (quem tem menos chamados)</option>
                    ${estado.atendentes.filter(a => a.ativo && a.especialidade === c.tipo)
                        .map(a => `<option value="${esc(a.id)}">${esc(a.nome)}</option>`).join('')}
                </select>
                <button class="botao" id="botao-atribuir">Atribuir</button>
            </div>
        </div>`;

    const blocoStatus = c.acoesPermitidas.length === 0 ? '' : `
        <div class="bloco">
            <h3>Ações</h3>
            <textarea id="campo-observacao" placeholder="Observação (opcional), vai para o histórico"></textarea>
            <div class="linha" style="margin-top:10px">
                ${c.acoesPermitidas.map(acao => `
                    <button class="botao ${acao === 'cancelar' ? 'botao--perigo' : ''}" data-acao-chamado="${esc(acao)}">
                        ${esc(ROTULOS.acao[acao] ?? acao)}
                    </button>`).join('')}
            </div>
        </div>`;

    const blocoAvaliacao = c.status === 'RESOLVIDO' ? `
        <div class="bloco">
            <h3>Avaliação do cliente</h3>
            <form id="form-avaliacao" class="formulario">
                <label>Nota
                    <select name="nota">${[5, 4, 3, 2, 1].map(n => `<option value="${n}">${'★'.repeat(n)}${'☆'.repeat(5 - n)} (${n})</option>`).join('')}</select>
                </label>
                <label class="caixa-selecao"><input type="checkbox" name="problemaResolvido" checked> Problema resolvido</label>
                <label class="inteiro">Comentário<textarea name="comentario" maxlength="1000" placeholder="Opcional"></textarea></label>
                <div class="acoes"><button class="botao botao--primario">Avaliar e fechar chamado</button></div>
            </form>
        </div>` : '';

    const blocoAvaliacaoFeita = avaliacao ? `
        <div class="bloco">
            <h3>Avaliação do cliente</h3>
            <div class="estrelas">${'★'.repeat(avaliacao.nota)}${'☆'.repeat(5 - avaliacao.nota)}</div>
            <p>${esc(avaliacao.comentario || 'Sem comentário.')}</p>
            <small class="sutil">${avaliacao.problemaResolvido ? 'Problema resolvido' : 'Problema não resolvido'}, em ${dataHora(avaliacao.dataAvaliacao)}</small>
        </div>` : '';

    const blocoMensagem = finalizado ? '' : `
        <form id="form-interacao" class="linha">
            <select name="tipoAutor" style="flex:0 0 150px">${opcoes({ ATENDENTE: 'Atendente', CLIENTE: 'Cliente' })}</select>
            <input name="mensagem" maxlength="2000" required placeholder="Escreva uma mensagem…">
            <button class="botao">Enviar</button>
        </form>`;

    return `
        ${linhaDoTempo(c.status)}
        <div class="detalhe__cabeca">
            ${etiquetaPrioridade(c.prioridade)}
            ${etiqueta(ROTULOS.tipo[c.tipo])} ${etiqueta(ROTULOS.categoria[c.categoria])}
            ${c.atrasado ? etiqueta('Atrasado', 'atrasado') : ''}
            <span class="protocolo">Protocolo ${esc(c.protocolo)}</span>
        </div>
        <div class="dados">
            <div class="dado"><small>Cliente</small>${pessoa(c.clienteNome)} ${cliente?.vip ? etiqueta('VIP', 'vip') : ''}</div>
            <div class="dado"><small>Atendente</small>${pessoa(c.atendenteNome)}</div>
            <div class="dado"><small>Aberto em</small>${dataHora(c.dataAbertura)}</div>
            <div class="dado"><small>Prazo (SLA)</small>${barraDePrazo(c)}</div>
            ${c.localAtendimento ? `<div class="dado"><small>Local</small>${esc(c.localAtendimento)}</div>` : ''}
            ${c.valorEstimado !== null ? `<div class="dado"><small>Valor estimado</small>${dinheiro(c.valorEstimado)}</div>` : ''}
            ${c.dataFechamento ? `<div class="dado"><small>Finalizado em</small>${dataHora(c.dataFechamento)}</div>` : ''}
        </div>
        <p class="descricao">${esc(c.descricao)}</p>
        ${blocoAtribuicao}
        ${blocoStatus}
        ${blocoAvaliacao}
        ${blocoAvaliacaoFeita}
        <div class="bloco">
            <h3>Histórico (${interacoes.length})</h3>
            <ul class="historico">
                ${interacoes.map(i => `
                    <li class="mensagem mensagem--${i.tipoAutor}">
                        <div class="mensagem__autor">${i.tipoAutor === 'SISTEMA' ? dataHora(i.dataHora) : `${esc(i.autor)} (${esc(ROTULOS.tipoAutor[i.tipoAutor]).toLowerCase()}), ${dataHora(i.dataHora)}`}</div>
                        ${esc(i.mensagem)}
                    </li>`).join('')}
            </ul>
            ${blocoMensagem}
        </div>`;
}

function ligarAcoesDoDetalhe(chamado) {
    const executar = async (acao, mensagemSucesso) => {
        try {
            await acao();
            avisar(mensagemSucesso);
            await abrirDetalheChamado(chamado.id);
            recarregarTelaAtual();
        } catch (falha) {
            avisar(falha.message, true);
        }
    };

    $('#botao-atribuir')?.addEventListener('click', () => {
        const atendenteId = $('#campo-atendente').value;
        executar(() => api(`/chamados/${chamado.id}/atribuicao`, {
            metodo: 'POST', corpo: atendenteId ? { atendenteId } : {}
        }), 'Atendente atribuído.');
    });

    $$('[data-acao-chamado]').forEach(botao => botao.addEventListener('click', () => {
        const acao = botao.dataset.acaoChamado;
        const observacao = $('#campo-observacao').value.trim() || null;
        executar(() => api(`/chamados/${chamado.id}/acoes/${acao}`, { metodo: 'POST', corpo: { observacao } }),
            `Ação executada: ${ROTULOS.acao[acao] ?? acao}.`);
    }));

    $('#form-interacao')?.addEventListener('submit', evento => {
        evento.preventDefault();
        executar(() => api(`/chamados/${chamado.id}/interacoes`, { metodo: 'POST', corpo: dadosDoFormulario(evento.target) }),
            'Mensagem registrada.');
    });

    $('#form-avaliacao')?.addEventListener('submit', evento => {
        evento.preventDefault();
        const formulario = evento.target;
        const corpo = {
            nota: Number(formulario.nota.value),
            comentario: formulario.comentario.value.trim() || null,
            problemaResolvido: formulario.problemaResolvido.checked
        };
        executar(() => api(`/chamados/${chamado.id}/avaliacao`, { metodo: 'POST', corpo }),
            'Avaliação registrada. Chamado fechado.');
    });
}

// ===================== Clientes =====================

async function carregarClientes() {
    await carregarCadastros();
    if (estado.clientes.length === 0) {
        $('#lista-clientes').innerHTML = '<div class="vazio">Nenhum cliente cadastrado.</div>';
        return;
    }
    $('#lista-clientes').innerHTML = `<table class="tabela">
        <thead><tr><th>Nome</th><th>Contato</th><th>CPF/CNPJ</th><th></th></tr></thead>
        <tbody>${estado.clientes.map(c => `
            <tr>
                <td><div class="pessoa pessoa--forte"><span class="avatar">${esc(iniciais(c.nome))}</span><div>${esc(c.nome)} ${c.vip ? etiqueta('VIP', 'vip') : ''} ${c.ativo ? '' : etiqueta('Inativo', 'status-CANCELADO')}<br><small class="sutil">${esc(c.empresa ?? '')}</small></div></div></td>
                <td class="contato">${esc(c.email)}<br><small class="sutil sem-quebra">${esc(formatarTelefone(c.telefone))}, avisos por ${esc(c.canalPreferido === 'EMAIL' || !c.canalPreferido ? 'e-mail' : ROTULOS.canal[c.canalPreferido])}</small></td>
                <td class="sem-quebra">${esc(formatarDocumento(c.documento))}</td>
                <td class="acoes">
                    <button class="botao botao--pequeno" data-ver-chamados="${esc(c.id)}">Chamados</button>
                    <button class="botao botao--pequeno" data-editar-cliente="${esc(c.id)}">Editar</button>
                    ${ehAdmin() && c.ativo ? `<button class="botao botao--pequeno botao--perigo" data-desativar-cliente="${esc(c.id)}">Desativar</button>` : ''}
                </td>
            </tr>`).join('')}</tbody></table>`;

    $$('[data-editar-cliente]').forEach(b => b.addEventListener('click', () =>
        abrirFormularioCliente(estado.clientes.find(c => c.id === b.dataset.editarCliente))));
    $$('[data-ver-chamados]').forEach(b => b.addEventListener('click', () => mostrarChamadosDoCliente(b.dataset.verChamados)));
    $$('[data-desativar-cliente]').forEach(b => b.addEventListener('click', async () => {
        if (!confirm('Desativar este cliente? Ele não poderá abrir novos chamados.')) return;
        try {
            await api(`/clientes/${b.dataset.desativarCliente}`, { metodo: 'DELETE' });
            avisar('Cliente desativado.');
            carregarClientes();
        } catch (falha) {
            avisar(falha.message, true);
        }
    }));
}

async function mostrarChamadosDoCliente(clienteId) {
    try {
        const pagina = await api(`/clientes/${clienteId}/chamados?size=100`);
        abrirModal(`Chamados de ${nomeCliente(clienteId)}`, tabelaChamados(pagina.conteudo, 'Este cliente ainda não abriu chamados.'));
        ligarLinhasDeChamado('#modal-corpo');
    } catch (falha) {
        avisar(falha.message, true);
    }
}

function abrirFormularioCliente(cliente = null) {
    const v = campo => esc(cliente?.[campo] ?? '');
    abrirModal(cliente ? 'Editar cliente' : 'Novo cliente', `
        <form id="form-cliente" class="formulario">
            <label class="inteiro">Nome<input name="nome" maxlength="120" required value="${v('nome')}"></label>
            <label>E-mail<input name="email" type="email" required value="${v('email')}"></label>
            <label>Telefone com DDD<input name="telefone" required placeholder="(11) 98765-4321" value="${v('telefone')}"></label>
            <label>CPF ou CNPJ<input name="documento" required placeholder="Somente números ou com pontuação" value="${v('documento')}"></label>
            <label>Empresa<input name="empresa" maxlength="120" placeholder="Opcional" value="${v('empresa')}"></label>
            <label>Avisar o cliente por<select name="canalPreferido">${opcoes(ROTULOS.canal, cliente?.canalPreferido ?? 'EMAIL')}</select></label>
            <label class="caixa-selecao inteiro"><input type="checkbox" name="vip" ${cliente?.vip ? 'checked' : ''}> Cliente VIP (prazo de atendimento pela metade)</label>
            <div class="acoes">
                <button type="button" class="botao botao--fantasma" data-acao="fechar-modal">Cancelar</button>
                <button class="botao botao--primario">${cliente ? 'Salvar' : 'Cadastrar'}</button>
            </div>
        </form>`);

    $('#form-cliente').addEventListener('submit', async evento => {
        evento.preventDefault();
        const dados = dadosDoFormulario(evento.target);
        dados.vip = evento.target.vip.checked;
        dados.empresa = dados.empresa || null;
        try {
            await api(cliente ? `/clientes/${cliente.id}` : '/clientes', { metodo: cliente ? 'PUT' : 'POST', corpo: dados });
            avisar(cliente ? 'Cliente atualizado.' : 'Cliente cadastrado.');
            fecharModal();
            carregarClientes();
        } catch (falha) {
            avisar(falha.message, true);
        }
    });
}

// ===================== Atendentes =====================

async function carregarAtendentes() {
    await carregarCadastros();
    if (estado.atendentes.length === 0) {
        $('#lista-atendentes').innerHTML = '<div class="vazio">Nenhum atendente cadastrado.</div>';
        return;
    }
    $('#lista-atendentes').innerHTML = `<table class="tabela">
        <thead><tr><th>Nome</th><th>Matrícula</th><th>E-mail</th><th>Especialidade</th><th>Situação</th><th></th></tr></thead>
        <tbody>${estado.atendentes.map(a => `
            <tr>
                <td><span class="pessoa pessoa--forte"><span class="avatar">${esc(iniciais(a.nome))}</span>${esc(a.nome)}</span></td>
                <td>${esc(a.matricula)}</td>
                <td>${esc(a.email)}</td>
                <td>${etiqueta(ROTULOS.tipo[a.especialidade])}</td>
                <td>${a.ativo ? etiqueta('Ativo', 'status-RESOLVIDO') : etiqueta('Inativo', 'status-CANCELADO')}</td>
                <td class="acoes">
                    <button class="botao botao--pequeno" data-chamados-atendente="${esc(a.id)}">Chamados</button>
                    ${ehAdmin() && a.ativo ? `<button class="botao botao--pequeno botao--perigo" data-desativar-atendente="${esc(a.id)}">Desativar</button>` : ''}
                </td>
            </tr>`).join('')}</tbody></table>`;

    $$('[data-chamados-atendente]').forEach(b => b.addEventListener('click', async () => {
        try {
            const pagina = await api(`/atendentes/${b.dataset.chamadosAtendente}/chamados?size=100`);
            abrirModal(`Chamados de ${nomeAtendente(b.dataset.chamadosAtendente)}`,
                tabelaChamados(pagina.conteudo, 'Nenhum chamado atribuído.'));
            ligarLinhasDeChamado('#modal-corpo');
        } catch (falha) {
            avisar(falha.message, true);
        }
    }));
    $$('[data-desativar-atendente]').forEach(b => b.addEventListener('click', async () => {
        if (!confirm('Desativar este atendente? Ele deixará de receber chamados.')) return;
        try {
            await api(`/atendentes/${b.dataset.desativarAtendente}`, { metodo: 'DELETE' });
            avisar('Atendente desativado.');
            carregarAtendentes();
        } catch (falha) {
            avisar(falha.message, true);
        }
    }));
}

function abrirFormularioAtendente() {
    abrirModal('Novo atendente', `
        <form id="form-atendente" class="formulario">
            <label class="inteiro">Nome<input name="nome" maxlength="120" required></label>
            <label>E-mail<input name="email" type="email" required></label>
            <label>Matrícula<input name="matricula" maxlength="30" required placeholder="Ex.: T003"></label>
            <label class="inteiro">Especialidade<select name="especialidade">${opcoes(ROTULOS.tipo)}</select></label>
            <div class="acoes">
                <button type="button" class="botao botao--fantasma" data-acao="fechar-modal">Cancelar</button>
                <button class="botao botao--primario">Cadastrar</button>
            </div>
        </form>`);

    $('#form-atendente').addEventListener('submit', async evento => {
        evento.preventDefault();
        try {
            await api('/atendentes', { metodo: 'POST', corpo: dadosDoFormulario(evento.target) });
            avisar('Atendente cadastrado.');
            fecharModal();
            carregarAtendentes();
        } catch (falha) {
            avisar(falha.message, true);
        }
    });
}

// ===================== Janela (modal) =====================

function abrirModal(titulo, html) {
    $('#modal-titulo').textContent = titulo;
    $('#modal-corpo').innerHTML = html;
    $('#modal').hidden = false;
}

function fecharModal() {
    $('#modal').hidden = true;
    $('#modal-corpo').innerHTML = '';
}

function recarregarTelaAtual() {
    mostrarTela(estado.telaAtual);
}

// ===================== Início =====================

if (estado.token) {
    iniciar().catch(() => sair());
}
