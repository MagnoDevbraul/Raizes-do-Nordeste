package br.com.magnodev.raizesdonordeste.erros.infrastructure.web;

import br.com.magnodev.raizesdonordeste.erros.exception.CredenciaisInvalidasException;
import br.com.magnodev.raizesdonordeste.erros.exception.DadosInvalidosException;
import br.com.magnodev.raizesdonordeste.erros.exception.ProdutoDuplicadoException;
import br.com.magnodev.raizesdonordeste.erros.exception.RecursoNaoEncontradoException;
import br.com.magnodev.raizesdonordeste.erros.exception.UsuarioDuplicadoException;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// ************************************************************
// TRATAMENTO GLOBAL DE EXCEÇÕES - API REST
// ************************************************************

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ********************************************************
    // HTTP 401 - CREDENCIAIS INVÁLIDAS
    // ********************************************************

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ApiErrorResponse> tratarCredenciaisInvalidas(
            CredenciaisInvalidasException exception,
            HttpServletRequest request) {

        return criarResposta(
                HttpStatus.UNAUTHORIZED,
                "Credenciais inválidas.",
                request,
                Map.of()
        );
    }

    // ********************************************************
    // HTTP 404 - RECURSO NÃO ENCONTRADO
    // ********************************************************

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> tratarRecursoNaoEncontrado(
            RecursoNaoEncontradoException exception,
            HttpServletRequest request) {

        return criarResposta(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                request,
                Map.of()
        );
    }

    // ********************************************************
    // HTTP 409 - PRODUTO DUPLICADO
    // ********************************************************

    @ExceptionHandler(ProdutoDuplicadoException.class)
    public ResponseEntity<ApiErrorResponse> tratarProdutoDuplicado(
            ProdutoDuplicadoException exception,
            HttpServletRequest request) {

        return criarResposta(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request,
                Map.of()
        );
    }

    // ********************************************************
    // HTTP 409 - USUÁRIO DUPLICADO
    // ********************************************************

    @ExceptionHandler(UsuarioDuplicadoException.class)
    public ResponseEntity<ApiErrorResponse> tratarUsuarioDuplicado(
            UsuarioDuplicadoException exception,
            HttpServletRequest request) {

        return criarResposta(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                request,
                Map.of()
        );
    }

    // ********************************************************
    // HTTP 400 - DADOS INVÁLIDOS NO DOMÍNIO
    // ********************************************************

    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<ApiErrorResponse> tratarDadosInvalidos(
            DadosInvalidosException exception,
            HttpServletRequest request) {

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                request,
                Map.of()
        );
    }

    // ********************************************************
    // HTTP 400 - ERROS DE VALIDAÇÃO DO DTO
    // ********************************************************

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> tratarValidacao(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {

        Map<String, List<String>> campos = new LinkedHashMap<>();

        // Organiza as mensagens de validação por campo.

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(erro -> {

                    String mensagem = erro.getDefaultMessage();

                    campos.computeIfAbsent(
                            erro.getField(),
                            chave -> new ArrayList<>()
                    ).add(
                            mensagem != null
                                    ? mensagem
                                    : "Valor inválido."
                    );
                });

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Existem dados inválidos na requisição.",
                request,
                campos
        );
    }

    // ********************************************************
    // HTTP 400 - JSON INVÁLIDO
    // ********************************************************

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> tratarJsonInvalido(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "O corpo da requisição está ausente ou inválido.",
                request,
                Map.of()
        );
    }

    // ********************************************************
    // HTTP 400 - PARÂMETRO COM TIPO INVÁLIDO
    // ********************************************************

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> tratarParametroInvalido(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request) {

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Parâmetro inválido: " + exception.getName(),
                request,
                Map.of()
        );
    }

    // ********************************************************
    // CONSTRUÇÃO PADRONIZADA DA RESPOSTA
    // ********************************************************

    private ResponseEntity<ApiErrorResponse> criarResposta(
            HttpStatus status,
            String mensagem,
            HttpServletRequest request,
            Map<String, List<String>> campos) {

        ApiErrorResponse resposta = new ApiErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI(),
                campos
        );

        return ResponseEntity
                .status(status)
                .body(resposta);
    }
}