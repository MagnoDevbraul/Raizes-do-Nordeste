package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.jwt;

import br.com.magnodev.raizesdonordeste.seguranca.application.dto.TokenGerado;
import br.com.magnodev.raizesdonordeste.seguranca.application.dto.UsuarioAutenticado;
import br.com.magnodev.raizesdonordeste.seguranca.domain.PerfilUsuario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// ************************************************************
// TESTES DE GERAÇÃO E VALIDAÇÃO DE TOKENS JWT
// ************************************************************

class JwtTokenAdapterTest {

    private JwtTokenAdapter adapter;

    private JwtEncoder encoder;

    private JwtDecoder decoder;

    private JwtConfig config;

    // ********************************************************
    // CONFIGURAÇÃO DOS TESTES
    // ********************************************************

    @BeforeEach
    void configurar() {

        config = new JwtConfig();

        SecretKey chave = gerarChaveDeTeste();

        encoder = config.jwtEncoder(chave);

        decoder = config.jwtDecoder(chave);

        adapter = new JwtTokenAdapter(encoder);
    }

    // ********************************************************
    // TESTE 01 - GERAÇÃO E VALIDAÇÃO DO TOKEN
    // ********************************************************

    @Test
    void deveGerarEValidarToken() {

        UsuarioAutenticado usuario = new UsuarioAutenticado(
                1L,
                PerfilUsuario.ADMIN_CENTRAL,
                null
        );

        TokenGerado resultado = adapter.gerar(usuario);

        assertNotNull(resultado.token());

        Jwt jwt = decoder.decode(resultado.token());

        assertEquals("1", jwt.getSubject());

        assertEquals(
                "ADMIN_CENTRAL",
                jwt.getClaimAsString("perfil")
        );

        assertEquals(
                JwtConfig.EMISSOR,
                jwt.getIssuer().toString()
        );

        assertTrue(
                jwt.getAudience().contains(JwtConfig.AUDIENCIA)
        );

        assertNotNull(jwt.getId());

        assertEquals(
                resultado.expiraEm(),
                jwt.getExpiresAt()
        );

        assertEquals(
                Duration.ofMinutes(15),
                Duration.between(
                        jwt.getIssuedAt(),
                        jwt.getExpiresAt()
                )
        );

        // O administrador central não exige unidade.

        assertFalse(
                jwt.getClaims().containsKey("unidade_id")
        );

        // O token não deve transportar dados sensíveis.

        assertFalse(jwt.getClaims().containsKey("nome"));
        assertFalse(jwt.getClaims().containsKey("email"));
        assertFalse(jwt.getClaims().containsKey("senha"));
        assertFalse(jwt.getClaims().containsKey("senha_hash"));
        assertFalse(jwt.getClaims().containsKey("senhaHash"));
    }

    // ********************************************************
    // TESTE 02 - VÍNCULO COM UNIDADE
    // ********************************************************

    @Test
    void deveIncluirUnidadeVinculada() {

        UsuarioAutenticado usuario = new UsuarioAutenticado(
                2L,
                PerfilUsuario.GERENTE_UNIDADE,
                10L
        );

        TokenGerado resultado = adapter.gerar(usuario);

        Jwt jwt = decoder.decode(resultado.token());

        assertEquals(
                "GERENTE_UNIDADE",
                jwt.getClaimAsString("perfil")
        );

        Number unidadeId = jwt.getClaim("unidade_id");

        assertNotNull(unidadeId);

        assertEquals(10L, unidadeId.longValue());
    }

    // ********************************************************
    // TESTE 03 - REJEIÇÃO DE TOKEN ADULTERADO
    // ********************************************************

    @Test
    void deveRejeitarTokenAdulterado() {

        String token = gerarTokenValido();

        String[] partes = token.split("\\.");

        String assinatura = partes[2];

        // Altera o primeiro caractere da assinatura.

        char novoCaractere =
                assinatura.charAt(0) == 'A' ? 'B' : 'A';

        String tokenAdulterado =
                partes[0] + "." +
                        partes[1] + "." +
                        novoCaractere +
                        assinatura.substring(1);

        assertThrows(
                JwtException.class,
                () -> decoder.decode(tokenAdulterado)
        );
    }

    // ********************************************************
    // TESTE 04 - REJEIÇÃO DE TOKEN EXPIRADO
    // ********************************************************

    @Test
    void deveRejeitarTokenExpirado() {

        String token = gerarTokenPersonalizado(
                JwtConfig.EMISSOR,
                JwtConfig.AUDIENCIA,
                Instant.now().minus(5, ChronoUnit.MINUTES)
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    // ********************************************************
    // TESTE 05 - REJEIÇÃO DE EMISSOR INCORRETO
    // ********************************************************

    @Test
    void deveRejeitarEmissorIncorreto() {

        String token = gerarTokenPersonalizado(
                "https://emissor-invalido.local",
                JwtConfig.AUDIENCIA,
                Instant.now().plus(15, ChronoUnit.MINUTES)
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    // ********************************************************
    // TESTE 06 - REJEIÇÃO DE DESTINATÁRIO INCORRETO
    // ********************************************************

    @Test
    void deveRejeitarDestinatarioIncorreto() {

        String token = gerarTokenPersonalizado(
                JwtConfig.EMISSOR,
                "outra-api",
                Instant.now().plus(15, ChronoUnit.MINUTES)
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token)
        );
    }

    // ********************************************************
    // TESTE 07 - REJEIÇÃO DE ASSINATURA COM OUTRA CHAVE
    // ********************************************************

    @Test
    void deveRejeitarAssinaturaComOutraChave() {

        String token = gerarTokenValido();

        SecretKey outraChave = gerarChaveDeTeste();

        JwtDecoder outroDecoder =
                config.jwtDecoder(outraChave);

        assertThrows(
                JwtException.class,
                () -> outroDecoder.decode(token)
        );
    }

    // ********************************************************
    // MÉTODOS AUXILIARES DOS TESTES
    // ********************************************************

    private SecretKey gerarChaveDeTeste() {

        byte[] bytes = new byte[32];

        new SecureRandom().nextBytes(bytes);

        String segredo =
                Base64.getEncoder().encodeToString(bytes);

        return config.jwtSecretKey(segredo);
    }

    private String gerarTokenValido() {

        UsuarioAutenticado usuario = new UsuarioAutenticado(
                1L,
                PerfilUsuario.ADMIN_CENTRAL,
                null
        );

        return adapter.gerar(usuario).token();
    }

    private String gerarTokenPersonalizado(
            String emissor,
            String destinatario,
            Instant expiracao) {

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emissor)
                .audience(List.of(destinatario))
                .subject("1")
                .issuedAt(
                        expiracao.minus(15, ChronoUnit.MINUTES)
                )
                .expiresAt(expiracao)
                .claim("perfil", "ADMIN_CENTRAL")
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}