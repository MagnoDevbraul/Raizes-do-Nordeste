package br.com.magnodev.raizesdonordeste.seguranca.application.port;

import br.com.magnodev.raizesdonordeste.seguranca.application.dto.TokenGerado;
import br.com.magnodev.raizesdonordeste.seguranca.application.dto.UsuarioAutenticado;

// ************************************************************
// PORTA DE GERAÇÃO DO TOKEN DE ACESSO
// ************************************************************

public interface GeradorTokenPort {

    TokenGerado gerar(UsuarioAutenticado usuario);
}