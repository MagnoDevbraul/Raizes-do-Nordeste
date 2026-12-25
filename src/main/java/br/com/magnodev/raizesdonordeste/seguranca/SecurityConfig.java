package br.com.magnodev.raizesdonordeste.seguranca;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

// ************************************************************
// CONFIGURAÇÃO DE SEGURANÇA - AMBIENTE LOCAL
// ************************************************************

@Configuration
@Profile("local")
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        // ************************************************************
        // IDENTIFICAÇÃO DOS ENDPOINTS DE ESCRITA
        // ************************************************************

        var cadastroProduto =
                PathPatternRequestMatcher.withDefaults()
                        .matcher(
                                HttpMethod.POST,
                                "/api/produtos"
                        );

        var atualizacaoProduto =
                PathPatternRequestMatcher.withDefaults()
                        .matcher(
                                HttpMethod.PUT,
                                "/api/produtos/{id}"
                        );

        // ************************************************************
        // CONFIGURAÇÃO DA PROTEÇÃO CSRF
        // ************************************************************

        http.csrf(csrf -> csrf
                .ignoringRequestMatchers(
                        cadastroProduto,
                        atualizacaoProduto
                )
        );

        // ************************************************************
        // CONFIGURAÇÃO DAS PERMISSÕES DE ACESSO
        // ************************************************************

        http.authorizeHttpRequests(auth -> auth

                // Permite o processamento interno de erros.
                .dispatcherTypeMatchers(
                        DispatcherType.ERROR
                ).permitAll()

                // Libera a documentação Swagger e OpenAPI.
                .requestMatchers(
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**"
                ).permitAll()

                // Libera o monitoramento da aplicação.
                .requestMatchers(
                        "/actuator/health"
                ).permitAll()

                // Libera a consulta de produtos.
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/produtos",
                        "/api/produtos/{id}"
                ).permitAll()

                // Libera temporariamente o cadastro de produtos.
                .requestMatchers(
                        cadastroProduto
                ).permitAll()

                // Libera temporariamente a atualização de produtos.
                .requestMatchers(
                        atualizacaoProduto
                ).permitAll()

                // Mantém os demais endpoints bloqueados.
                .anyRequest().denyAll()
        );

        return http.build();
    }
}