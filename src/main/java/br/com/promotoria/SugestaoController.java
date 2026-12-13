package br.com.promotoria;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endereços da API para a sugestão de pedido: /api/sugestao */
@RestController
@RequestMapping("/api/sugestao")
public class SugestaoController {

    public record FatorForm(double fator) {
    }

    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final ContagemRepository contagemRepository;
    private final FatorGiroRepository fatorGiroRepository;

    public SugestaoController(ClienteRepository clienteRepository,
                              ProdutoRepository produtoRepository,
                              ContagemRepository contagemRepository,
                              FatorGiroRepository fatorGiroRepository) {
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.contagemRepository = contagemRepository;
        this.fatorGiroRepository = fatorGiroRepository;
    }

    /** Monta a sugestão do cliente com as duas últimas contagens. */
    @GetMapping("/{clienteId}")
    public SugestaoPedido calcular(@PathVariable Long clienteId) {
        Cliente cliente = buscarCliente(clienteId);
        List<Contagem> ultimas = contagemRepository.findTop2ByClienteOrderByDataContagemDesc(cliente);
        List<FatorGiro> fatores = fatorGiroRepository.findByCliente(cliente);
        return new SugestaoPedido(cliente, ultimas, fatores);
    }

    /** O usuário mudou o fator de giro de um produto naquele cliente. */
    @PutMapping("/{clienteId}/produtos/{produtoId}/fator")
    public FatorGiro alterarFator(@PathVariable Long clienteId,
                                  @PathVariable Long produtoId,
                                  @RequestBody FatorForm form) {
        Cliente cliente = buscarCliente(clienteId);
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new NaoEncontradoException("Produto não encontrado."));

        // Primeira vez que mexe neste produto? Cria a linha; senão, altera a que existe.
        FatorGiro fatorGiro = fatorGiroRepository.findByClienteAndProduto(cliente, produto)
                .orElseGet(() -> new FatorGiro(cliente, produto));
        fatorGiro.setFator(form.fator());
        return fatorGiroRepository.save(fatorGiro);
    }

    private Cliente buscarCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Cliente não encontrado."));
    }
}
