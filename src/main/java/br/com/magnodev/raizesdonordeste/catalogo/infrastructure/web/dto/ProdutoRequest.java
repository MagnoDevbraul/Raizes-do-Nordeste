package br.com.magnodev.raizesdonordeste.catalogo.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// ************************************************************
// DTO DE ENTRADA - CADASTRO DE PRODUTO
// ************************************************************

public record ProdutoRequest(

        @NotBlank(message = "O nome do produto é obrigatório.")
        @Size(
                max = 120,
                message = "O nome deve possuir no máximo 120 caracteres."
        )
        String nome,

        String descricao,

        @Size(
                max = 2048,
                message = "A URL da imagem deve possuir no máximo 2048 caracteres."
        )
        String imagemUrl

) {
}