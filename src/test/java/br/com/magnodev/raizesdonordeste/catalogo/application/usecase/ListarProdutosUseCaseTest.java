package br.com.magnodev.raizesdonordeste.catalogo.application.usecase;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.ProdutoRepositoryPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// ************************************************************
// TESTES UNITÁRIOS - LISTAGEM DE PRODUTOS
// ************************************************************

class ListarProdutosUseCaseTest {

    // ************************************************************
    // TESTE 01 - LISTAGEM DE PRODUTOS CADASTRADOS
    // ************************************************************

    @Test
    void deveListarProdutosCadastrados() {

        Produto produto1 = new Produto(
                1L,
                100,
                "Cuscuz Nordestino",
                "Cuscuz tradicional.",
                null
        );

        Produto produto2 = new Produto(
                2L,
                101,
                "Tapioca",
                "Tapioca tradicional.",
                null
        );

        List<Produto> produtosEsperados = List.of(
                produto1,
                produto2
        );

        // Cria o repositório simulado.
        ProdutoRepositoryPort repositoryPort =
                criarRepositorioSimulado(produtosEsperados);

        ListarProdutosUseCase useCase =
                new ListarProdutosUseCase(repositoryPort);

        List<Produto> resultado = useCase.executar();

        assertEquals(2, resultado.size());
        assertEquals(produtosEsperados, resultado);
    }

    // ************************************************************
    // TESTE 02 - CATÁLOGO SEM PRODUTOS
    // ************************************************************

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremProdutos() {

        ProdutoRepositoryPort repositoryPort =
                criarRepositorioSimulado(List.of());

        ListarProdutosUseCase useCase =
                new ListarProdutosUseCase(repositoryPort);

        List<Produto> resultado = useCase.executar();

        assertTrue(resultado.isEmpty());
    }

    // ************************************************************
    // CRIAÇÃO DO REPOSITÓRIO SIMULADO
    // ************************************************************

    private ProdutoRepositoryPort criarRepositorioSimulado(
            List<Produto> produtos) {

        return new ProdutoRepositoryPort() {

            @Override
            public List<Produto> listarTodos() {
                return produtos;
            }

            @Override
            public Optional<Produto> buscarPorId(Long id) {

                // Este método não deve ser utilizado
                // pelo caso de uso de listagem.
                throw new AssertionError(
                        "Consulta por ID não esperada neste teste."
                );
            }
        };
    }
}