package br.com.magnodev.raizesdonordeste.pedido.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.pedido.application.usecase.CalcularPedidoUseCase.Resultado;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import br.com.magnodev.raizesdonordeste.pedido.application.port.GravarPedidoPort;
import java.util.Map;

@Repository
public class GravarPedidoAdapter implements GravarPedidoPort {

    private final NamedParameterJdbcTemplate jdbc;
    private final GerarNumeroPedidoAdapter gerarNumero;

    public GravarPedidoAdapter(
            NamedParameterJdbcTemplate jdbc,
            GerarNumeroPedidoAdapter gerarNumero) {
        this.jdbc = jdbc;
        this.gerarNumero = gerarNumero;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public long gravarPedidoBalcao(long unidadeId, Resultado calculo) {
        // Obtém o número enquanto mantém a unidade bloqueada na transação.
        long numero = gerarNumero.proximoNumero(unidadeId);

        // Sem desconto de fidelidade, o total é igual ao subtotal.
        long pedidoId = jdbc.queryForObject("""
                INSERT INTO public.pedido (
                    unidade_id, numero, canal, modalidade, status, subtotal, total
                )
                VALUES (
                    :unidadeId, :numero, 'BALCAO', 'RETIRADA',
                    'AGUARDANDO_PAGAMENTO', :subtotal, :subtotal
                )
                RETURNING id
                """, Map.of(
                "unidadeId", unidadeId,
                "numero", numero,
                "subtotal", calculo.subtotal()
        ), Long.class);

        // Registra o preço e o subtotal de cada item no momento do pedido.
        for (var item : calculo.itens()) {
            jdbc.update("""
                    INSERT INTO public.item_pedido (
                        pedido_id, oferta_unidade_id, quantidade, preco_unitario, subtotal
                    )
                    VALUES (
                        :pedidoId, :ofertaId, :quantidade, :precoUnitario, :subtotal
                    )
                    """, Map.of(
                    "pedidoId", pedidoId,
                    "ofertaId", item.ofertaUnidadeId(),
                    "quantidade", item.quantidade(),
                    "precoUnitario", item.precoUnitario(),
                    "subtotal", item.subtotal()
            ));
        }

        return pedidoId;
    }
}