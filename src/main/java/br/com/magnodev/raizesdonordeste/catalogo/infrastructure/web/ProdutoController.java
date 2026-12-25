package br.com.magnodev.raizesdonordeste.catalogo.infrastructure.web;

import br.com.magnodev.raizesdonordeste.catalogo.application.usecase.ListarProdutosUseCase;
import br.com.magnodev.raizesdonordeste.catalogo.application.usecase.BuscarProdutoPorIdUseCase;
import br.com.magnodev.raizesdonordeste.catalogo.application.usecase.CadastrarProdutoUseCase;
import br.com.magnodev.raizesdonordeste.catalogo.application.usecase.AtualizarProdutoUseCase;
import br.com.magnodev.raizesdonordeste.catalogo.infrastructure.web.dto.ProdutoRequest;
import br.com.magnodev.raizesdonordeste.catalogo.infrastructure.web.dto.ProdutoResponse;
import br.com.magnodev.raizesdonordeste.catalogo.domain.Produto;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

// ************************************************************
// CONTROLLER REST - PRODUTOS
// ************************************************************

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ListarProdutosUseCase listarProdutos;
    private final BuscarProdutoPorIdUseCase buscarProduto;
    private final CadastrarProdutoUseCase cadastrarProduto;
    private final AtualizarProdutoUseCase atualizarProduto;

    // ************************************************************
    // INJEÇÃO DE DEPENDÊNCIA POR CONSTRUTOR
    // ************************************************************

    public ProdutoController(
            ListarProdutosUseCase listarProdutos,
            BuscarProdutoPorIdUseCase buscarProduto,
            CadastrarProdutoUseCase cadastrarProduto,
            AtualizarProdutoUseCase atualizarProduto) {

        this.listarProdutos = listarProdutos;
        this.buscarProduto = buscarProduto;
        this.cadastrarProduto = cadastrarProduto;
        this.atualizarProduto = atualizarProduto;
    }

    // ************************************************************
    // ENDPOINT - LISTAR PRODUTOS
    // ************************************************************

    @GetMapping
    public List<ProdutoResponse> listarTodos() {

        return listarProdutos.executar()
                .stream()
                .map(ProdutoResponse::de)
                .toList();
    }

    // ************************************************************
    // ENDPOINT - BUSCAR PRODUTO POR ID
    // ************************************************************

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.of(
                buscarProduto.executar(id)
                        .map(ProdutoResponse::de)
        );
    }

    // ************************************************************
    // ENDPOINT - CADASTRAR PRODUTO
    // ************************************************************

    @PostMapping
    public ResponseEntity<ProdutoResponse> cadastrar(
            @Valid @RequestBody ProdutoRequest request) {

        Produto produto = cadastrarProduto.executar(
                request.nome(),
                request.descricao(),
                request.imagemUrl()
        );

        URI location = URI.create(
                "/api/produtos/" + produto.id()
        );

        return ResponseEntity
                .created(location)
                .body(ProdutoResponse.de(produto));
    }

    // ************************************************************
    // ENDPOINT - ATUALIZAR PRODUTO
    // ************************************************************

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProdutoRequest request) {

        return ResponseEntity.of(
                atualizarProduto.executar(
                                id,
                                request.nome(),
                                request.descricao(),
                                request.imagemUrl()
                        )
                        .map(ProdutoResponse::de)
        );
    }
}