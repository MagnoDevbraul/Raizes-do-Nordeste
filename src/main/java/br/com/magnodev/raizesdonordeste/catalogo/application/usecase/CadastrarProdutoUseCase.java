package br.com.magnodev.raizesdonordeste.catalogo.application.usecase;

import br.com.magnodev.raizesdonordeste.catalogo.application.port.SalvarProdutoPort;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import org.springframework.stereotype.Service;

// ************************************************************
// CASO DE USO - CADASTRAR PRODUTO
// ************************************************************

@Service
public class CadastrarProdutoUseCase {

    private final SalvarProdutoPort salvarProdutoPort;

    // Injeção de dependência por construtor.
    public CadastrarProdutoUseCase(
            SalvarProdutoPort salvarProdutoPort) {

        this.salvarProdutoPort = salvarProdutoPort;
    }

    // ************************************************************
    // EXECUÇÃO DO CASO DE USO
    // ************************************************************

    public Produto executar(
            String nome,
            String descricao,
            String imagemUrl) {

        // Cria e valida o produto no domínio.
        Produto produto = Produto.novo(
                nome,
                descricao,
                imagemUrl
        );

        // Encaminha o produto para persistência.
        return salvarProdutoPort.salvar(produto);
    }
}