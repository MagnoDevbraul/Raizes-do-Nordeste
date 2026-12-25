package br.com.magnodev.raizesdonordeste.catalogo.application.usecase;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.SalvarProdutoPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// ************************************************************
// TESTES UNITÁRIOS - CADASTRO DE PRODUTOS
// ************************************************************

class CadastrarProdutoUseCaseTest {

    // ************************************************************
    // TESTE 01 - CADASTRAR PRODUTO COM DADOS VÁLIDOS
    // ************************************************************

    @Test
    void deveCadastrarProdutoComDadosValidos() {

        // Simula a geração do ID e código pelo banco.
        SalvarProdutoPort repositoryPort = produto -> {

            assertNull(produto.id());
            assertNull(produto.codigo());
            assertEquals("Buchada de Bode", produto.nome());

            return new Produto(
                    6L,
                    105,
                    produto.nome(),
                    produto.descricao(),
                    produto.imagemUrl()
            );
        };

        CadastrarProdutoUseCase useCase =
                new CadastrarProdutoUseCase(repositoryPort);

        Produto resultado = useCase.executar(
                "Buchada de Bode",
                "Prato tradicional nordestino.",
                null
        );

        assertEquals(Long.valueOf(6L), resultado.id());
        assertEquals(Integer.valueOf(105), resultado.codigo());
        assertEquals("Buchada de Bode", resultado.nome());
    }

    // ************************************************************
    // TESTE 02 - REJEITAR NOME EM BRANCO
    // ************************************************************

    @Test
    void deveRejeitarProdutoSemNome() {

        CadastrarProdutoUseCase useCase =
                criarUseCaseSemPersistencia();

        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.executar(" ", null, null)
        );
    }

    // ************************************************************
    // TESTE 03 - REJEITAR NOME ACIMA DO LIMITE
    // ************************************************************

    @Test
    void deveRejeitarNomeAcimaDoLimite() {

        CadastrarProdutoUseCase useCase =
                criarUseCaseSemPersistencia();

        String nomeInvalido = "A".repeat(121);

        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.executar(nomeInvalido, null, null)
        );
    }

    // ************************************************************
    // TESTE 04 - REJEITAR URL ACIMA DO LIMITE
    // ************************************************************

    @Test
    void deveRejeitarImagemUrlAcimaDoLimite() {

        CadastrarProdutoUseCase useCase =
                criarUseCaseSemPersistencia();

        String urlInvalida = "A".repeat(2049);

        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.executar(
                        "Produto de teste",
                        null,
                        urlInvalida
                )
        );
    }

    // ************************************************************
    // REPOSITÓRIO SIMULADO PARA DADOS INVÁLIDOS
    // ************************************************************

    private CadastrarProdutoUseCase criarUseCaseSemPersistencia() {

        SalvarProdutoPort repositoryPort = produto -> {

            // Dados inválidos não devem chegar à persistência.
            throw new AssertionError(
                    "O produto inválido não deve ser persistido."
            );
        };

        return new CadastrarProdutoUseCase(repositoryPort);
    }
}