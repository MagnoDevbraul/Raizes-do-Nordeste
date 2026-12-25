package br.com.magnodev.raizesdonordeste.catalogo.application.usecase;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.ProdutoRepositoryPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// ************************************************************
// TESTES UNITÁRIOS - CONSULTA DE PRODUTO POR ID
// ************************************************************

class BuscarProdutoPorIdUseCaseTest {

    // ************************************************************
    // TESTE 01 - PRODUTO EXISTENTE
    // ************************************************************

    @Test
    void deveRetornarProdutoQuandoIdExistir() {

        Produto produtoEsperado = new Produto(
                1L,
                100,
                "Cuscuz Nordestino",
                "Cuscuz tradicional.",
                null
        );

        ProdutoRepositoryPort repositoryPort =
                criarRepositorioSimulado(
                        1L,
                        Optional.of(produtoEsperado)
                );

        BuscarProdutoPorIdUseCase useCase =
                new BuscarProdutoPorIdUseCase(repositoryPort);

        Optional<Produto> resultado = useCase.executar(1L);

        assertTrue(resultado.isPresent());
        assertEquals(produtoEsperado, resultado.orElseThrow());
    }

    // ************************************************************
    // TESTE 02 - PRODUTO INEXISTENTE
    // ************************************************************

    @Test
    void deveRetornarOptionalVazioQuandoIdNaoExistir() {

        ProdutoRepositoryPort repositoryPort =
                criarRepositorioSimulado(
                        999999L,
                        Optional.empty()
                );

        BuscarProdutoPorIdUseCase useCase =
                new BuscarProdutoPorIdUseCase(repositoryPort);

        Optional<Produto> resultado =
                useCase.executar(999999L);

        assertTrue(resultado.isEmpty());
    }

    // ************************************************************
    // CRIAÇÃO DO REPOSITÓRIO SIMULADO
    // ************************************************************

    private ProdutoRepositoryPort criarRepositorioSimulado(
            Long idEsperado,
            Optional<Produto> produto) {

        return new ProdutoRepositoryPort() {

            @Override
            public List<Produto> listarTodos() {

                // Este método não deve ser utilizado
                // durante a consulta por ID.
                throw new AssertionError(
                        "Listagem não esperada neste teste."
                );
            }

            @Override
            public Optional<Produto> buscarPorId(Long id) {

                // Confirma que o caso de uso encaminhou
                // corretamente o ID ao repositório.
                assertEquals(idEsperado, id);

                return produto;
            }
        };
    }
}