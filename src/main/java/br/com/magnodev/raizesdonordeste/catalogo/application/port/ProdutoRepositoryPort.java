package br.com.magnodev.raizesdonordeste.catalogo.application.port;

import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import java.util.List;
import java.util.Optional;

// ************************************************************
// PORTA DE SAÍDA - REPOSITÓRIO DE PRODUTOS
// ************************************************************

// Aplica o princípio de inversão de dependência (DIP).
// Define o contrato de acesso aos produtos, sem estabelecer
// como os dados serão recuperados ou armazenados.

public interface ProdutoRepositoryPort {

    // Recupera todos os produtos cadastrados.
    List<Produto> listarTodos();

    // Recupera um produto pelo identificador.
    Optional<Produto> buscarPorId(Long id);
}