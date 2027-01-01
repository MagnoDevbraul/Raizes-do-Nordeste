package br.com.magnodev.raizesdonordeste.pedido.application.usecase;

import br.com.magnodev.raizesdonordeste.pedido.application.port.ConsultarOfertasPedidoPort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CalcularPedidoUseCase {

    private final ConsultarOfertasPedidoPort consultarOfertas;

    public CalcularPedidoUseCase(ConsultarOfertasPedidoPort consultarOfertas) {
        this.consultarOfertas = consultarOfertas;
    }

    public Resultado executar(long unidadeId, List<ItemSolicitado> itens) {
        if (unidadeId <= 0 || itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Informe uma unidade válida e ao menos um item.");
        }

        for (var item : itens) {
            if (item == null || item.ofertaUnidadeId() <= 0 || item.quantidade() <= 0) {
                throw new IllegalArgumentException("Cada item deve ter uma oferta e quantidade válidas.");
            }
        }

        // Carrega todos os preços em uma única consulta ao banco.
        var ofertaIds = itens.stream().map(ItemSolicitado::ofertaUnidadeId).distinct().toList();
        var precos = consultarOfertas.buscarPrecosDisponiveis(unidadeId, ofertaIds);

        var itensCalculados = new ArrayList<ItemCalculado>();
        var subtotal = BigDecimal.ZERO;

        for (var item : itens) {
            var preco = precos.get(item.ofertaUnidadeId());
            if (preco == null) {
                throw new IllegalArgumentException(
                        "Oferta indisponível na unidade: " + item.ofertaUnidadeId());
            }

            var subtotalItem = preco.multiply(BigDecimal.valueOf(item.quantidade()));
            itensCalculados.add(new ItemCalculado(
                    item.ofertaUnidadeId(), item.quantidade(), preco, subtotalItem));
            subtotal = subtotal.add(subtotalItem);
        }

        return new Resultado(List.copyOf(itensCalculados), subtotal);
    }

    public record ItemSolicitado(long ofertaUnidadeId, int quantidade) {}

    public record ItemCalculado(
            long ofertaUnidadeId, int quantidade, BigDecimal precoUnitario, BigDecimal subtotal
    ) {}

    public record Resultado(List<ItemCalculado> itens, BigDecimal subtotal) {}
}