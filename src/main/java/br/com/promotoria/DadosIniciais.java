package br.com.promotoria;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Na primeira vez que o sistema sobe (banco vazio), cadastra alguns clientes
 * e produtos de exemplo para já dar para testar a contagem.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public DadosIniciais(ClienteRepository clienteRepository, ProdutoRepository produtoRepository) {
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    @Override
    public void run(String... args) {
        if (clienteRepository.count() > 0 || produtoRepository.count() > 0) {
            return; // já tem dados: não mexe em nada
        }

        clienteRepository.saveAll(List.of(
                new Cliente("Supermercado Bom Preço", null),
                new Cliente("Mercado São José", null),
                new Cliente("Padaria Pão Quente", null)
        ));

        produtoRepository.saveAll(List.of(
                new Produto("Leite Integral 1L", 12),
                new Produto("Iogurte de Morango 170g", 24),
                new Produto("Queijo Mussarela 500g", 10),
                new Produto("Manteiga com Sal 200g", 20),
                new Produto("Requeijão Cremoso 200g", 24)
        ));
    }
}
