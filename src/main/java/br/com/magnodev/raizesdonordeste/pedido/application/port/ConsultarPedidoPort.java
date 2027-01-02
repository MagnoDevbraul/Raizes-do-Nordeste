package br.com.magnodev.raizesdonordeste.pedido.application.port;

import java.math.BigDecimal;
import java.util.Optional;

public interface ConsultarPedidoPort {

    // Retorna o resumo somente se o pedido pertencer à unidade informada.
    Optional<PedidoResumo> buscarPorIdEUnidade(long pedidoId, long unidadeId);

    record PedidoResumo(
            long pedidoId,
            long numero,
            String status,
            BigDecimal total
    ) {}
}