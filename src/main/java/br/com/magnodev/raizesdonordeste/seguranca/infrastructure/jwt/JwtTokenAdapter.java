package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.jwt;

import br.com.magnodev.raizesdonordeste.seguranca.application.dto.TokenGerado;
import br.com.magnodev.raizesdonordeste.seguranca.application.dto.UsuarioAutenticado;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.GeradorTokenPort;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

// ************************************************************
// ADAPTADOR - GERAÇÃO DE TOKENS JWT
// ************************************************************

@Component
public class JwtTokenAdapter implements GeradorTokenPort {

    private static final long VALIDADE_MINUTOS = 15;

    private final JwtEncoder jwtEncoder;

    // ********************************************************
    // INJEÇÃO DE DEPENDÊNCIA
    // ********************************************************

    public JwtTokenAdapter(JwtEncoder jwtEncoder) {

        this.jwtEncoder = jwtEncoder;
    }

    // ********************************************************
    // GERAÇÃO DO TOKEN DE ACESSO
    // ********************************************************

    @Override
    public TokenGerado gerar(UsuarioAutenticado usuario) {

        Instant agora = Instant.now()
                .truncatedTo(ChronoUnit.SECONDS);

        Instant expiracao = agora.plus(
                VALIDADE_MINUTOS,
                ChronoUnit.MINUTES
        );

        // Define as informações do token.

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(JwtConfig.EMISSOR)
                .audience(List.of(JwtConfig.AUDIENCIA))
                .subject(usuario.id().toString())
                .issuedAt(agora)
                .expiresAt(expiracao)
                .id(UUID.randomUUID().toString())
                .claim("perfil", usuario.perfil().name());

        // Inclui a unidade quando houver vínculo.

        if (usuario.unidadeId() != null) {

            claims.claim(
                    "unidade_id",
                    usuario.unidadeId()
            );
        }

        // Define o algoritmo de assinatura.

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        // Gera e assina o token.

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(
                        header,
                        claims.build()
                )
        ).getTokenValue();

        return new TokenGerado(token, expiracao);
    }
}