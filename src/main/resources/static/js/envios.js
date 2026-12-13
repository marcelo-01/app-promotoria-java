// Tela de envios: lista as contagens enviadas, com Editar e Excluir.

function avisoDaUrl() {
    const ok = parametroDaUrl('ok');
    if (ok === 'enviado') {
        mostrarMensagem('Contagem enviada! Ela já aparece aqui e na sugestão de pedido.');
    } else if (ok === 'editado') {
        mostrarMensagem('Envio corrigido. A sugestão de pedido já usa os números novos.');
    }
    // tira o ?ok=... do endereço para o aviso não voltar ao atualizar a página
    history.replaceState(null, '', 'envios.html');
}

async function carregar() {
    try {
        const envios = await api('GET', '/api/contagens');
        desenhar(envios);
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

function desenhar(envios) {
    const lista = document.getElementById('lista-envios');

    if (envios.length === 0) {
        lista.innerHTML = '<p class="vazio">Nenhuma contagem enviada ainda. Comece pela tela de <a href="index.html">Clientes</a>.</p>';
        return;
    }

    lista.innerHTML = envios.map(envio => {
        const editado = envio.editada
            ? '<span class="selo selo-aviso">editado em ' + formatarDataHora(envio.editadaEm) + '</span>'
            : '';

        const itens = envio.itens.length
            ? envio.itens.map(item =>
                `<li>${esc(item.produto.nome)}: ${item.caixas} cx + ${item.unidades} un = <b>${item.totalUnidades} un</b></li>`
            ).join('')
            : '<li>Nenhum produto (estoque zerado)</li>';

        return `
            <div class="cartao">
                <div class="envio-topo">
                    <div class="envio-cliente">${esc(envio.cliente.nome)}</div>
                    ${editado}
                </div>
                <div class="texto-fraco">
                    ${formatarDataHora(envio.dataContagem)} ·
                    ${envio.quantidadeDeProdutos} produto(s) · ${envio.totalDeUnidades} un
                </div>
                <details>
                    <summary>Ver itens</summary>
                    <ul>${itens}</ul>
                </details>
                <div class="acoes">
                    <a class="botao" href="contagem.html?envio=${envio.id}">Editar</a>
                    <a class="botao botao-secundario" href="sugestao.html?cliente=${envio.cliente.id}">Ver sugestão</a>
                    <button class="botao botao-perigo" data-excluir="${envio.id}">Excluir</button>
                </div>
            </div>`;
    }).join('');
}

document.getElementById('lista-envios').addEventListener('click', async evento => {
    const id = evento.target.dataset.excluir;
    if (!id) {
        return;
    }
    if (!confirm('Excluir este envio? A sugestão de pedido deixa de usar esta contagem.')) {
        return;
    }
    try {
        await api('DELETE', '/api/contagens/' + id);
        mostrarMensagem('Envio excluído.');
        carregar();
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
});

avisoDaUrl();
carregar();
