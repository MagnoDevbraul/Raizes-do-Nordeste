package br.com.magnodev.raizesdonordeste.pedido.application.usecase;

import br.com.magnodev.raizesdonordeste.pedido.application.usecase.CalcularPedidoUseCase.ItemSolicitado;
import br.com.magnodev.raizesdonordeste.pedido.application.port.GravarPedidoPort;
import br.com.magnodev.raizesdonordeste.pedido.application.port.ReservarEstoquePedidoPort;
import br.com.magnodev.raizesdonordeste.pedido.infrastructure.persistence.GravarPedidoAdapter;
import br.com.magnodev.raizesdonordeste.pedido.infrastructure.persistence.ReservarEstoquePedidoAdapter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CriarPedidoBalcaoUseCase {

    private final CalcularPedidoUseCase calcularPedido;
    private final GravarPedidoPort gravarPedido;
    private final ReservarEstoquePedidoPort reservarEstoque;

    public CriarPedidoBalcaoUseCase(
            CalcularPedidoUseCase calcularPedido,
            GravarPedidoPort gravarPedido,
            ReservarEstoquePedidoPort reservarEstoque) {
        this.calcularPedido = calcularPedido;
        this.gravarPedido = gravarPedido;
        this.reservarEstoque = reservarEstoque;
    }

    @Transactional
    public long executar(long unidadeId, List<ItemSolicitado> itens) {
        // Pedido, itens e reservas são gravados juntos.
        var calculo = calcularPedido.executar(unidadeId, itens);
        long pedidoId = gravarPedido.gravarPedidoBalcao(unidadeId, calculo);
        reservarEstoque.reservar(pedidoId);
        return pedidoId;
    }
}