package br.com.magnodev.raizesdonordeste.catalogo.domain;

import br.com.magnodev.raizesdonordeste.erros.exception.DadosInvalidosException;

// ************************************************************
// MODELO DE DOMÍNIO - PRODUTO
// ************************************************************

public record Produto(
        Long id,
        Integer codigo,
        String nome,
        String descricao,
        String imagemUrl
) {

    // ************************************************************
    // CRIAÇÃO DE UM NOVO PRODUTO
    // ************************************************************

    public static Produto novo(
            String nome,
            String descricao,
            String imagemUrl) {

        // Valida o nome obrigatório.

        if (nome == null || nome.isBlank()) {

            throw new DadosInvalidosException(
                    "O nome do produto é obrigatório."
            );
        }

        // Valida o tamanho máximo do nome.
        if (nome.length() > 120) {

            throw new DadosInvalidosException(
                    "O nome deve possuir no máximo 120 caracteres."
            );
        }

        // Valida o tamanho máximo da URL da imagem.
        if (imagemUrl != null && imagemUrl.length() > 2048) {

            throw new DadosInvalidosException(
                    "A URL da imagem deve possuir no máximo 2048 caracteres."
            );
        }

        // ID e código serão gerados pelo PostgreSQL.
        return new Produto(
                null,
                null,
                nome,
                descricao,
                imagemUrl
        );
    }
}