package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.jwt;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

// ************************************************************
// CONFIGURAÇÃO DE SEGURANÇA - JWT
// ************************************************************

@Configuration
public class JwtConfig {

    public static final String EMISSOR =
            "https://raizes-do-nordeste.local";

    public static final String AUDIENCIA =
            "raizes-do-nordeste-api";

    // ********************************************************
    // CONFIGURAÇÃO DA CHAVE SECRETA
    // ********************************************************

    @Bean
    public SecretKey jwtSecretKey(
            @Value("${JWT_SECRET}") String segredo) {

        byte[] chave = Base64.getDecoder().decode(segredo);

        if (chave.length < 32) {

            throw new IllegalStateException(
                    "A chave JWT deve possuir pelo menos 256 bits."
            );
        }

        return new SecretKeySpec(
                chave,
                "HmacSHA256"
        );
    }

    // ********************************************************
    // CODIFICADOR - GERAÇÃO E ASSINATURA DO TOKEN
    // ********************************************************

    @Bean
    public JwtEncoder jwtEncoder(SecretKey chave) {

        return NimbusJwtEncoder
                .withSecretKey(chave)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    // ********************************************************
    // DECODIFICADOR - VALIDAÇÃO DO TOKEN
    // ********************************************************

    @Bean
    public JwtDecoder jwtDecoder(SecretKey chave) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(chave)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(EMISSOR),

                        new JwtClaimValidator<List<String>>(
                                JwtClaimNames.AUD,
                                aud -> aud != null
                                        && aud.contains(AUDIENCIA)
                        ),

                        new JwtClaimValidator<Instant>(
                                JwtClaimNames.EXP,
                                Objects::nonNull
                        )
                )
        );

        return decoder;
    }
}