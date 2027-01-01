package br.com.magnodev.raizesdonordeste.pedido.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.pedido.application.port.LiberarReservaVencidaPort;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class LiberarReservaVencidaAdapter implements LiberarReservaVencidaPort {

    private final NamedParameterJdbcTemplate jdbc;

    public LiberarReservaVencidaAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public int liberar(long pedidoId) {
        // Encerra o pedido, libera as reservas e devolve o saldo no mesmo comando.
        return jdbc.update("""
                WITH pedido_expirado AS (
                    UPDATE public.pedido AS pedido
                    SET status = 'EXPIRADO'
                    WHERE pedido.id = :pedidoId
                      AND pedido.status = 'AGUARDANDO_PAGAMENTO'
                      AND NOT EXISTS (
                          SELECT 1
                          FROM public.pagamento AS pagamento
                          WHERE pagamento.pedido_id = pedido.id
                      )
                      AND EXISTS (
                          SELECT 1
                          FROM public.reserva_estoque AS reserva
                          WHERE reserva.pedido_id = pedido.id
                            AND reserva.status = 'ATIVA'
                            AND reserva.expira_em <= CURRENT_TIMESTAMP
                      )
                      AND NOT EXISTS (
                          SELECT 1
                          FROM public.reserva_estoque AS reserva
                          WHERE reserva.pedido_id = pedido.id
                            AND reserva.status = 'ATIVA'
                            AND reserva.expira_em > CURRENT_TIMESTAMP
                      )
                    RETURNING pedido.id
                ),
                reservas_liberadas AS (
                    UPDATE public.reserva_estoque AS reserva
                    SET status = 'LIBERADA'
                    FROM pedido_expirado
                    WHERE reserva.pedido_id = pedido_expirado.id
                      AND reserva.status = 'ATIVA'
                    RETURNING reserva.estoque_unidade_id, reserva.quantidade
                )
                UPDATE public.estoque_unidade AS estoque
                SET quantidade_reservada = estoque.quantidade_reservada - reserva.quantidade
                FROM reservas_liberadas AS reserva
                WHERE estoque.id = reserva.estoque_unidade_id
                """, Map.of("pedidoId", pedidoId));
    }
}