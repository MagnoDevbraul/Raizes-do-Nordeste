package br.com.magnodev.raizesdonordeste.seguranca.domain;

import br.com.magnodev.raizesdonordeste.erros.exception.DadosInvalidosException;

import java.util.Locale;

// ************************************************************
// MODELO DE DOMÍNIO - USUÁRIO
// ************************************************************

public record Usuario(

        Long id,
        String nome,
        String email,
        String senhaHash,
        PerfilUsuario perfil,
        Long unidadeId,
        boolean ativo

) {

    // ********************************************************
    // VALIDAÇÃO DAS REGRAS DE DOMÍNIO
    // ********************************************************

    public Usuario {

        if (nome == null || nome.isBlank()) {

            throw new DadosInvalidosException(
                    "O nome do usuário é obrigatório."
            );
        }

        nome = nome.strip();

        if (nome.length() > 120) {

            throw new DadosInvalidosException(
                    "O nome deve possuir no máximo 120 caracteres."
            );
        }

        if (email == null || email.isBlank()) {

            throw new DadosInvalidosException(
                    "O e-mail do usuário é obrigatório."
            );
        }

        // Normaliza o e-mail para o padrão adotado
        // pela aplicação.

        email = email.strip().toLowerCase(Locale.ROOT);

        if (email.length() > 254) {

            throw new DadosInvalidosException(
                    "O e-mail deve possuir no máximo 254 caracteres."
            );
        }

        if (senhaHash == null || senhaHash.isBlank()) {

            throw new DadosInvalidosException(
                    "O hash da senha é obrigatório."
            );
        }

        if (senhaHash.length() > 255) {

            throw new DadosInvalidosException(
                    "O hash da senha excede o tamanho permitido."
            );
        }

        if (perfil == null) {

            throw new DadosInvalidosException(
                    "O perfil do usuário é obrigatório."
            );
        }

        if (unidadeId != null && unidadeId <= 0) {

            throw new DadosInvalidosException(
                    "O identificador da unidade é inválido."
            );
        }

        if (perfil.exigeUnidade() && unidadeId == null) {

            throw new DadosInvalidosException(
                    "O perfil informado exige vínculo com uma unidade."
            );
        }
    }

    // ********************************************************
    // PROTEÇÃO DO HASH EM REPRESENTAÇÕES TEXTUAIS
    // ********************************************************

    @Override
    public String toString() {

        return "Usuario[" +
                "id=" + id +
                ", perfil=" + perfil +
                ", unidadeId=" + unidadeId +
                ", ativo=" + ativo +
                "]";
    }
}