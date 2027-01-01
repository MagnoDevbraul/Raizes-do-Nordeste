package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.http;

import java.time.Instant;

// ************************************************************
// DTO DE SAÍDA - LOGIN DE USUÁRIO
// ************************************************************

public record LoginResponse(

        String token,

        String tipo,

        Instant expiraEm

) {

    // ********************************************************
    // PROTEÇÃO DO TOKEN EM REPRESENTAÇÕES TEXTUAIS
    // ********************************************************

    @Override
    public String toString() {

        return "LoginResponse[" +
                "tipo=" + tipo +
                ", expiraEm=" + expiraEm +
                "]";
    }
}