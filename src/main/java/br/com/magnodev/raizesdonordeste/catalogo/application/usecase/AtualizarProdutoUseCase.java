package br.com.magnodev.raizesdonordeste.catalogo.application.usecase;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.AtualizarProdutoPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import org.springframework.stereotype.Service;

import java.util.Optional;

// ************************************************************
// CASO DE USO - ATUALIZAÇÃO DE PRODUTO
// ************************************************************

@Service
public class AtualizarProdutoUseCase {

    private final AtualizarProdutoPort repositoryPort;

    // ************************************************************
    // INJEÇÃO DE DEPENDÊNCIA POR CONSTRUTOR
    // ************************************************************

    public AtualizarProdutoUseCase(
            AtualizarProdutoPort repositoryPort) {

        this.repositoryPort = repositoryPort;
    }

    // ************************************************************
    // EXECUÇÃO DO CASO DE USO
    // ************************************************************

    public Optional<Produto> executar(
            Long id,
            String nome,
            String descricao,
            String imagemUrl) {

        // Reutiliza as validações existentes no domínio.
        Produto dados = Produto.novo(
                nome,
                descricao,
                imagemUrl
        );

        // Encaminha os dados validados para a atualização
        // do produto identificado pelo ID recebido.
        return repositoryPort.atualizar(id, dados);
    }
}