package br.com.magnodev.raizesdonordeste.seguranca.application.port;

import br.com.magnodev.raizesdonordeste.seguranca.domain.Usuario;

// ************************************************************
// PORTA DE CADASTRO - USUÁRIO
// ************************************************************

public interface SalvarUsuarioPort {

    Usuario salvar(Usuario usuario);
}