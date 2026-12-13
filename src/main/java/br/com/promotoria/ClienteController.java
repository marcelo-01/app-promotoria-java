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

/** Endereços da API para o cadastro de clientes: /api/clientes */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final FatorGiroRepository fatorGiroRepository;

    public ClienteController(ClienteRepository clienteRepository, FatorGiroRepository fatorGiroRepository) {
        this.clienteRepository = clienteRepository;
        this.fatorGiroRepository = fatorGiroRepository;
    }

    @GetMapping
    public List<Cliente> listar() {
        return clienteRepository.findAllByOrderByNomeAsc();
    }

    @GetMapping("/{id}")
    public Cliente buscar(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Cliente não encontrado."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente cadastrar(@RequestBody Cliente dados) {
        Cliente cliente = new Cliente(dados.getNome(), dados.getCnpj());
        cliente.validar();
        return clienteRepository.save(cliente);
    }

    @PutMapping("/{id}")
    public Cliente alterar(@PathVariable Long id, @RequestBody Cliente dados) {
        Cliente cliente = buscar(id);
        cliente.setNome(dados.getNome());
        cliente.setCnpj(dados.getCnpj());
        cliente.validar();
        return clienteRepository.save(cliente);
    }

    /** Só exclui cliente que nunca foi contado (o banco barra os outros). */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void excluir(@PathVariable Long id) {
        Cliente cliente = buscar(id);
        fatorGiroRepository.deleteByCliente(cliente);
        clienteRepository.delete(cliente);
        clienteRepository.flush(); // força o DELETE agora, para o erro de "em uso" aparecer aqui
    }
}
