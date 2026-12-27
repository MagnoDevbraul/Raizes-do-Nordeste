package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// ************************************************************
// REPOSITÓRIO JPA - USUÁRIO
// ************************************************************

public interface UsuarioJpaRepository
        extends JpaRepository<UsuarioJpaEntity, Long> {

    // ********************************************************
    // CONSULTA DE USUÁRIO PELO E-MAIL
    // ********************************************************

    Optional<UsuarioJpaEntity> findByEmail(String email);
}