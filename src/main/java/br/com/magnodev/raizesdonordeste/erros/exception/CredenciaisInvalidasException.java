package br.com.magnodev.raizesdonordeste.erros.exception;

// ************************************************************
// EXCEÇÃO - CREDENCIAIS INVÁLIDAS
// ************************************************************

public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {

        super("Credenciais inválidas.");
    }
}