package br.com.magnodev.raizesdonordeste.pedido.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.pedido.application.port.ConsultarPedidoPort;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public class ConsultarPedidoAdapter implements ConsultarPedidoPort {

    private final NamedParameterJdbcTemplate jdbc;

    public ConsultarPedidoAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<PedidoResumo> buscarPorIdEUnidade(long pedidoId, long unidadeId) {
        // Aplica o filtro de unidade antes de retornar qualquer dado do pedido.
        var pedidos = jdbc.query("""
                SELECT id, numero, status, total
                FROM public.pedido
                WHERE id = :pedidoId
                  AND unidade_id = :unidadeId
                """,
                Map.of("pedidoId", pedidoId, "unidadeId", unidadeId),
                (linha, indice) -> new PedidoResumo(
                        linha.getLong("id"),
                        linha.getLong("numero"),
                        linha.getString("status"),
                        linha.getBigDecimal("total")
                )
        );

        return pedidos.stream().findFirst();
    }
}