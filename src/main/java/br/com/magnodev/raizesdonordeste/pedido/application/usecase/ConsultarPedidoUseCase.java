package br.com.magnodev.raizesdonordeste.pedido.application.usecase;

import br.com.magnodev.raizesdonordeste.pedido.application.port.ConsultarPedidoPort;
import br.com.magnodev.raizesdonordeste.pedido.application.port.ConsultarPedidoPort.PedidoResumo;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ConsultarPedidoUseCase {

    private final ConsultarPedidoPort consultarPedido;

    public ConsultarPedidoUseCase(ConsultarPedidoPort consultarPedido) {
        this.consultarPedido = consultarPedido;
    }

    public Optional<PedidoResumo> executar(long pedidoId, long unidadeId) {
        return consultarPedido.buscarPorIdEUnidade(pedidoId, unidadeId);
    }
}