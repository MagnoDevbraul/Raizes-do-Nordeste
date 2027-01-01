package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.http;

import jakarta.validation.constraints.NotBlank;

// ************************************************************
// DTO DE ENTRADA - LOGIN DE USUÁRIO
// ************************************************************

public record LoginRequest(

        @NotBlank(message = "O e-mail é obrigatório.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        String senha

) {

    // ********************************************************
    // PROTEÇÃO DA SENHA EM REPRESENTAÇÕES TEXTUAIS
    // ********************************************************

    @Override
    public String toString() {

        return "LoginRequest[credenciais protegidas]";
    }
}