package br.com.magnodev.raizesdonordeste.erros.exception;

// ************************************************************
// EXCEÇÃO PERSONALIZADA - RECURSO NÃO ENCONTRADO
// ************************************************************

public class RecursoNaoEncontradoException
        extends RuntimeException {

    // Recebe a mensagem que identifica o recurso inexistente.
    public RecursoNaoEncontradoException(String mensagem) {

        super(mensagem);
    }
}