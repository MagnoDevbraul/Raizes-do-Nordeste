package br.com.magnodev.raizesdonordeste.pedido.application.exception;

public class EstoqueInsuficienteException extends RuntimeException {

    public EstoqueInsuficienteException() {
        super("Estoque insuficiente para reservar o pedido.");
    }
}