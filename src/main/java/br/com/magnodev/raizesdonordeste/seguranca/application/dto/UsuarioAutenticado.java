package br.com.magnodev.raizesdonordeste.seguranca.application.dto;

import br.com.magnodev.raizesdonordeste.seguranca.domain.PerfilUsuario;

// ************************************************************
// DADOS DO USUÁRIO AUTENTICADO
// ************************************************************

public record UsuarioAutenticado(

        Long id,
        PerfilUsuario perfil,
        Long unidadeId

) {
}