// Tela de sugestão de pedido.
// Quem faz a conta é o servidor (classes SugestaoPedido e ItemSugestao);
// aqui só mostramos o resultado e salvamos o fator de giro.

const seletor = document.getElementById('cliente');

async function iniciar() {
    try {
        const clientes = await api('GET', '/api/clientes');
        seletor.innerHTML = '<option value="">Escolha o cliente...</option>'
            + clientes.map(cliente => `<option value="${cliente.id}">${esc(cliente.nome)}</option>`).join('');

        const id = parametroDaUrl('cliente'); // veio da tela de envios?
        if (id) {
            seletor.value = id;
            carregarSugestao();
        }
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

async function carregarSugestao() {
    const area = document.getElementById('resultado');
    if (!seletor.value) {
        area.innerHTML = '';
        return;
    }
    try {
        const sugestao = await api('GET', '/api/sugestao/' + seletor.value);
        desenhar(sugestao);
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

function desenhar(sugestao) {
    const area = document.getElementById('resultado');

    if (!sugestao.dataContagemAtual) {
        area.innerHTML = '<p class="vazio" style="margin-top: 16px">Este cliente ainda não foi contado.</p>';
        return;
    }

    let html = `
        <div class="cartao" style="margin-top: 16px">
            <div>Contagem atual: <b>${formatarDataHora(sugestao.dataContagemAtual)}</b></div>
            <div>Contagem anterior: <b>${sugestao.dataContagemAnterior ? formatarDataHora(sugestao.dataContagemAnterior) : '—'}</b></div>
            <div class="formula">
                Vendeu = estoque anterior − estoque atual<br>
                Sugestão = vendeu × fator de giro − estoque atual
            </div>
        </div>`;

    if (!sugestao.dataContagemAnterior) {
        // Sem a contagem anterior ainda não há venda: só mostra o que foi contado.
        html += '<p class="aviso">Este cliente só tem uma contagem. A venda é calculada a partir da segunda.</p>';
        html += '<h2>Produtos contados</h2>' + sugestao.itens.map(desenharLinha).join('');
        area.innerHTML = html;
        return;
    }

    const comSugestao = sugestao.itens.filter(item => item.sugestao > 0);
    const semSugestao = sugestao.itens.filter(item => item.sugestao === 0);

    html += '<h2>Pedir</h2>';
    html += comSugestao.length
        ? comSugestao.map(desenharLinha).join('')
        : '<p class="vazio">Nada a pedir: o estoque cobre a venda de todos os produtos.</p>';

    if (semSugestao.length) {
        html += `<h2>Sem sugestão (${semSugestao.length})</h2>
                 <p class="texto-fraco">O estoque ainda cobre a venda. Suba o fator para pedir mesmo assim.</p>`;
        html += semSugestao.map(desenharLinha).join('');
    }

    html += `<div class="total-pedido">Total do pedido:
                <b>${comSugestao.length} produto(s) · ${sugestao.totalDeUnidades} un</b></div>`;

    area.innerHTML = html;
}

function desenharLinha(item) {
    const produto = item.produto;
    const temAnterior = item.estoqueAnterior !== null;

    let caixas = '';
    if (item.sugestao > 0 && produto.unidadesPorCaixa > 1) {
        const emCaixas = (item.sugestao / produto.unidadesPorCaixa).toFixed(1).replace('.', ',');
        caixas = `<div class="texto-fraco">≈ ${emCaixas} cx</div>`;
    }

    return `
        <div class="cartao linha-sugestao">
            <div class="linha-info">
                <div class="produto-nome">${esc(produto.nome)}</div>
                <div class="texto-fraco">
                    anterior ${temAnterior ? item.estoqueAnterior : '—'} ·
                    atual ${item.estoqueAtual} ·
                    vendeu ${temAnterior ? item.vendido : '—'}
                </div>
                <label class="campo-fator">Fator de giro ×
                    <input type="number" min="1" max="3" step="0.1"
                           value="${item.fatorGiro.toFixed(1)}"
                           data-produto="${produto.id}" data-atual="${item.fatorGiro}">
                </label>
            </div>
            <div class="linha-numero ${item.sugestao > 0 ? 'positivo' : ''}">
                ${item.sugestao} <small>un</small>
                ${caixas}
            </div>
        </div>`;
}

/** O usuário mudou o fator de giro de um produto: salva e refaz a conta. */
async function salvarFator(campo) {
    const fator = Number(campo.value);
    if (!(fator >= 1 && fator <= 3)) {
        mostrarMensagem('O fator de giro precisa ficar entre 1 e 3.', 'erro');
        campo.value = Number(campo.dataset.atual).toFixed(1);
        return;
    }
    try {
        await api('PUT', `/api/sugestao/${seletor.value}/produtos/${campo.dataset.produto}/fator`, { fator: fator });
        esconderMensagem();
        carregarSugestao();
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
        campo.value = Number(campo.dataset.atual).toFixed(1);
    }
}

seletor.addEventListener('change', () => {
    esconderMensagem();
    history.replaceState(null, '', seletor.value ? 'sugestao.html?cliente=' + seletor.value : 'sugestao.html');
    carregarSugestao();
});

document.getElementById('resultado').addEventListener('change', evento => {
    if (evento.target.dataset.produto) {
        salvarFator(evento.target);
    }
});

iniciar();
