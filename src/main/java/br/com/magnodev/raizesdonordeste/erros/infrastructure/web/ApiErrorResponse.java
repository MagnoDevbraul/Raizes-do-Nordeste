package br.com.magnodev.raizesdonordeste.erros.infrastructure.web;

import java.util.List;
import java.util.Map;

// ************************************************************
// DTO DE RESPOSTA - ERROS DA API
// ************************************************************

public record ApiErrorResponse(

        int status,
        String erro,
        String mensagem,
        String caminho,
        Map<String, List<String>> campos

) {
}