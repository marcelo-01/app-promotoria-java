// Tela de cadastros: clientes e produtos (cadastrar, alterar e excluir).

// ===================== CLIENTES =====================

let clientes = [];
let clienteEmEdicao = null; // null = cadastrando um novo

async function carregarClientes() {
    try {
        clientes = await api('GET', '/api/clientes');
        const tabela = document.getElementById('tabela-clientes');
        if (clientes.length === 0) {
            tabela.innerHTML = '<tr><td colspan="3" class="texto-fraco">Nenhum cliente cadastrado.</td></tr>';
            return;
        }
        tabela.innerHTML = clientes.map(cliente => `
            <tr>
                <td>${esc(cliente.nome)}</td>
                <td>${formatarCnpj(cliente.cnpj)}</td>
                <td class="acoes-tabela">
                    <button class="botao botao-secundario" data-editar-cliente="${cliente.id}">Editar</button>
                    <button class="botao botao-perigo" data-excluir-cliente="${cliente.id}">Excluir</button>
                </td>
            </tr>`).join('');
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

/** "12345678000190" -> "12.345.678/0001-90" */
function formatarCnpj(cnpj) {
    if (!cnpj) {
        return '<span class="texto-fraco">—</span>';
    }
    return cnpj.replace(/^(\d{2})(\d{3})(\d{3})(\d{4})(\d{2})$/, '$1.$2.$3/$4-$5');
}

function editarCliente(id) {
    clienteEmEdicao = clientes.find(cliente => cliente.id === id);
    document.getElementById('cliente-nome').value = clienteEmEdicao.nome;
    document.getElementById('cliente-cnpj').value = clienteEmEdicao.cnpj || '';
    document.getElementById('cliente-salvar').textContent = 'Salvar alterações';
    document.getElementById('cliente-cancelar').classList.remove('escondido');
    document.getElementById('cliente-nome').focus();
}

function limparFormularioCliente() {
    clienteEmEdicao = null;
    document.getElementById('form-cliente').reset();
    document.getElementById('cliente-salvar').textContent = 'Cadastrar cliente';
    document.getElementById('cliente-cancelar').classList.add('escondido');
}

document.getElementById('form-cliente').addEventListener('submit', async evento => {
    evento.preventDefault(); // não recarrega a página
    const dados = {
        nome: document.getElementById('cliente-nome').value,
        cnpj: document.getElementById('cliente-cnpj').value
    };
    try {
        if (clienteEmEdicao) {
            await api('PUT', '/api/clientes/' + clienteEmEdicao.id, dados);
            mostrarMensagem('Cliente alterado.');
        } else {
            await api('POST', '/api/clientes', dados);
            mostrarMensagem('Cliente cadastrado.');
        }
        limparFormularioCliente();
        carregarClientes();
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
});

document.getElementById('cliente-cancelar').addEventListener('click', limparFormularioCliente);

document.getElementById('tabela-clientes').addEventListener('click', async evento => {
    const editar = evento.target.dataset.editarCliente;
    const excluir = evento.target.dataset.excluirCliente;
    if (editar) {
        editarCliente(Number(editar));
    }
    if (excluir && confirm('Excluir este cliente?')) {
        try {
            await api('DELETE', '/api/clientes/' + excluir);
            mostrarMensagem('Cliente excluído.');
            limparFormularioCliente();
            carregarClientes();
        } catch (erro) {
            mostrarMensagem(erro.message, 'erro');
        }
    }
});

// ===================== PRODUTOS =====================

let produtos = [];
let produtoEmEdicao = null;

async function carregarProdutos() {
    try {
        produtos = await api('GET', '/api/produtos');
        const tabela = document.getElementById('tabela-produtos');
        if (produtos.length === 0) {
            tabela.innerHTML = '<tr><td colspan="3" class="texto-fraco">Nenhum produto cadastrado.</td></tr>';
            return;
        }
        tabela.innerHTML = produtos.map(produto => `
            <tr>
                <td>${esc(produto.nome)}</td>
                <td>${produto.unidadesPorCaixa}</td>
                <td class="acoes-tabela">
                    <button class="botao botao-secundario" data-editar-produto="${produto.id}">Editar</button>
                    <button class="botao botao-perigo" data-excluir-produto="${produto.id}">Excluir</button>
                </td>
            </tr>`).join('');
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
}

function editarProduto(id) {
    produtoEmEdicao = produtos.find(produto => produto.id === id);
    document.getElementById('produto-nome').value = produtoEmEdicao.nome;
    document.getElementById('produto-unidades').value = produtoEmEdicao.unidadesPorCaixa;
    document.getElementById('produto-salvar').textContent = 'Salvar alterações';
    document.getElementById('produto-cancelar').classList.remove('escondido');
    document.getElementById('produto-nome').focus();
}

function limparFormularioProduto() {
    produtoEmEdicao = null;
    document.getElementById('form-produto').reset();
    document.getElementById('produto-salvar').textContent = 'Cadastrar produto';
    document.getElementById('produto-cancelar').classList.add('escondido');
}

document.getElementById('form-produto').addEventListener('submit', async evento => {
    evento.preventDefault();
    const dados = {
        nome: document.getElementById('produto-nome').value,
        unidadesPorCaixa: Number(document.getElementById('produto-unidades').value)
    };
    try {
        if (produtoEmEdicao) {
            await api('PUT', '/api/produtos/' + produtoEmEdicao.id, dados);
            mostrarMensagem('Produto alterado.');
        } else {
            await api('POST', '/api/produtos', dados);
            mostrarMensagem('Produto cadastrado.');
        }
        limparFormularioProduto();
        carregarProdutos();
    } catch (erro) {
        mostrarMensagem(erro.message, 'erro');
    }
});

document.getElementById('produto-cancelar').addEventListener('click', limparFormularioProduto);

document.getElementById('tabela-produtos').addEventListener('click', async evento => {
    const editar = evento.target.dataset.editarProduto;
    const excluir = evento.target.dataset.excluirProduto;
    if (editar) {
        editarProduto(Number(editar));
    }
    if (excluir && confirm('Excluir este produto?')) {
        try {
            await api('DELETE', '/api/produtos/' + excluir);
            mostrarMensagem('Produto excluído.');
            limparFormularioProduto();
            carregarProdutos();
        } catch (erro) {
            mostrarMensagem(erro.message, 'erro');
        }
    }
});

carregarClientes();
carregarProdutos();
