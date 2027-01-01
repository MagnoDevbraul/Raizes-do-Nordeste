package br.com.magnodev.raizesdonordeste.pedido.application.port;

import br.com.magnodev.raizesdonordeste.pedido.application.usecase.CalcularPedidoUseCase.Resultado;

public interface GravarPedidoPort {

    long gravarPedidoBalcao(long unidadeId, Resultado calculo);
}