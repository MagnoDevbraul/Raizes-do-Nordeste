package br.com.magnodev.raizesdonordeste.pedido.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.pedido.application.port.ValidarEstoquePedidoPort;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

@Repository
public class ValidarEstoquePedidoAdapter implements ValidarEstoquePedidoPort {

    private final NamedParameterJdbcTemplate jdbc;

    public ValidarEstoquePedidoAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean temEstoqueSuficiente(
            long unidadeId, Map<Long, Integer> quantidadesPorOferta) {

        if (unidadeId <= 0 || quantidadesPorOferta == null || quantidadesPorOferta.isEmpty()) {
            return false;
        }

        for (var item : quantidadesPorOferta.entrySet()) {
            if (item.getKey() == null || item.getKey() <= 0
                    || item.getValue() == null || item.getValue() <= 0) {
                return false;
            }
        }

        return jdbc.query("""
                SELECT oferta.id AS oferta_id,
                       ficha.item_estoque_id,
                       ficha.quantidade AS consumo_por_porcao,
                       estoque.quantidade_fisica - estoque.quantidade_reservada AS disponivel
                FROM public.oferta_unidade AS oferta
                JOIN public.ficha_tecnica AS ficha
                  ON ficha.produto_id = oferta.produto_id
                JOIN public.item_estoque AS ingrediente
                  ON ingrediente.id = ficha.item_estoque_id
                LEFT JOIN public.estoque_unidade AS estoque
                  ON estoque.item_estoque_id = ingrediente.id
                 AND estoque.unidade_id = oferta.unidade_id
                 AND ingrediente.ativo = true
                WHERE oferta.unidade_id = :unidadeId
                  AND oferta.disponivel = true
                  AND oferta.id IN (:ofertaIds)
                """, Map.of(
                "unidadeId", unidadeId,
                "ofertaIds", quantidadesPorOferta.keySet()
        ), resultado -> {
            var ofertasComFicha = new HashSet<Long>();
            var consumoPorIngrediente = new HashMap<Long, BigDecimal>();
            var saldoPorIngrediente = new HashMap<Long, BigDecimal>();

            while (resultado.next()) {
                long ofertaId = resultado.getLong("oferta_id");
                long ingredienteId = resultado.getLong("item_estoque_id");
                BigDecimal saldo = resultado.getBigDecimal("disponivel");

                // Saldo ausente indica ingrediente inativo ou sem estoque na unidade.
                if (saldo == null) {
                    return false;
                }

                ofertasComFicha.add(ofertaId);
                saldoPorIngrediente.put(ingredienteId, saldo);

                var consumo = resultado.getBigDecimal("consumo_por_porcao")
                        .multiply(BigDecimal.valueOf(quantidadesPorOferta.get(ofertaId)));
                consumoPorIngrediente.merge(ingredienteId, consumo, BigDecimal::add);
            }

            // Uma oferta sem ficha, indisponível ou de outra unidade invalida a consulta.
            if (!ofertasComFicha.containsAll(quantidadesPorOferta.keySet())) {
                return false;
            }

            return consumoPorIngrediente.entrySet().stream()
                    .allMatch(item -> item.getValue()
                            .compareTo(saldoPorIngrediente.get(item.getKey())) <= 0);
        });
    }
}