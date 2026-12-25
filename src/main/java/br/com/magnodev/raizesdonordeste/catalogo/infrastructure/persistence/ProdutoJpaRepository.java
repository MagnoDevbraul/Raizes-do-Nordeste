package br.com.magnodev.raizesdonordeste.catalogo.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

// ************************************************************
// REPOSITÓRIO JPA - PRODUTO
// ************************************************************

public interface ProdutoJpaRepository
        extends JpaRepository<ProdutoJpaEntity, Long> {

}