package br.com.magnodev.raizesdonordeste.catalogo.application.usecase;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.ProdutoRepositoryPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import org.springframework.stereotype.Service;

import java.util.Optional;

// ************************************************************
// CASO DE USO - BUSCAR PRODUTO POR ID
// ************************************************************

@Service
public class BuscarProdutoPorIdUseCase {

    private final ProdutoRepositoryPort repositoryPort;

    // Injeção de dependência por meio da abstração.
    public BuscarProdutoPorIdUseCase(
            ProdutoRepositoryPort repositoryPort) {

        this.repositoryPort = repositoryPort;
    }

    // ************************************************************
    // EXECUÇÃO DO CASO DE USO
    // ************************************************************

    public Optional<Produto> executar(Long id) {

        return repositoryPort.buscarPorId(id);
    }
}