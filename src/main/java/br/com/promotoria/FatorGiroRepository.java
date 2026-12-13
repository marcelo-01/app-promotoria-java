package br.com.promotoria;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Acesso à tabela de fatores de giro. */
public interface FatorGiroRepository extends JpaRepository<FatorGiro, Long> {

    List<FatorGiro> findByCliente(Cliente cliente);

    Optional<FatorGiro> findByClienteAndProduto(Cliente cliente, Produto produto);

    void deleteByCliente(Cliente cliente);

    void deleteByProduto(Produto produto);
}
