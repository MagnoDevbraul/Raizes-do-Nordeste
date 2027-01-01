package br.com.magnodev.raizesdonordeste.pedido.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.pedido.application.port.ReservarEstoquePedidoPort;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import br.com.magnodev.raizesdonordeste.pedido.application.exception.EstoqueInsuficienteException;
import java.math.BigDecimal;
import java.util.Map;

@Repository
public class ReservarEstoquePedidoAdapter implements ReservarEstoquePedidoPort {

    private final NamedParameterJdbcTemplate jdbc;

    public ReservarEstoquePedidoAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void reservar(long pedidoId) {
        // Soma o consumo por ingrediente, inclusive quando vários itens o utilizam.
        var necessidades = jdbc.query("""
                SELECT estoque.id AS estoque_id,
                       SUM(item.quantidade * ficha.quantidade) AS quantidade
                FROM public.item_pedido AS item
                JOIN public.pedido AS pedido
                  ON pedido.id = item.pedido_id
                LEFT JOIN public.oferta_unidade AS oferta
                  ON oferta.id = item.oferta_unidade_id
                 AND oferta.unidade_id = pedido.unidade_id
                 AND oferta.disponivel = true
                LEFT JOIN public.ficha_tecnica AS ficha
                  ON ficha.produto_id = oferta.produto_id
                LEFT JOIN public.item_estoque AS ingrediente
                  ON ingrediente.id = ficha.item_estoque_id
                 AND ingrediente.ativo = true
                LEFT JOIN public.estoque_unidade AS estoque
                  ON estoque.item_estoque_id = ingrediente.id
                 AND estoque.unidade_id = pedido.unidade_id
                WHERE item.pedido_id = :pedidoId
                GROUP BY estoque.id
                ORDER BY estoque.id
                """, Map.of("pedidoId", pedidoId), (linha, indice) -> new Necessidade(
                linha.getObject("estoque_id", Long.class),
                linha.getBigDecimal("quantidade")
        ));

        if (necessidades.isEmpty()
                || necessidades.stream().anyMatch(item -> item.estoqueId() == null)) {
            throw new IllegalStateException("O pedido contém item sem ficha ou estoque disponível na unidade.");
        }

        for (var necessidade : necessidades) {
            var parametros = Map.of(
                    "pedidoId", pedidoId,
                    "estoqueId", necessidade.estoqueId(),
                    "quantidade", necessidade.quantidade()
            );

            // Confere o saldo na própria atualização, mesmo com pedidos simultâneos.
            int atualizados = jdbc.update("""
                    UPDATE public.estoque_unidade
                    SET quantidade_reservada = quantidade_reservada + :quantidade
                    WHERE id = :estoqueId
                      AND quantidade_fisica - quantidade_reservada >= :quantidade
                    """, parametros);

            if (atualizados != 1) {
                throw new EstoqueInsuficienteException();
            }

            // O banco define o estado ATIVA e a validade de 10 minutos.
            jdbc.update("""
                    INSERT INTO public.reserva_estoque (
                        pedido_id, estoque_unidade_id, quantidade
                    )
                    VALUES (:pedidoId, :estoqueId, :quantidade)
                    """, parametros);
        }
    }

    private record Necessidade(Long estoqueId, BigDecimal quantidade) {}
}