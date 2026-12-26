package br.com.magnodev.raizesdonordeste.catalogo.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.ProdutoRepositoryPort;
import br.com.magnodev.raizesdonordeste.catalogo.application.port.SalvarProdutoPort;
import br.com.magnodev.raizesdonordeste.catalogo.application.port.AtualizarProdutoPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;
import br.com.magnodev.raizesdonordeste.erros.exception.ProdutoDuplicadoException;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// ************************************************************
// ADAPTADOR DE PERSISTÊNCIA - PRODUTO
// ************************************************************

@Repository
public class ProdutoPersistenceAdapter
        implements ProdutoRepositoryPort,
        SalvarProdutoPort,
        AtualizarProdutoPort {

    private final ProdutoJpaRepository repository;

    // Identifica o índice de unicidade criado no PostgreSQL.
    private static final String INDICE_NOME_PRODUTO =
            "produto_nome_unique";

    // ************************************************************
    // INJEÇÃO DE DEPENDÊNCIA POR CONSTRUTOR
    // ************************************************************

    public ProdutoPersistenceAdapter(
            ProdutoJpaRepository repository) {

        this.repository = repository;
    }

    // ************************************************************
    // LISTAGEM DOS PRODUTOS
    // ************************************************************

    @Override
    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {

        return repository.findAll(
                        Sort.by(Sort.Direction.ASC, "codigo"))
                .stream()
                .map(this::converterParaDominio)
                .toList();
    }

    // ************************************************************
    // BUSCA DE PRODUTO POR ID
    // ************************************************************

    @Override
    @Transactional(readOnly = true)
    public Optional<Produto> buscarPorId(Long id) {

        return repository.findById(id)
                .map(this::converterParaDominio);
    }

    // ************************************************************
    // CADASTRO DE PRODUTO
    // ************************************************************

    @Override
    @Transactional
    public Produto salvar(Produto produto) {

        ProdutoJpaEntity entidade = new ProdutoJpaEntity(
                produto.nome(),
                produto.descricao(),
                produto.imagemUrl()
        );

        // Persiste o produto com tratamento de duplicidade.
        ProdutoJpaEntity entidadeSalva =
                persistirComValidacao(entidade);

        return converterParaDominio(entidadeSalva);
    }

    // ************************************************************
    // ATUALIZAÇÃO DE PRODUTO
    // ************************************************************

    @Override
    @Transactional
    public Optional<Produto> atualizar(
            Long id,
            Produto dados) {

        // Localiza o produto existente no banco de dados.
        return repository.findById(id)
                .map(entidade -> {

                    // Atualiza somente os atributos permitidos.
                    entidade.atualizarDados(
                            dados.nome(),
                            dados.descricao(),
                            dados.imagemUrl()
                    );

                    // Persiste com tratamento de duplicidade.
                    ProdutoJpaEntity entidadeAtualizada =
                            persistirComValidacao(entidade);

                    return converterParaDominio(
                            entidadeAtualizada
                    );
                });

        // Caso o produto não exista, retorna Optional.empty().
    }


// ************************************************************
// PERSISTÊNCIA COM TRATAMENTO DE DUPLICIDADE
// ************************************************************

    private ProdutoJpaEntity persistirComValidacao(
            ProdutoJpaEntity entidade) {

        try {

            // Executa a persistência e força o envio ao banco.
            return repository.saveAndFlush(entidade);

        } catch (DataIntegrityViolationException exception) {

            // Identifica especificamente a duplicidade do nome.
            if (violouUnicidadeDoNome(exception)) {

                throw new ProdutoDuplicadoException(
                        "Já existe um produto cadastrado com esse nome."
                );
            }

            // Preserva outras violações de integridade.
            throw exception;
        }
    }

// ************************************************************
// IDENTIFICAÇÃO DA VIOLAÇÃO DE UNICIDADE
// ************************************************************

    private boolean violouUnicidadeDoNome(
            Throwable exception) {

        Throwable causa = exception;

        // Percorre a cadeia de exceções.
        while (causa != null) {

            if (causa instanceof PSQLException violacao) {

                // Obtém os detalhes do erro retornado pelo PostgreSQL.
                ServerErrorMessage detalhes =
                        violacao.getServerErrorMessage();

                // Identifica o código de unicidade e o índice violado.
                if ("23505".equals(violacao.getSQLState())
                        && detalhes != null
                        && INDICE_NOME_PRODUTO.equals(
                        detalhes.getConstraint()
                )) {

                    return true;
                }
            }

            causa = causa.getCause();
        }

        return false;
    }

    // ************************************************************
    // CONVERSÃO DA ENTIDADE PARA O DOMÍNIO
    // ************************************************************

    private Produto converterParaDominio(
            ProdutoJpaEntity entidade) {

        return new Produto(
                entidade.getId(),
                entidade.getCodigo(),
                entidade.getNome(),
                entidade.getDescricao(),
                entidade.getImagemUrl()
        );
    }
}