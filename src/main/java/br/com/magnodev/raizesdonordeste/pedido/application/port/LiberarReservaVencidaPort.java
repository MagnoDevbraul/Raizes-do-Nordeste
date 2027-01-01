package br.com.magnodev.raizesdonordeste.pedido.application.port;

public interface LiberarReservaVencidaPort {

    // Retorna quantas reservas foram liberadas para o pedido informado.
    int liberar(long pedidoId);
}