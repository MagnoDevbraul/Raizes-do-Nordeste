package br.com.magnodev.raizesdonordeste.seguranca.application.port;

import br.com.magnodev.raizesdonordeste.seguranca.domain.Usuario;

import java.util.Optional;

// ************************************************************
// PORTA DE CONSULTA - USUÁRIO
// ************************************************************

public interface UsuarioRepositoryPort {

    Optional<Usuario> buscarPorId(Long id);

    Optional<Usuario> buscarPorEmail(String email);
}