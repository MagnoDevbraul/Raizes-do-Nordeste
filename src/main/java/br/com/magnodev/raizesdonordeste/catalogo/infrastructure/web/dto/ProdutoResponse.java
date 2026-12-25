package br.com.magnodev.raizesdonordeste.catalogo.infrastructure.web.dto;

import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

// ************************************************************
// DTO DE RESPOSTA - PRODUTO
// ************************************************************

// Define os dados disponibilizados ao consumidor da API,
// sem expor diretamente a entidade de persistência.

public record ProdutoResponse(
        Long id,
        Integer codigo,
        String nome,
        String descricao,
        String imagemUrl
) {

    // ********************************************************
    // CONVERSÃO DO DOMÍNIO PARA O DTO
    // ********************************************************

    public static ProdutoResponse de(Produto produto) {

        return new ProdutoResponse(
                produto.id(),
                produto.codigo(),
                produto.nome(),
                produto.descricao(),
                produto.imagemUrl()
        );
    }
}