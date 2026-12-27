package br.com.magnodev.raizesdonordeste.erros.exception;

// ************************************************************
// EXCEÇÃO - USUÁRIO DUPLICADO
// ************************************************************

public class UsuarioDuplicadoException extends RuntimeException {

    public UsuarioDuplicadoException() {

        super("Já existe um usuário cadastrado com este e-mail.");
    }
}