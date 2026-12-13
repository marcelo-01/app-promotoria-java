package br.com.promotoria;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Acesso à tabela de clientes. O Spring Data JPA cria a implementação sozinho:
 * só pelo nome do método ele monta o SQL.
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findAllByOrderByNomeAsc();
}
