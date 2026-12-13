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

import java.util.List;

/** Endereços da API para o cadastro de produtos: /api/produtos */
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoRepository produtoRepository;
    private final FatorGiroRepository fatorGiroRepository;

    public ProdutoController(ProdutoRepository produtoRepository, FatorGiroRepository fatorGiroRepository) {
        this.produtoRepository = produtoRepository;
        this.fatorGiroRepository = fatorGiroRepository;
    }

    @GetMapping
    public List<Produto> listar() {
        return produtoRepository.findAllByOrderByNomeAsc();
    }

    @GetMapping("/{id}")
    public Produto buscar(@PathVariable Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produto cadastrar(@RequestBody Produto dados) {
        Produto produto = new Produto(dados.getNome(), dados.getUnidadesPorCaixa());
        produto.validar();
        return produtoRepository.save(produto);
    }

    @PutMapping("/{id}")
    public Produto alterar(@PathVariable Long id, @RequestBody Produto dados) {
        Produto produto = buscar(id);
        produto.setNome(dados.getNome());
        produto.setUnidadesPorCaixa(dados.getUnidadesPorCaixa());
        produto.validar();
        return produtoRepository.save(produto);
    }

    /** Só exclui produto que nunca foi contado (o banco barra os outros). */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void excluir(@PathVariable Long id) {
        Produto produto = buscar(id);
        fatorGiroRepository.deleteByProduto(produto);
        produtoRepository.delete(produto);
        produtoRepository.flush(); // força o DELETE agora, para o erro de "em uso" aparecer aqui
    }
}
