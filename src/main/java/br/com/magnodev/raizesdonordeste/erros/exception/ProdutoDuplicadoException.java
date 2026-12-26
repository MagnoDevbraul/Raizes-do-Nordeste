package br.com.magnodev.raizesdonordeste.erros.exception;

// ************************************************************
// EXCEÇÃO PERSONALIZADA - PRODUTO DUPLICADO
// ************************************************************

public class ProdutoDuplicadoException extends RuntimeException {

    // Recebe a mensagem referente à duplicidade do produto.
    public ProdutoDuplicadoException(String mensagem) {

        super(mensagem);
    }
}