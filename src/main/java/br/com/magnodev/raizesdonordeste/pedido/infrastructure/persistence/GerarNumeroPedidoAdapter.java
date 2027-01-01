package br.com.magnodev.raizesdonordeste.pedido.infrastructure.persistence;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Repository
public class GerarNumeroPedidoAdapter {

    private final NamedParameterJdbcTemplate jdbc;

    public GerarNumeroPedidoAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Exige que a transação de criação do pedido já esteja aberta.
    @Transactional(propagation = Propagation.MANDATORY)
    public long proximoNumero(long unidadeId) {
        var parametros = Map.of("unidadeId", unidadeId);

        // Mantém a unidade bloqueada até a gravação do pedido ser concluída.
        var unidades = jdbc.queryForList("""
                SELECT id
                FROM public.unidade
                WHERE id = :unidadeId
                FOR NO KEY UPDATE
                """, parametros, Long.class);

        if (unidades.isEmpty()) {
            throw new IllegalArgumentException("Unidade inexistente: " + unidadeId);
        }

        // Após obter o bloqueio, consulta o último número já gravado na unidade.
        return jdbc.queryForObject("""
                SELECT COALESCE(MAX(numero) + 1, 1000::bigint)
                FROM public.pedido
                WHERE unidade_id = :unidadeId
                """, parametros, Long.class);
    }
}