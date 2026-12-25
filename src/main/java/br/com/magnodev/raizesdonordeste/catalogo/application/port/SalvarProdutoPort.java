package br.com.magnodev.raizesdonordeste.catalogo.application.port;

import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

// ************************************************************
// PORTA DE SAÍDA - SALVAR PRODUTO
// ************************************************************

// Define o contrato de escrita de produtos,
// independentemente da tecnologia de persistência.

public interface SalvarProdutoPort {

    // Retorna o produto persistido com ID e código gerados.
    Produto salvar(Produto produto);
}