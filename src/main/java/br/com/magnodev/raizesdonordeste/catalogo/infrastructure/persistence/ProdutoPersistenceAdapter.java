package br.com.magnodev.raizesdonordeste.catalogo.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.ProdutoRepositoryPort;
import br.com.magnodev.raizesdonordeste.catalogo.application.port.SalvarProdutoPort;
import br.com.magnodev.raizesdonordeste.catalogo.application.port.AtualizarProdutoPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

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

        ProdutoJpaEntity entidadeSalva =
                repository.saveAndFlush(entidade);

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

                    // Persiste as alterações no banco de dados.
                    ProdutoJpaEntity entidadeAtualizada =
                            repository.saveAndFlush(entidade);

                    // Converte a entidade atualizada para o domínio.
                    return converterParaDominio(entidadeAtualizada);
                });

        // Caso o produto não exista, retorna Optional.empty().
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