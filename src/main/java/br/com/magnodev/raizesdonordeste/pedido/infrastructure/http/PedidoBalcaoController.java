package br.com.magnodev.raizesdonordeste.pedido.infrastructure.http;

import br.com.magnodev.raizesdonordeste.pedido.application.exception.EstoqueInsuficienteException;
import br.com.magnodev.raizesdonordeste.pedido.application.usecase.CalcularPedidoUseCase.ItemSolicitado;
import br.com.magnodev.raizesdonordeste.pedido.application.usecase.CriarPedidoBalcaoUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoBalcaoController {

    private final CriarPedidoBalcaoUseCase criarPedido;

    public PedidoBalcaoController(CriarPedidoBalcaoUseCase criarPedido) {
        this.criarPedido = criarPedido;
    }

    @PostMapping("/balcao")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoCriado criar(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CriarPedidoRequest request) {

        // A unidade do pedido vem do vínculo registrado no JWT do atendente.
        Object unidade = jwt.getClaim("unidade_id");
        if (!(unidade instanceof Number unidadeId) || unidadeId.longValue() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Atendente sem vínculo com uma unidade.");
        }

        var itens = request.itens().stream()
                .map(item -> new ItemSolicitado(item.ofertaUnidadeId(), item.quantidade()))
                .toList();

        try {
            long pedidoId = criarPedido.executar(unidadeId.longValue(), itens);
            return new PedidoCriado(pedidoId);
        } catch (EstoqueInsuficienteException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, exception.getMessage(), exception);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }

    public record CriarPedidoRequest(
            @NotEmpty List<@NotNull @Valid ItemRequest> itens
    ) {}

    public record ItemRequest(
            @Positive long ofertaUnidadeId,
            @Positive int quantidade
    ) {}

    public record PedidoCriado(long pedidoId) {}
}