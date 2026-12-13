package br.com.promotoria;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;

import java.time.LocalDateTime;

/**
 * Classe mãe de todas as entidades do sistema (HERANÇA).
 *
 * Toda tabela tem um id e a data em que o registro foi criado. Em vez de
 * repetir esses dois campos em cada classe, eles ficam aqui e as outras
 * classes herdam com "extends EntidadeBase".
 *
 * É abstrata porque não faz sentido existir um objeto "EntidadeBase" sozinho:
 * só existem clientes, produtos, contagens...
 */
@MappedSuperclass
public abstract class EntidadeBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    /** O JPA chama este método sozinho antes de inserir o registro no banco. */
    @PrePersist
    protected void antesDeSalvar() {
        criadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    /**
     * Dois objetos representam o mesmo registro quando são da mesma classe
     * e têm o mesmo id (POLIMORFISMO: sobrescreve o equals da classe Object).
     */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (outro == null || getClass() != outro.getClass()) {
            return false;
        }
        EntidadeBase entidade = (EntidadeBase) outro;
        return id != null && id.equals(entidade.id);
    }

    @Override
    public int hashCode() {
        // Constante por classe: o id só existe depois de salvar, e o hashCode
        // não pode mudar enquanto o objeto estiver dentro de um Set.
        return getClass().hashCode();
    }
}
