package br.com.magnodev.raizesdonordeste.catalogo.application.port;

import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import java.util.Optional;

// ************************************************************
// PORTA DE SAÍDA - ATUALIZAÇÃO DE PRODUTO
// ************************************************************

// Define o contrato de atualização dos dados de um produto,
// sem estabelecer como a persistência será realizada.

public interface AtualizarProdutoPort {

    // Atualiza os dados de um produto existente.
    // Retorna Optional.empty() caso o produto não exista.

    Optional<Produto> atualizar(Long id, Produto dados);
}