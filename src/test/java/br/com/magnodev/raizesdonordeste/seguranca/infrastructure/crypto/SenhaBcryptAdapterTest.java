package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.crypto;

import br.com.magnodev.raizesdonordeste.erros.exception.DadosInvalidosException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// ************************************************************
// TESTES DE PROTEÇÃO DE SENHAS - BCRYPT
// ************************************************************

class SenhaBcryptAdapterTest {

    private SenhaBcryptAdapter adapter;

    // Credencial fictícia utilizada exclusivamente nos testes.

    private static final String SENHA =
            "SenhaDeTeste@2026";

    // ********************************************************
    // CONFIGURAÇÃO DOS TESTES
    // ********************************************************

    @BeforeEach
    void configurar() {

        adapter = new SenhaBcryptAdapter(
                new SenhaConfig().passwordEncoder()
        );
    }

    // ********************************************************
    // TESTE 01 - GERAÇÃO E VALIDAÇÃO DO HASH
    // ********************************************************

    @Test
    void deveGerarHashEValidarSenhaCorreta() {

        String hash = adapter.codificar(SENHA);

        assertNotNull(hash);
        assertNotEquals(SENHA, hash);
        assertTrue(adapter.corresponde(SENHA, hash));
    }

    // ********************************************************
    // TESTE 02 - REJEIÇÃO DE SENHA INCORRETA
    // ********************************************************

    @Test
    void deveRejeitarSenhaIncorreta() {

        String hash = adapter.codificar(SENHA);

        assertFalse(
                adapter.corresponde("SenhaIncorreta", hash)
        );
    }

    // ********************************************************
    // TESTE 03 - HASHES DIFERENTES PARA A MESMA SENHA
    // ********************************************************

    @Test
    void deveGerarHashesDiferentesParaMesmaSenha() {

        String primeiroHash = adapter.codificar(SENHA);
        String segundoHash = adapter.codificar(SENHA);

        assertNotEquals(primeiroHash, segundoHash);

        assertTrue(
                adapter.corresponde(SENHA, primeiroHash)
        );

        assertTrue(
                adapter.corresponde(SENHA, segundoHash)
        );
    }

    // ********************************************************
    // TESTE 04 - REJEIÇÃO DE SENHAS VAZIAS OU NULAS
    // ********************************************************

    @Test
    void deveRejeitarSenhaVaziaOuNula() {

        assertThrows(
                DadosInvalidosException.class,
                () -> adapter.codificar("")
        );

        assertThrows(
                DadosInvalidosException.class,
                () -> adapter.codificar("   ")
        );

        assertThrows(
                DadosInvalidosException.class,
                () -> adapter.codificar(null)
        );
    }

    // ********************************************************
    // TESTE 05 - LIMITE DE BYTES DO BCRYPT
    // ********************************************************

    @Test
    void deveRejeitarSenhaAcimaDe72Bytes() {

        // Cada caractere "á" ocupa dois bytes em UTF-8.
        // Portanto, 37 caracteres equivalem a 74 bytes.

        String senhaExtensa = "á".repeat(37);

        assertThrows(
                DadosInvalidosException.class,
                () -> adapter.codificar(senhaExtensa)
        );
    }
}