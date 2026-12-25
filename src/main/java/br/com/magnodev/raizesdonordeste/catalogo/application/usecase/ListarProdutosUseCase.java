package br.com.magnodev.raizesdonordeste.catalogo.application.usecase;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.ProdutoRepositoryPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;
import org.springframework.stereotype.Service;

import java.util.List;

// ************************************************************
// CASO DE USO - LISTAR PRODUTOS
// ************************************************************

@Service
public class ListarProdutosUseCase {

    private final ProdutoRepositoryPort produtoRepository;

    // Injeção de dependência por construtor.
    public ListarProdutosUseCase(
            ProdutoRepositoryPort produtoRepository) {

        this.produtoRepository = produtoRepository;
    }

    // Executa o caso de uso de consulta ao catálogo.
    public List<Produto> executar() {

        return produtoRepository.listarTodos();
    }
}