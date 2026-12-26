package br.com.magnodev.raizesdonordeste.erros.exception;

// ************************************************************
// EXCEÇÃO PERSONALIZADA - DADOS INVÁLIDOS
// ************************************************************

public class DadosInvalidosException
        extends IllegalArgumentException {

    // Recebe a mensagem referente aos dados inválidos.
    public DadosInvalidosException(String mensagem) {

        super(mensagem);
    }
}