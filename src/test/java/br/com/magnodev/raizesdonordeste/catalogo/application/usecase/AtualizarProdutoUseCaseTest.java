package br.com.magnodev.raizesdonordeste.catalogo.application.usecase;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.AtualizarProdutoPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// ************************************************************
// TESTES UNITÁRIOS - ATUALIZAÇÃO DE PRODUTOS
// ************************************************************

class AtualizarProdutoUseCaseTest {

    // ************************************************************
    // TESTE 01 - ATUALIZAÇÃO DE PRODUTO EXISTENTE
    // ************************************************************

    @Test
    void deveAtualizarProdutoExistente() {

        // Dados esperados após a atualização.
        Produto produtoEsperado = new Produto(
                6L,
                105,
                "Buchada de Bode Especial",
                "Prato tradicional da culinária nordestina.",
                null
        );

        // Simula a porta de atualização.
        AtualizarProdutoPort repositoryPort =
                (id, dados) -> {

                    // Verifica os dados recebidos pela porta.
                    assertEquals(6L, id);
                    assertEquals(
                            produtoEsperado.nome(),
                            dados.nome()
                    );

                    assertEquals(
                            produtoEsperado.descricao(),
                            dados.descricao()
                    );

                    assertNull(dados.imagemUrl());

                    // Simula o retorno do produto atualizado.
                    return Optional.of(produtoEsperado);
                };

        AtualizarProdutoUseCase useCase =
                new AtualizarProdutoUseCase(repositoryPort);

        // Executa a atualização.
        Optional<Produto> resultado = useCase.executar(
                6L,
                "Buchada de Bode Especial",
                "Prato tradicional da culinária nordestina.",
                null
        );

        // Verifica se o produto atualizado foi retornado.
        assertTrue(resultado.isPresent());

        Produto produtoAtualizado = resultado.orElseThrow();

        // Verifica os dados retornados.
        assertEquals(6L, produtoAtualizado.id());
        assertEquals(105, produtoAtualizado.codigo());
        assertEquals(produtoEsperado, produtoAtualizado);
    }

    // ************************************************************
    // TESTE 02 - ATUALIZAÇÃO DE PRODUTO INEXISTENTE
    // ************************************************************

    @Test
    void deveRetornarVazioQuandoProdutoNaoExistir() {

        // Simula um produto inexistente no banco de dados.
        AtualizarProdutoPort repositoryPort =
                (id, dados) -> Optional.empty();

        AtualizarProdutoUseCase useCase =
                new AtualizarProdutoUseCase(repositoryPort);

        Optional<Produto> resultado = useCase.executar(
                999999L,
                "Produto inexistente",
                "Teste de atualização.",
                null
        );

        // Verifica se nenhum produto foi retornado.
        assertTrue(resultado.isEmpty());
    }

    // ************************************************************
    // TESTE 03 - ATUALIZAÇÃO COM NOME VAZIO
    // ************************************************************

    @Test
    void deveRejeitarAtualizacaoComNomeVazio() {

        AtualizarProdutoUseCase useCase =
                criarUseCaseSemPersistencia();

        // Verifica se a regra de validação rejeita o nome vazio.
        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.executar(
                        6L,
                        "",
                        "Teste de validação.",
                        null
                )
        );
    }

    // ************************************************************
    // TESTE 04 - NOME ACIMA DO LIMITE PERMITIDO
    // ************************************************************

    @Test
    void deveRejeitarNomeAcimaDe120Caracteres() {

        AtualizarProdutoUseCase useCase =
                criarUseCaseSemPersistencia();

        // Cria um nome com 121 caracteres.
        String nomeInvalido = "A".repeat(121);

        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.executar(
                        6L,
                        nomeInvalido,
                        "Teste de validação.",
                        null
                )
        );
    }

    // ************************************************************
    // TESTE 05 - URL ACIMA DO LIMITE PERMITIDO
    // ************************************************************

    @Test
    void deveRejeitarImagemUrlAcimaDe2048Caracteres() {

        AtualizarProdutoUseCase useCase =
                criarUseCaseSemPersistencia();

        // Cria uma URL acima do tamanho permitido.
        String imagemUrlInvalida =
                "https://exemplo.com/" + "A".repeat(2048);

        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.executar(
                        6L,
                        "Buchada de Bode",
                        "Teste de validação.",
                        imagemUrlInvalida
                )
        );
    }

    // ************************************************************
    // CRIAÇÃO DO CASO DE USO SEM ACESSO À PERSISTÊNCIA
    // ************************************************************

    private AtualizarProdutoUseCase criarUseCaseSemPersistencia() {

        AtualizarProdutoPort repositoryPort =
                (id, dados) -> {

                    // A persistência não deve ser chamada
                    // quando os dados forem inválidos.
                    throw new AssertionError(
                            "Persistência chamada indevidamente."
                    );
                };

        return new AtualizarProdutoUseCase(repositoryPort);
    }
}