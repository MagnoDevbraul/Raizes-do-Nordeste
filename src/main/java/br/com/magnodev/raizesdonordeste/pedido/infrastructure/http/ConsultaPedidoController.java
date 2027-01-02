package br.com.magnodev.raizesdonordeste.pedido.infrastructure.http;

import br.com.magnodev.raizesdonordeste.pedido.application.port.ConsultarPedidoPort.PedidoResumo;
import br.com.magnodev.raizesdonordeste.pedido.application.usecase.ConsultarPedidoUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class ConsultaPedidoController {

    private final ConsultarPedidoUseCase consultarPedido;

    public ConsultaPedidoController(ConsultarPedidoUseCase consultarPedido) {
        this.consultarPedido = consultarPedido;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResumo> consultar(
            @PathVariable("id") long pedidoId,
            @AuthenticationPrincipal Jwt jwt) {

        // A unidade vem do vínculo registrado no JWT do atendente.
        Object unidade = jwt.getClaim("unidade_id");
        if (!(unidade instanceof Number unidadeId) || unidadeId.longValue() <= 0) {
            return ResponseEntity.status(403).build();
        }

        // Pedido inexistente ou pertencente a outra unidade resulta em 404.
        return ResponseEntity.of(consultarPedido.executar(pedidoId, unidadeId.longValue()));
    }
}