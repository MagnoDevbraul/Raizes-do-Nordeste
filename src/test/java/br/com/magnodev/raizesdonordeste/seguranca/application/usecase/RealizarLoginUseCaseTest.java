package br.com.magnodev.raizesdonordeste.seguranca.application.usecase;

import br.com.magnodev.raizesdonordeste.seguranca.application.dto.TokenGerado;
import br.com.magnodev.raizesdonordeste.seguranca.application.dto.UsuarioAutenticado;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.GeradorTokenPort;
import br.com.magnodev.raizesdonordeste.seguranca.domain.PerfilUsuario;
import br.com.magnodev.raizesdonordeste.erros.exception.CredenciaisInvalidasException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.InOrder;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// ************************************************************
// TESTES DO CASO DE USO - LOGIN DE USUÁRIO
// ************************************************************

class RealizarLoginUseCaseTest {

    private AutenticarUsuarioUseCase autenticarUsuario;

    private GeradorTokenPort geradorToken;

    private RealizarLoginUseCase useCase;

    // Credenciais fictícias para os testes.

    private static final String EMAIL =
            "usuario@example.invalid";

    private static final String SENHA =
            "SenhaDeTeste@2026";

    // ********************************************************
    // CONFIGURAÇÃO DOS TESTES
    // ********************************************************

    @BeforeEach
    void configurar() {

        autenticarUsuario =
                mock(AutenticarUsuarioUseCase.class);

        geradorToken =
                mock(GeradorTokenPort.class);

        useCase = new RealizarLoginUseCase(
                autenticarUsuario,
                geradorToken
        );
    }

    // ********************************************************
    // TESTE 01 - LOGIN COM CREDENCIAIS VÁLIDAS
    // ********************************************************

    @Test
    void deveRealizarLoginEGerarToken() {

        UsuarioAutenticado usuario = new UsuarioAutenticado(
                1L,
                PerfilUsuario.ADMIN_CENTRAL,
                null
        );

        TokenGerado token = new TokenGerado(
                "token-ficticio",
                Instant.now().plusSeconds(900)
        );

        when(autenticarUsuario.executar(EMAIL, SENHA))
                .thenReturn(usuario);

        when(geradorToken.gerar(usuario))
                .thenReturn(token);

        TokenGerado resultado =
                useCase.executar(EMAIL, SENHA);

        assertEquals(token, resultado);

        // Confirma a ordem correta das operações.

        InOrder ordem = inOrder(
                autenticarUsuario,
                geradorToken
        );

        ordem.verify(autenticarUsuario)
                .executar(EMAIL, SENHA);

        ordem.verify(geradorToken)
                .gerar(usuario);

        ordem.verifyNoMoreInteractions();
    }

    // ********************************************************
    // TESTE 02 - LOGIN COM CREDENCIAIS INVÁLIDAS
    // ********************************************************

    @Test
    void deveImpedirGeracaoDeTokenComCredenciaisInvalidas() {

        when(autenticarUsuario.executar(EMAIL, SENHA))
                .thenThrow(new CredenciaisInvalidasException());

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(EMAIL, SENHA)
        );

        // Confirma que nenhum token foi solicitado.

        verifyNoInteractions(geradorToken);
    }
}