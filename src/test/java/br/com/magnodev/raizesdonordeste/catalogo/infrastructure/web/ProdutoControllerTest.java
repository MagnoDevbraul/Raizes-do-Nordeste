package br.com.magnodev.raizesdonordeste.catalogo.infrastructure.web;

import br.com.magnodev.raizesdonordeste.catalogo.application.usecase.ListarProdutosUseCase;
import br.com.magnodev.raizesdonordeste.catalogo.application.usecase.BuscarProdutoPorIdUseCase;
import br.com.magnodev.raizesdonordeste.catalogo.application.usecase.CadastrarProdutoUseCase;
import br.com.magnodev.raizesdonordeste.catalogo.application.usecase.AtualizarProdutoUseCase;

import br.com.magnodev.raizesdonordeste.erros.exception.ProdutoDuplicadoException;
import br.com.magnodev.raizesdonordeste.erros.infrastructure.web.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

// ************************************************************
// TESTES DOS CONTRATOS HTTP - PRODUTO CONTROLLER
// ************************************************************

@ExtendWith(MockitoExtension.class)
class ProdutoControllerTest {

    private static final String URL = "/api/produtos";

    private static final String MENSAGEM_DUPLICIDADE =
            "Já existe um produto cadastrado com esse nome.";

    @Mock
    private ListarProdutosUseCase listarProdutos;

    @Mock
    private BuscarProdutoPorIdUseCase buscarProduto;

    @Mock
    private CadastrarProdutoUseCase cadastrarProduto;

    @Mock
    private AtualizarProdutoUseCase atualizarProduto;

    private MockMvc mockMvc;

    // ********************************************************
    // CONFIGURAÇÃO DO AMBIENTE DE TESTES
    // ********************************************************

    @BeforeEach
    void configurar() {

        ProdutoController controller = new ProdutoController(
                listarProdutos,
                buscarProduto,
                cadastrarProduto,
                atualizarProduto
        );

        // Configura o Controller isoladamente, utilizando
        // o tratamento global de exceções da aplicação.

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .defaultResponseCharacterEncoding(
                        StandardCharsets.UTF_8
                )
                .build();
    }

    // ********************************************************
    // TESTE 01 - GET - PRODUTO INEXISTENTE
    // HTTP 404 - NOT FOUND
    // ********************************************************

    @Test
    void deveRetornar404AoBuscarProdutoInexistente()
            throws Exception {

        when(buscarProduto.executar(999999L))
                .thenReturn(Optional.empty());

        ResultActions resposta = mockMvc.perform(
                get(URL + "/{id}", 999999L)
        );

        validarErro(
                resposta,
                404,
                "Not Found",
                "Produto com ID 999999 não encontrado.",
                URL + "/999999"
        );

        resposta.andExpect(
                jsonPath("$.campos").isEmpty()
        );

        verify(buscarProduto).executar(999999L);
    }

    // ********************************************************
    // TESTE 02 - GET - ID NÃO NUMÉRICO
    // HTTP 400 - BAD REQUEST
    // ********************************************************

    @Test
    void deveRetornar400QuandoIdNaoForNumerico()
            throws Exception {

        ResultActions resposta = mockMvc.perform(
                get(URL + "/{id}", "abc")
        );

        validarErro(
                resposta,
                400,
                "Bad Request",
                "Parâmetro inválido: id",
                URL + "/abc"
        );

        resposta.andExpect(
                jsonPath("$.campos").isEmpty()
        );

        // O caso de uso não deve ser executado
        // quando o parâmetro possui tipo inválido.

        verifyNoInteractions(buscarProduto);
    }

    // ********************************************************
    // TESTE 03 - POST - NOME DO PRODUTO VAZIO
    // HTTP 400 - BAD REQUEST
    // ********************************************************

    @Test
    void deveRetornar400AoCadastrarProdutoSemNome()
            throws Exception {

        String json = """
                {
                    "nome": "",
                    "descricao": "Teste de validação.",
                    "imagemUrl": null
                }
                """;

        ResultActions resposta = mockMvc.perform(
                post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        );

        validarErro(
                resposta,
                400,
                "Bad Request",
                "Existem dados inválidos na requisição.",
                URL
        );

        resposta.andExpect(
                jsonPath("$.campos.nome[0]")
                        .value("O nome do produto é obrigatório.")
        );

        verifyNoInteractions(cadastrarProduto);
    }

    // ********************************************************
    // TESTE 04 - POST - JSON MALFORMADO
    // HTTP 400 - BAD REQUEST
    // ********************************************************

    @Test
    void deveRetornar400AoReceberJsonMalformado()
            throws Exception {

        // JSON propositalmente incompleto.

        String json = """
                {
                    "nome": "Produto de teste"
                """;

        ResultActions resposta = mockMvc.perform(
                post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        );

        validarErro(
                resposta,
                400,
                "Bad Request",
                "O corpo da requisição está ausente ou inválido.",
                URL
        );

        resposta.andExpect(
                jsonPath("$.campos").isEmpty()
        );

        verifyNoInteractions(cadastrarProduto);
    }

    // ********************************************************
    // TESTE 05 - POST - PRODUTO DUPLICADO
    // HTTP 409 - CONFLICT
    // ********************************************************

    @Test
    void deveRetornar409AoCadastrarProdutoDuplicado()
            throws Exception {

        String json = """
                {
                    "nome": "Cuscuz Nordestino",
                    "descricao": "Teste de duplicidade.",
                    "imagemUrl": null
                }
                """;

        ProdutoDuplicadoException exception =
                new ProdutoDuplicadoException(
                        MENSAGEM_DUPLICIDADE
                );

        when(cadastrarProduto.executar(
                "Cuscuz Nordestino",
                "Teste de duplicidade.",
                null
        )).thenThrow(exception);

        ResultActions resposta = mockMvc.perform(
                post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        );

        validarErro(
                resposta,
                409,
                "Conflict",
                MENSAGEM_DUPLICIDADE,
                URL
        );

        resposta.andExpect(
                jsonPath("$.campos").isEmpty()
        );

        verify(cadastrarProduto).executar(
                "Cuscuz Nordestino",
                "Teste de duplicidade.",
                null
        );
    }

    // ********************************************************
    // TESTE 06 - PUT - PRODUTO INEXISTENTE
    // HTTP 404 - NOT FOUND
    // ********************************************************

    @Test
    void deveRetornar404AoAtualizarProdutoInexistente()
            throws Exception {

        String json = """
                {
                    "nome": "Produto de teste",
                    "descricao": "Teste de atualização.",
                    "imagemUrl": null
                }
                """;

        when(atualizarProduto.executar(
                999999L,
                "Produto de teste",
                "Teste de atualização.",
                null
        )).thenReturn(Optional.empty());

        ResultActions resposta = mockMvc.perform(
                put(URL + "/{id}", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        );

        validarErro(
                resposta,
                404,
                "Not Found",
                "Produto com ID 999999 não encontrado.",
                URL + "/999999"
        );

        resposta.andExpect(
                jsonPath("$.campos").isEmpty()
        );

        verify(atualizarProduto).executar(
                999999L,
                "Produto de teste",
                "Teste de atualização.",
                null
        );
    }

    // ********************************************************
    // TESTE 07 - PUT - PRODUTO INVÁLIDO
    // HTTP 400 - BAD REQUEST
    // ********************************************************

    @Test
    void deveRetornar400AoAtualizarProdutoSemNome()
            throws Exception {

        String json = """
                {
                    "nome": "",
                    "descricao": "Teste de validação.",
                    "imagemUrl": null
                }
                """;

        ResultActions resposta = mockMvc.perform(
                put(URL + "/{id}", 6L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        );

        validarErro(
                resposta,
                400,
                "Bad Request",
                "Existem dados inválidos na requisição.",
                URL + "/6"
        );

        resposta.andExpect(
                jsonPath("$.campos.nome[0]")
                        .value("O nome do produto é obrigatório.")
        );

        verifyNoInteractions(atualizarProduto);
    }

    // ********************************************************
    // TESTE 08 - PUT - NOME DE PRODUTO DUPLICADO
    // HTTP 409 - CONFLICT
    // ********************************************************

    @Test
    void deveRetornar409AoAtualizarProdutoComNomeDuplicado()
            throws Exception {

        String json = """
                {
                    "nome": "Cuscuz Nordestino",
                    "descricao": "Teste de duplicidade na atualização.",
                    "imagemUrl": null
                }
                """;

        ProdutoDuplicadoException exception =
                new ProdutoDuplicadoException(
                        MENSAGEM_DUPLICIDADE
                );

        when(atualizarProduto.executar(
                6L,
                "Cuscuz Nordestino",
                "Teste de duplicidade na atualização.",
                null
        )).thenThrow(exception);

        ResultActions resposta = mockMvc.perform(
                put(URL + "/{id}", 6L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        );

        validarErro(
                resposta,
                409,
                "Conflict",
                MENSAGEM_DUPLICIDADE,
                URL + "/6"
        );

        resposta.andExpect(
                jsonPath("$.campos").isEmpty()
        );

        verify(atualizarProduto).executar(
                6L,
                "Cuscuz Nordestino",
                "Teste de duplicidade na atualização.",
                null
        );
    }

    // ********************************************************
    // MÉTODO AUXILIAR - VALIDAÇÃO DA RESPOSTA PADRONIZADA
    // ********************************************************

    private void validarErro(
            ResultActions resposta,
            int codigoStatus,
            String erro,
            String mensagem,
            String caminho) throws Exception {

        resposta
                .andExpect(status().is(codigoStatus))
                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON
                        )
                )
                .andExpect(
                        jsonPath("$.status").value(codigoStatus)
                )
                .andExpect(
                        jsonPath("$.erro").value(erro)
                )
                .andExpect(
                        jsonPath("$.mensagem").value(mensagem)
                )
                .andExpect(
                        jsonPath("$.caminho").value(caminho)
                )
                .andExpect(
                        jsonPath("$.campos").isMap()
                );
    }
}