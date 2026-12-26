package br.com.magnodev.raizesdonordeste.catalogo.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;
import br.com.magnodev.raizesdonordeste.erros.exception.ProdutoDuplicadoException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// ************************************************************
// TESTES UNITÁRIOS - ADAPTADOR DE PERSISTÊNCIA DE PRODUTO
// ************************************************************

class ProdutoPersistenceAdapterTest {

    private ProdutoJpaRepository repository;
    private ProdutoPersistenceAdapter adapter;

    // ************************************************************
    // PREPARAÇÃO DO AMBIENTE DE TESTES
    // ************************************************************

    @BeforeEach
    void preparar() {

        // Simula o repositório sem acessar o PostgreSQL.
        repository = mock(ProdutoJpaRepository.class);

        adapter = new ProdutoPersistenceAdapter(repository);
    }

    // ************************************************************
// TESTE 01 - CADASTRO DE PRODUTO DUPLICADO
// ************************************************************

    @Test
    void deveRejeitarCadastroDuplicado() {

        Produto produto = Produto.novo(
                "Cuscuz Nordestino",
                "Produto de teste.",
                null
        );

        // Prepara a exceção antes de configurar o repositório.
        DataIntegrityViolationException violacao =
                criarViolacao(
                        "23505",
                        "produto_nome_unique"
                );

        when(repository.saveAndFlush(any(ProdutoJpaEntity.class)))
                .thenThrow(violacao);

        ProdutoDuplicadoException exception = assertThrows(
                ProdutoDuplicadoException.class,
                () -> adapter.salvar(produto)
        );

        assertEquals(
                "Já existe um produto cadastrado com esse nome.",
                exception.getMessage()
        );
    }

    // ************************************************************
// TESTE 02 - ATUALIZAÇÃO COM NOME DUPLICADO
// ************************************************************

    @Test
    void deveRejeitarAtualizacaoComNomeDuplicado() {

        ProdutoJpaEntity entidade = new ProdutoJpaEntity(
                "Buchada de Bode",
                "Descrição original.",
                null
        );

        Produto dados = Produto.novo(
                "Cuscuz Nordestino",
                "Descrição atualizada.",
                null
        );

        // Prepara a exceção antes de configurar o repositório.
        DataIntegrityViolationException violacao =
                criarViolacao(
                        "23505",
                        "produto_nome_unique"
                );

        when(repository.findById(6L))
                .thenReturn(Optional.of(entidade));

        when(repository.saveAndFlush(any(ProdutoJpaEntity.class)))
                .thenThrow(violacao);

        assertThrows(
                ProdutoDuplicadoException.class,
                () -> adapter.atualizar(6L, dados)
        );
    }

    // ************************************************************
    // TESTE 03 - PRESERVAÇÃO DE OUTRAS VIOLAÇÕES
    // ************************************************************

    @Test
    void devePreservarOutrasViolacoesDeIntegridade() {

        Produto produto = Produto.novo(
                "Produto de teste",
                null,
                null
        );

        // Simula uma violação de unicidade do código,
        // e não do nome do produto.
        DataIntegrityViolationException violacao =
                criarViolacao(
                        "23505",
                        "produto_codigo_key"
                );

        when(repository.saveAndFlush(any(ProdutoJpaEntity.class)))
                .thenThrow(violacao);

        DataIntegrityViolationException resultado = assertThrows(
                DataIntegrityViolationException.class,
                () -> adapter.salvar(produto)
        );

        assertSame(violacao, resultado);
    }

    // ************************************************************
    // TESTE 04 - ATUALIZAÇÃO MANTENDO O PRÓPRIO NOME
    // ************************************************************

    @Test
    void deveAtualizarProdutoMantendoOProprioNome() {

        ProdutoJpaEntity entidade = new ProdutoJpaEntity(
                "Buchada de Bode",
                "Descrição original.",
                null
        );

        Produto dados = Produto.novo(
                "Buchada de Bode",
                "Descrição atualizada.",
                null
        );

        when(repository.findById(6L))
                .thenReturn(Optional.of(entidade));

        when(repository.saveAndFlush(entidade))
                .thenReturn(entidade);

        Optional<Produto> resultado =
                adapter.atualizar(6L, dados);

        assertTrue(resultado.isPresent());

        assertEquals(
                "Buchada de Bode",
                resultado.get().nome()
        );

        assertEquals(
                "Descrição atualizada.",
                resultado.get().descricao()
        );

        verify(repository).saveAndFlush(entidade);
    }

    // ************************************************************
    // SIMULAÇÃO DE VIOLAÇÃO DE INTEGRIDADE DO POSTGRESQL
    // ************************************************************

    private DataIntegrityViolationException criarViolacao(
            String sqlState,
            String restricao) {

        PSQLException erroPostgres =
                mock(PSQLException.class);

        ServerErrorMessage detalhes =
                mock(ServerErrorMessage.class);

        when(erroPostgres.getSQLState())
                .thenReturn(sqlState);

        when(erroPostgres.getServerErrorMessage())
                .thenReturn(detalhes);

        when(detalhes.getConstraint())
                .thenReturn(restricao);

        return new DataIntegrityViolationException(
                "Violação de integridade simulada.",
                erroPostgres
        );
    }
}