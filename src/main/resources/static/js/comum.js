// Funções usadas por todas as telas.

/**
 * Chama a API do Spring Boot e devolve o JSON da resposta.
 * Se o servidor responder com erro, lança um Error com a mensagem dele.
 */
async function api(metodo, url, corpo) {
    const opcoes = { method: metodo, headers: {} };
    if (corpo !== undefined) {
        opcoes.headers['Content-Type'] = 'application/json';
        opcoes.body = JSON.stringify(corpo);
    }

    const resposta = await fetch(url, opcoes);

    if (!resposta.ok) {
        let mensagem = 'Erro ' + resposta.status + ' ao falar com o servidor.';
        try {
            const erro = await resposta.json();
            if (erro.mensagem) {
                mensagem = erro.mensagem;
            }
        } catch (e) {
            // a resposta não era JSON: fica a mensagem genérica
        }
        throw new Error(mensagem);
    }

    if (resposta.status === 204) {
        return null; // DELETE não devolve nada
    }
    return resposta.json();
}

/** Lê um parâmetro do endereço. Ex.: contagem.html?cliente=3 -> parametroDaUrl('cliente') = "3" */
function parametroDaUrl(nome) {
    return new URLSearchParams(window.location.search).get(nome);
}

/** "2026-12-11T14:30:15.123" -> "11/12/2026" */
function formatarData(iso) {
    if (!iso) {
        return '';
    }
    const [ano, mes, dia] = iso.substring(0, 10).split('-');
    return dia + '/' + mes + '/' + ano;
}

/** "2026-12-11T14:30:15.123" -> "11/12/2026 às 14:30" */
function formatarDataHora(iso) {
    if (!iso) {
        return '';
    }
    return formatarData(iso) + ' às ' + iso.substring(11, 16);
}

/** A data de hoje no formato do servidor: "2026-12-11". */
function hojeIso() {
    const hoje = new Date();
    const mes = String(hoje.getMonth() + 1).padStart(2, '0');
    const dia = String(hoje.getDate()).padStart(2, '0');
    return hoje.getFullYear() + '-' + mes + '-' + dia;
}

function ehHoje(iso) {
    return Boolean(iso) && iso.substring(0, 10) === hojeIso();
}

/** Escapa o texto antes de colocar no HTML, para um nome com "<" não quebrar a tela. */
function esc(texto) {
    return String(texto ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

/** Mostra a faixa de mensagem no topo da tela. tipo = 'sucesso' ou 'erro'. */
function mostrarMensagem(texto, tipo = 'sucesso') {
    const caixa = document.getElementById('mensagem');
    caixa.textContent = texto;
    caixa.className = 'mensagem ' + tipo;
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function esconderMensagem() {
    document.getElementById('mensagem').className = 'mensagem escondido';
}
