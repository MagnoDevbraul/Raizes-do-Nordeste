package br.com.magnodev.raizesdonordeste.pedido.application.port;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;

public interface ConsultarOfertasPedidoPort {

    // Retorna o preço de cada oferta disponível na unidade, pelo ID da oferta.
    Map<Long, BigDecimal> buscarPrecosDisponiveis(
            long unidadeId, Collection<Long> ofertaIds);
}