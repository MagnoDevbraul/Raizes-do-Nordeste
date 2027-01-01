package br.com.magnodev.raizesdonordeste.pedido;

import br.com.magnodev.raizesdonordeste.pedido.application.usecase.CalcularPedidoUseCase;
import br.com.magnodev.raizesdonordeste.pedido.application.usecase.CalcularPedidoUseCase.ItemSolicitado;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.math.BigDecimal;

import br.com.magnodev.raizesdonordeste.pedido.application.exception.EstoqueInsuficienteException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import br.com.magnodev.raizesdonordeste.pedido.application.port.ValidarEstoquePedidoPort;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import br.com.magnodev.raizesdonordeste.pedido.application.usecase.CriarPedidoBalcaoUseCase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import br.com.magnodev.raizesdonordeste.pedido.application.port.LiberarReservaVencidaPort;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("local")
class CalcularPedidoIntegracaoTest {

    @Autowired
    private CalcularPedidoUseCase calcularPedido;

    @Test
    void deveCalcularSubtotalComPrecosDoBanco() {
        // Usa as duas ofertas disponíveis que cadastramos na unidade 1.
        var resultado = calcularPedido.executar(1L, List.of(
                new ItemSolicitado(1L, 2),
                new ItemSolicitado(2L, 3)
        ));

        assertEquals(2, resultado.itens().size());
        assertEquals(new BigDecimal("25.00"), resultado.itens().get(0).subtotal());
        assertEquals(new BigDecimal("24.00"), resultado.itens().get(1).subtotal());
        assertEquals(new BigDecimal("49.00"), resultado.subtotal());
    }

    @Autowired
    private ValidarEstoquePedidoPort validarEstoque;

    @Test
    void deveAceitarQuandoTodosOsIngredientesTemSaldo() {
        // Unidade 1: 2 cuscuzes e 3 tapiocas.
        assertTrue(validarEstoque.temEstoqueSuficiente(1L, Map.of(1L, 2, 2L, 3)));
    }

    @Test
    void deveRejeitarQuandoUmIngredienteTemSaldoInsuficiente() {
        // Seis cuscuzes precisam de 0,600 kg de flocão, acima dos 0,500 kg disponíveis.
        assertFalse(validarEstoque.temEstoqueSuficiente(1L, Map.of(1L, 6, 2L, 3)));
    }

    @Autowired
    private CriarPedidoBalcaoUseCase criarPedidoBalcao;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @Transactional
    void deveGravarPedidoComDuasReservasAtivas() {
        // O Spring reverte os dados criados neste teste ao final.
        long pedidoId = criarPedidoBalcao.executar(1L, List.of(
                new ItemSolicitado(1L, 2),
                new ItemSolicitado(2L, 3)
        ));

        assertEquals("AGUARDANDO_PAGAMENTO", jdbc.queryForObject(
                "SELECT status FROM public.pedido WHERE id = ?",
                String.class, pedidoId
        ));

        assertEquals(2L, jdbc.queryForObject(
                "SELECT COUNT(*) FROM public.item_pedido WHERE pedido_id = ?",
                Long.class, pedidoId
        ).longValue());

        assertEquals(2L, jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM public.reserva_estoque
            WHERE pedido_id = ?
              AND status = 'ATIVA'
              AND expira_em = criado_em + INTERVAL '10 minutes'
            """, Long.class, pedidoId).longValue());

        assertEquals(0, new BigDecimal("0.440").compareTo(jdbc.queryForObject("""
            SELECT SUM(quantidade)
            FROM public.reserva_estoque
            WHERE pedido_id = ?
            """, BigDecimal.class, pedidoId)));
    }

    @Test
    void deveReverterPedidoQuandoFaltarEstoque() {
        String contarPedidos = "SELECT COUNT(*) FROM public.pedido WHERE unidade_id = 1";
        Long pedidosAntes = jdbc.queryForObject(contarPedidos, Long.class);

        // Seis cuscuzes exigem mais flocão do que a unidade tem disponível.
        EstoqueInsuficienteException erro = assertThrows(
                EstoqueInsuficienteException.class,
                () -> criarPedidoBalcao.executar(1L, List.of(
                        new ItemSolicitado(1L, 6),
                        new ItemSolicitado(2L, 3)
                ))
        );

        assertEquals("Estoque insuficiente para reservar o pedido.", erro.getMessage());
        assertEquals(pedidosAntes, jdbc.queryForObject(contarPedidos, Long.class));
    }

    @Autowired
    private LiberarReservaVencidaPort liberarReservaVencida;

    @Test
    @Transactional
    void deveLiberarReservaSomenteAposVencimentoESemDuplicarDevolucao() {
        // Guarda o saldo físico e o reservado de cada ingrediente antes do pedido.
        String consultarSaldos = """
            SELECT id, quantidade_fisica, quantidade_reservada
            FROM public.estoque_unidade
            WHERE unidade_id = 1
            ORDER BY id
            """;
        var saldosAntes = jdbc.queryForList(consultarSaldos);

        long pedidoId = criarPedidoBalcao.executar(1L, List.of(
                new ItemSolicitado(1L, 2),
                new ItemSolicitado(2L, 3)
        ));

        // Dentro do prazo, as duas reservas devem permanecer ativas.
        assertEquals(0, liberarReservaVencida.liberar(pedidoId));
        String contarReservasPorStatus = """
            SELECT COUNT(*)
            FROM public.reserva_estoque
            WHERE pedido_id = ? AND status = ?
            """;
        assertEquals(2L, jdbc.queryForObject(
                contarReservasPorStatus, Long.class, pedidoId, "ATIVA"
        ).longValue());

        // Simula o vencimento preservando o intervalo de 10 minutos exigido pelo banco.
        jdbc.update("""
            UPDATE public.reserva_estoque
            SET criado_em = CURRENT_TIMESTAMP - INTERVAL '11 minutes',
                expira_em = CURRENT_TIMESTAMP - INTERVAL '1 minute'
            WHERE pedido_id = ?
            """, pedidoId);

        assertEquals(2, liberarReservaVencida.liberar(pedidoId));
        assertEquals(2L, jdbc.queryForObject(
                contarReservasPorStatus, Long.class, pedidoId, "LIBERADA"
        ).longValue());
        assertEquals("EXPIRADO", jdbc.queryForObject(
                "SELECT status FROM public.pedido WHERE id = ?",
                String.class, pedidoId
        ));
        assertEquals(saldosAntes, jdbc.queryForList(consultarSaldos));

        // Repetir a chamada deve preservar o saldo já devolvido.
        assertEquals(0, liberarReservaVencida.liberar(pedidoId));
        assertEquals(saldosAntes, jdbc.queryForList(consultarSaldos));
    }
}