package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.crypto;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// ************************************************************
// CONFIGURAÇÃO DO CODIFICADOR DE SENHAS
// ************************************************************

@Configuration
public class SenhaConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder(12);
    }
}