package br.com.magnodev.raizesdonordeste.pedido.application.port;

import java.util.Map;

public interface ValidarEstoquePedidoPort {

    // Recebe o ID de cada oferta e a quantidade total solicitada.
    // Só retorna true quando todas as fichas e saldos permitem atender o pedido.
    boolean temEstoqueSuficiente(
            long unidadeId,
            Map<Long, Integer> quantidadesPorOferta
    );
}