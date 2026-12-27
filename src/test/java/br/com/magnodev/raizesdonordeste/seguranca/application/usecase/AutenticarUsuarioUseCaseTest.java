package br.com.magnodev.raizesdonordeste.seguranca.application.usecase;

import br.com.magnodev.raizesdonordeste.erros.exception.CredenciaisInvalidasException;
import br.com.magnodev.raizesdonordeste.seguranca.application.dto.UsuarioAutenticado;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.CodificadorSenhaPort;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.UsuarioRepositoryPort;
import br.com.magnodev.raizesdonordeste.seguranca.domain.PerfilUsuario;
import br.com.magnodev.raizesdonordeste.seguranca.domain.Usuario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// ************************************************************
// TESTES UNITÁRIOS - AUTENTICAÇÃO DE USUÁRIOS
// ************************************************************

class AutenticarUsuarioUseCaseTest {

    private UsuarioRepositoryPort repository;
    private CodificadorSenhaPort codificadorSenha;

    private AutenticarUsuarioUseCase useCase;

    private static final String EMAIL = "usuario@example.invalid";
    private static final String SENHA = "SenhaFicticia@2026";
    private static final String HASH = "HASH_TESTE";
    private static final String HASH_FICTICIO = "HASH_AUXILIAR";

    // ********************************************************
    // CONFIGURAÇÃO DOS TESTES
    // ********************************************************

    @BeforeEach
    void configurar() {

        repository = mock(UsuarioRepositoryPort.class);
        codificadorSenha = mock(CodificadorSenhaPort.class);

        // Configura a geração do hash auxiliar antes
        // da criação do caso de uso.

        when(codificadorSenha.codificar(anyString()))
                .thenReturn(HASH_FICTICIO);

        useCase = new AutenticarUsuarioUseCase(
                repository,
                codificadorSenha
        );
    }

    private Usuario criarUsuario(boolean ativo) {

        return new Usuario(
                1L,
                "Usuario Teste",
                EMAIL,
                HASH,
                PerfilUsuario.ADMIN_CENTRAL,
                null,
                ativo
        );
    }

    // ********************************************************
    // TESTE 01 - AUTENTICAÇÃO VÁLIDA
    // ********************************************************

    @Test
    void deveAutenticarUsuarioComSucesso() {

        when(repository.buscarPorEmail(EMAIL))
                .thenReturn(Optional.of(criarUsuario(true)));

        when(codificadorSenha.corresponde(SENHA, HASH))
                .thenReturn(true);

        UsuarioAutenticado resultado = useCase.executar(
                "  USUARIO@EXAMPLE.INVALID  ",
                SENHA
        );

        assertEquals(1L, resultado.id());
        assertEquals(
                PerfilUsuario.ADMIN_CENTRAL,
                resultado.perfil()
        );
        assertNull(resultado.unidadeId());

        verify(repository).buscarPorEmail(EMAIL);

        verify(codificadorSenha).corresponde(SENHA, HASH);
    }

    // ********************************************************
    // TESTE 02 - SENHA INCORRETA
    // ********************************************************

    @Test
    void deveRejeitarSenhaIncorreta() {

        when(repository.buscarPorEmail(EMAIL))
                .thenReturn(Optional.of(criarUsuario(true)));

        when(codificadorSenha.corresponde(SENHA, HASH))
                .thenReturn(false);

        CredenciaisInvalidasException exception = assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(EMAIL, SENHA)
        );

        assertEquals(
                "Credenciais inválidas.",
                exception.getMessage()
        );
    }

    // ********************************************************
    // TESTE 03 - USUÁRIO INEXISTENTE
    // ********************************************************

    @Test
    void deveRejeitarUsuarioInexistente() {

        when(repository.buscarPorEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(codificadorSenha.corresponde(SENHA, HASH_FICTICIO))
                .thenReturn(false);

        CredenciaisInvalidasException exception = assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(EMAIL, SENHA)
        );

        assertEquals(
                "Credenciais inválidas.",
                exception.getMessage()
        );

        // Confirma a utilização do hash auxiliar.

        verify(codificadorSenha)
                .corresponde(SENHA, HASH_FICTICIO);
    }

    // ********************************************************
    // TESTE 04 - USUÁRIO INATIVO
    // ********************************************************

    @Test
    void deveRejeitarUsuarioInativo() {

        when(repository.buscarPorEmail(EMAIL))
                .thenReturn(Optional.of(criarUsuario(false)));

        when(codificadorSenha.corresponde(SENHA, HASH))
                .thenReturn(true);

        CredenciaisInvalidasException exception = assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(EMAIL, SENHA)
        );

        assertEquals(
                "Credenciais inválidas.",
                exception.getMessage()
        );

        verify(codificadorSenha).corresponde(SENHA, HASH);
    }

    // ********************************************************
    // TESTE 05 - CREDENCIAIS NULAS OU VAZIAS
    // ********************************************************

    @Test
    void deveRejeitarCredenciaisNulasOuVazias() {

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(null, SENHA)
        );

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar("", SENHA)
        );

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(EMAIL, null)
        );

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(EMAIL, "   ")
        );

        verifyNoInteractions(repository);
    }

    // ********************************************************
    // TESTE 06 - E-MAIL ACIMA DO LIMITE
    // ********************************************************

    @Test
    void deveRejeitarEmailAcimaDoLimite() {

        String emailExtenso =
                "a".repeat(255) + "@example.invalid";

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(emailExtenso, SENHA)
        );

        verifyNoInteractions(repository);
    }
}