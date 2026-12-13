// Tela inicial: um cartão por cliente com o botão "Contar estoque".

let clientes = [];
let ultimaContagemPorCliente = {}; // id do cliente -> data da contagem mais recente

async function carregar() {
    try {
        const [listaDeClientes, contagens] = await Promise.all([
            api('GET', '/api/clientes'),
            api('GET', '/api/contagens')
        ]);
        clientes = listaDeClientes;

        // As contagens vêm da mais nova para a mais velha,
        // então a primeira que aparece de cada cliente é a última dele.
        for (const contagem of contagens) {
            const id = contagem.cliente.id;
            if (!(id in ultimaContagemPorCliente)) {
                ultimaContagemPorCliente[id] = contagem.dataContagem;
            }
        }

        desenhar();
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

function desenhar() {
    const lista = document.getElementById('lista-clientes');
    const busca = document.getElementById('busca').value.trim().toLowerCase();

    if (clientes.length === 0) {
        lista.innerHTML = '<p class="vazio">Nenhum cliente cadastrado. Cadastre em <a href="cadastros.html">Cadastros</a>.</p>';
        return;
    }

    const filtrados = clientes.filter(cliente => cliente.nome.toLowerCase().includes(busca));
    if (filtrados.length === 0) {
        lista.innerHTML = '<p class="vazio">Nenhum cliente encontrado.</p>';
        return;
    }

    lista.innerHTML = filtrados.map(cliente => {
        const ultima = ultimaContagemPorCliente[cliente.id];

        let situacao;
        if (ehHoje(ultima)) {
            situacao = '<span class="selo selo-ok">✓ Contado hoje</span>';
        } else if (ultima) {
            situacao = '<span class="texto-fraco">Última contagem: ' + formatarData(ultima) + '</span>';
        } else {
            situacao = '<span class="texto-fraco">Nunca contado</span>';
        }

        return `
            <div class="cartao">
                <div class="cliente-nome">${esc(cliente.nome)}</div>
                <div class="cliente-situacao">${situacao}</div>
                <a class="botao botao-grande" href="contagem.html?cliente=${cliente.id}">Contar estoque</a>
            </div>`;
    }).join('');
}

document.getElementById('busca').addEventListener('input', desenhar);
carregar();
