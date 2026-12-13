package br.com.promotoria;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Acesso à tabela de produtos. */
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findAllByOrderByNomeAsc();
}
