package br.com.magnodev.raizesdonordeste.pedido.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.pedido.application.port.ConsultarOfertasPedidoPort;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Repository
public class ConsultarOfertasPedidoAdapter implements ConsultarOfertasPedidoPort {

    private final NamedParameterJdbcTemplate jdbc;

    public ConsultarOfertasPedidoAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<Long, BigDecimal> buscarPrecosDisponiveis(
            long unidadeId, Collection<Long> ofertaIds) {

        if (ofertaIds.isEmpty()) {
            return Map.of();
        }

        // Restringe a consulta às ofertas disponíveis da unidade selecionada.
        return jdbc.query("""
                SELECT id, preco
                FROM public.oferta_unidade
                WHERE unidade_id = :unidadeId
                  AND disponivel = true
                  AND id IN (:ofertaIds)
                """, Map.of("unidadeId", unidadeId, "ofertaIds", ofertaIds), resultado -> {
            var precos = new HashMap<Long, BigDecimal>();
            while (resultado.next()) {
                precos.put(resultado.getLong("id"), resultado.getBigDecimal("preco"));
            }
            return precos;
        });
    }
}