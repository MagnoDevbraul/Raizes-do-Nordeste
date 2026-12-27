package br.com.magnodev.raizesdonordeste.seguranca.application.dto;

import java.time.Instant;

// ************************************************************
// TOKEN JWT GERADO
// ************************************************************

public record TokenGerado(

        String token,
        Instant expiraEm

) {

    // Impede a exposição do token em representações textuais.

    @Override
    public String toString() {

        return "TokenGerado[expiraEm=" + expiraEm + "]";
    }
}