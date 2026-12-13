package br.com.promotoria;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Endereços da API para as contagens: /api/contagens
 *
 * Enviar uma contagem (POST) cria um envio. A tela de envios lista (GET),
 * corrige (PUT) e exclui (DELETE) esses envios.
 */
@RestController
@RequestMapping("/api/contagens")
public class ContagemController {

    /** O que a tela de contagem manda: o cliente e o que foi digitado em cada produto. */
    public record ContagemForm(Long clienteId, List<ItemForm> itens) {
    }

    public record ItemForm(Long produtoId, int caixas, int unidades) {
    }

    private final ContagemRepository contagemRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public ContagemController(ContagemRepository contagemRepository,
                              ClienteRepository clienteRepository,
                              ProdutoRepository produtoRepository) {
        this.contagemRepository = contagemRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    @GetMapping
    public List<Contagem> listar() {
        return contagemRepository.findAllByOrderByDataContagemDesc();
    }

    @GetMapping("/{id}")
    public Contagem buscar(@PathVariable Long id) {
        return contagemRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Envio não encontrado."));
    }

    /** O promotor terminou de contar e apertou "Enviar contagem". */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Contagem enviar(@RequestBody ContagemForm form) {
        if (form.clienteId() == null) {
            throw new RegraDeNegocioException("Escolha o cliente.");
        }
        Cliente cliente = clienteRepository.findById(form.clienteId())
                .orElseThrow(() -> new NaoEncontradoException("Cliente não encontrado."));

        Contagem contagem = new Contagem(cliente);
        preencherItens(contagem, form);
        return contagemRepository.save(contagem);
    }

    /** Correção de um envio feita na tela de envios. */
    @PutMapping("/{id}")
    @Transactional
    public Contagem editar(@PathVariable Long id, @RequestBody ContagemForm form) {
        Contagem contagem = buscar(id);
        List<Produto> produtosEnviados = preencherItens(contagem, form);
        contagem.manterSomente(produtosEnviados);
        contagem.marcarComoEditada();
        return contagemRepository.save(contagem);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        contagemRepository.delete(buscar(id));
    }

    /** Passa os números digitados para a contagem e devolve os produtos que vieram. */
    private List<Produto> preencherItens(Contagem contagem, ContagemForm form) {
        List<Produto> produtos = new ArrayList<>();
        if (form.itens() == null) {
            return produtos;
        }
        for (ItemForm item : form.itens()) {
            if (item.produtoId() == null) {
                throw new RegraDeNegocioException("Item da contagem sem produto.");
            }
            Produto produto = produtoRepository.findById(item.produtoId())
                    .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado."));
            contagem.informarQuantidade(produto, item.caixas(), item.unidades());
            produtos.add(produto);
        }
        return produtos;
    }
}
