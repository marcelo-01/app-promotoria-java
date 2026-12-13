package br.com.promotoria;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Acesso à tabela de contagens (os envios). */
public interface ContagemRepository extends JpaRepository<Contagem, Long> {

    /** Todos os envios, do mais novo para o mais velho (tela de envios). */
    List<Contagem> findAllByOrderByDataContagemDesc();

    /** As duas contagens mais recentes de um cliente (sugestão de pedido). */
    List<Contagem> findTop2ByClienteOrderByDataContagemDesc(Cliente cliente);
}
