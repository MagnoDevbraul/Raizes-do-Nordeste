package br.com.magnodev.raizesdonordeste.seguranca.application.usecase;

import br.com.magnodev.raizesdonordeste.erros.exception.DadosInvalidosException;
import br.com.magnodev.raizesdonordeste.erros.exception.UsuarioDuplicadoException;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.CodificadorSenhaPort;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.SalvarUsuarioPort;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.UsuarioRepositoryPort;
import br.com.magnodev.raizesdonordeste.seguranca.domain.PerfilUsuario;
import br.com.magnodev.raizesdonordeste.seguranca.domain.Usuario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// ************************************************************
// TESTES UNITÁRIOS - CADASTRO SEGURO DE USUÁRIO
// ************************************************************

class CadastrarUsuarioUseCaseTest {

    private UsuarioRepositoryPort usuarioRepository;
    private SalvarUsuarioPort salvarUsuario;
    private CodificadorSenhaPort codificadorSenha;

    private CadastrarUsuarioUseCase useCase;

    // Dados exclusivamente fictícios para os testes.

    private static final String NOME = "Usuario Teste";
    private static final String EMAIL = "usuario@example.invalid";
    private static final String SENHA = "SenhaFicticia@2026";
    private static final String HASH = "HASH_FICTICIO";

    // ********************************************************
    // CONFIGURAÇÃO DOS TESTES
    // ********************************************************

    @BeforeEach
    void configurar() {

        usuarioRepository = mock(UsuarioRepositoryPort.class);
        salvarUsuario = mock(SalvarUsuarioPort.class);
        codificadorSenha = mock(CodificadorSenhaPort.class);

        useCase = new CadastrarUsuarioUseCase(
                usuarioRepository,
                salvarUsuario,
                codificadorSenha
        );
    }

    // ********************************************************
    // TESTE 01 - CADASTRO VÁLIDO
    // ********************************************************

    @Test
    void deveCadastrarUsuarioComSucesso() {

        when(usuarioRepository.buscarPorEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(codificadorSenha.codificar(SENHA))
                .thenReturn(HASH);

        when(salvarUsuario.salvar(any(Usuario.class)))
                .thenAnswer(invocation -> {

                    Usuario usuario = invocation.getArgument(0);

                    return new Usuario(
                            1L,
                            usuario.nome(),
                            usuario.email(),
                            usuario.senhaHash(),
                            usuario.perfil(),
                            usuario.unidadeId(),
                            usuario.ativo()
                    );
                });

        Usuario resultado = useCase.executar(
                NOME,
                "  USUARIO@EXAMPLE.INVALID  ",
                SENHA,
                PerfilUsuario.ADMIN_CENTRAL,
                null
        );

        assertEquals(1L, resultado.id());
        assertEquals(NOME, resultado.nome());
        assertEquals(EMAIL, resultado.email());
        assertEquals(HASH, resultado.senhaHash());
        assertNotEquals(SENHA, resultado.senhaHash());
        assertEquals(PerfilUsuario.ADMIN_CENTRAL, resultado.perfil());
        assertNull(resultado.unidadeId());
        assertTrue(resultado.ativo());

        verify(usuarioRepository).buscarPorEmail(EMAIL);
        verify(codificadorSenha).codificar(SENHA);
        verify(salvarUsuario).salvar(any(Usuario.class));
    }

    // ********************************************************
    // TESTE 02 - E-MAIL DUPLICADO
    // ********************************************************

    @Test
    void deveRejeitarEmailDuplicado() {

        Usuario existente = new Usuario(
                1L,
                NOME,
                EMAIL,
                HASH,
                PerfilUsuario.ADMIN_CENTRAL,
                null,
                true
        );

        when(usuarioRepository.buscarPorEmail(EMAIL))
                .thenReturn(Optional.of(existente));

        assertThrows(
                UsuarioDuplicadoException.class,
                () -> useCase.executar(
                        NOME,
                        EMAIL,
                        SENHA,
                        PerfilUsuario.ADMIN_CENTRAL,
                        null
                )
        );

        verifyNoInteractions(codificadorSenha, salvarUsuario);
    }

    // ********************************************************
    // TESTE 03 - E-MAIL OBRIGATÓRIO
    // ********************************************************

    @Test
    void deveRejeitarEmailNuloOuVazio() {

        assertThrows(
                DadosInvalidosException.class,
                () -> useCase.executar(
                        NOME,
                        null,
                        SENHA,
                        PerfilUsuario.ADMIN_CENTRAL,
                        null
                )
        );

        assertThrows(
                DadosInvalidosException.class,
                () -> useCase.executar(
                        NOME,
                        "   ",
                        SENHA,
                        PerfilUsuario.ADMIN_CENTRAL,
                        null
                )
        );

        verifyNoInteractions(
                usuarioRepository,
                codificadorSenha,
                salvarUsuario
        );
    }

    // ********************************************************
    // TESTE 04 - PERFIL SEM UNIDADE OBRIGATÓRIA
    // ********************************************************

    @Test
    void deveRejeitarGerenteSemUnidade() {

        when(usuarioRepository.buscarPorEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(codificadorSenha.codificar(SENHA))
                .thenReturn(HASH);

        assertThrows(
                DadosInvalidosException.class,
                () -> useCase.executar(
                        NOME,
                        EMAIL,
                        SENHA,
                        PerfilUsuario.GERENTE_UNIDADE,
                        null
                )
        );

        verifyNoInteractions(salvarUsuario);
    }

    // ********************************************************
    // TESTE 05 - SENHA INVÁLIDA
    // ********************************************************

    @Test
    void deveImpedirCadastroComSenhaInvalida() {

        when(usuarioRepository.buscarPorEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(codificadorSenha.codificar(""))
                .thenThrow(
                        new DadosInvalidosException("Senha inválida.")
                );

        assertThrows(
                DadosInvalidosException.class,
                () -> useCase.executar(
                        NOME,
                        EMAIL,
                        "",
                        PerfilUsuario.ADMIN_CENTRAL,
                        null
                )
        );

        verifyNoInteractions(salvarUsuario);
    }

    // ********************************************************
    // TESTE 06 - CONFLITO NA PERSISTÊNCIA
    // ********************************************************

    @Test
    void devePropagarConflitoDeUnicidadeNaPersistencia() {

        when(usuarioRepository.buscarPorEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(codificadorSenha.codificar(SENHA))
                .thenReturn(HASH);

        when(salvarUsuario.salvar(any(Usuario.class)))
                .thenThrow(new UsuarioDuplicadoException());

        assertThrows(
                UsuarioDuplicadoException.class,
                () -> useCase.executar(
                        NOME,
                        EMAIL,
                        SENHA,
                        PerfilUsuario.ADMIN_CENTRAL,
                        null
                )
        );

        verify(salvarUsuario).salvar(any(Usuario.class));
    }
}