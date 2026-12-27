package br.com.magnodev.raizesdonordeste.seguranca.application.port;

// ************************************************************
// PORTA DE PROTEÇÃO DE SENHAS
// ************************************************************

public interface CodificadorSenhaPort {

    String codificar(String senha);

    boolean corresponde(String senha, String senhaHash);
}