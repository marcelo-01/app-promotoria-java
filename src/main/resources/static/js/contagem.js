// Tela de contagem. Serve para duas coisas:
//   contagem.html?cliente=3  -> contagem nova do cliente 3
//   contagem.html?envio=7    -> correção do envio 7 (vem da tela de envios)

const clienteId = parametroDaUrl('cliente');
const envioId = parametroDaUrl('envio');

let produtos = [];

async function iniciar() {
    try {
        produtos = await api('GET', '/api/produtos');

        let valores = {}; // id do produto -> { caixas, unidades } já preenchidos

        if (envioId) {
            const envio = await api('GET', '/api/contagens/' + envioId);
            document.getElementById('titulo').textContent = 'Editar envio';
            document.getElementById('subtitulo').textContent =
                envio.cliente.nome + ' · contado em ' + formatarDataHora(envio.dataContagem);
            document.getElementById('botao-enviar').textContent = 'Salvar alterações';
            document.getElementById('link-voltar').href = 'envios.html';
            for (const item of envio.itens) {
                valores[item.produto.id] = { caixas: item.caixas, unidades: item.unidades };
            }
        } else if (clienteId) {
            const cliente = await api('GET', '/api/clientes/' + clienteId);
            document.getElementById('subtitulo').textContent = cliente.nome;
        } else {
            window.location.href = 'index.html';
            return;
        }

        desenharProdutos(valores);
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

function desenharProdutos(valores) {
    const lista = document.getElementById('lista-produtos');

    if (produtos.length === 0) {
        lista.innerHTML = '<p class="vazio">Nenhum produto cadastrado. Cadastre em <a href="cadastros.html">Cadastros</a>.</p>';
        document.getElementById('botao-enviar').disabled = true;
        return;
    }

    lista.innerHTML = produtos.map(produto => {
        const valor = valores[produto.id] || {};
        return `
            <div class="cartao produto" data-id="${produto.id}">
                <div class="produto-nome">${esc(produto.nome)}</div>
                <div class="texto-fraco">caixa com ${produto.unidadesPorCaixa} un</div>
                <div class="campos">
                    <label>Caixas
                        <input type="number" min="0" step="1" inputmode="numeric"
                               class="campo-caixas" placeholder="—" value="${valor.caixas ?? ''}">
                    </label>
                    <label>Unidades
                        <input type="number" min="0" step="1" inputmode="numeric"
                               class="campo-unidades" placeholder="—" value="${valor.unidades ?? ''}">
                    </label>
                </div>
                <div class="produto-total"></div>
            </div>`;
    }).join('');

    document.querySelectorAll('.produto').forEach(atualizarTotal);
    atualizarResumo();
}

/** Mostra embaixo do produto o total em unidades (caixas × unidades por caixa + unidades). */
function atualizarTotal(cartao) {
    const caixas = cartao.querySelector('.campo-caixas').value;
    const unidades = cartao.querySelector('.campo-unidades').value;
    const total = cartao.querySelector('.produto-total');

    if (caixas === '' && unidades === '') {
        total.textContent = 'não contado';
        cartao.classList.remove('preenchido');
        return;
    }

    const produto = produtos.find(p => p.id === Number(cartao.dataset.id));
    const soma = Number(caixas || 0) * produto.unidadesPorCaixa + Number(unidades || 0);
    total.textContent = 'Total: ' + soma + ' un';
    cartao.classList.add('preenchido');
}

function atualizarResumo() {
    const preenchidos = document.querySelectorAll('.produto.preenchido').length;
    document.getElementById('resumo').textContent =
        preenchidos + ' de ' + produtos.length + ' produtos contados';
}

async function enviar() {
    esconderMensagem();

    const itens = [];
    for (const cartao of document.querySelectorAll('.produto')) {
        const caixas = cartao.querySelector('.campo-caixas').value;
        const unidades = cartao.querySelector('.campo-unidades').value;

        if (caixas === '' && unidades === '') {
            continue; // produto sem nenhum número não é enviado
        }

        const numeroDeCaixas = Number(caixas || 0);
        const numeroDeUnidades = Number(unidades || 0);
        if (!Number.isInteger(numeroDeCaixas) || !Number.isInteger(numeroDeUnidades)
            || numeroDeCaixas < 0 || numeroDeUnidades < 0) {
            mostrarMensagem('Digite só números inteiros, sem negativos.', 'erro');
            return;
        }

        itens.push({
            produtoId: Number(cartao.dataset.id),
            caixas: numeroDeCaixas,
            unidades: numeroDeUnidades
        });
    }

    if (itens.length === 0
        && !confirm('Nenhum produto foi preenchido. Enviar mesmo assim (estoque zerado)?')) {
        return;
    }

    const botao = document.getElementById('botao-enviar');
    botao.disabled = true;
    try {
        if (envioId) {
            await api('PUT', '/api/contagens/' + envioId, { itens: itens });
            window.location.href = 'envios.html?ok=editado';
        } else {
            await api('POST', '/api/contagens', { clienteId: Number(clienteId), itens: itens });
            window.location.href = 'envios.html?ok=enviado';
        }
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
        botao.disabled = false;
    }
}

document.getElementById('lista-produtos').addEventListener('input', evento => {
    const cartao = evento.target.closest('.produto');
    if (cartao) {
        atualizarTotal(cartao);
        atualizarResumo();
    }
});
document.getElementById('botao-enviar').addEventListener('click', enviar);

iniciar();
