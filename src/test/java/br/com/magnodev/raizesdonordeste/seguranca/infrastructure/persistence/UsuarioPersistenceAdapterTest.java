package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.erros.exception.DadosInvalidosException;
import br.com.magnodev.raizesdonordeste.erros.exception.UsuarioDuplicadoException;
import br.com.magnodev.raizesdonordeste.seguranca.domain.PerfilUsuario;
import br.com.magnodev.raizesdonordeste.seguranca.domain.Usuario;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// ************************************************************
// TESTES UNITÁRIOS - ADAPTADOR DE PERSISTÊNCIA DE USUÁRIO
// ************************************************************

class UsuarioPersistenceAdapterTest {

    private UsuarioJpaRepository repository;
    private UsuarioPersistenceAdapter adapter;

    // ********************************************************
    // CONFIGURAÇÃO DOS TESTES
    // ********************************************************

    @BeforeEach
    void configurar() {

        repository = mock(UsuarioJpaRepository.class);

        adapter = new UsuarioPersistenceAdapter(repository);
    }

    // ********************************************************
    // CRIAÇÃO DE USUÁRIO FICTÍCIO
    // ********************************************************

    private Usuario criarUsuario() {

        return new Usuario(
                null,
                "Usuario Teste",
                "usuario@example.invalid",
                "HASH_FICTICIO",
                PerfilUsuario.ADMIN_CENTRAL,
                null,
                true
        );
    }

    // ********************************************************
    // SIMULAÇÃO DE VIOLAÇÃO DO POSTGRESQL
    // ********************************************************

    private DataIntegrityViolationException criarViolacao(
            String sqlState,
            String restricao) {

        PSQLException erroPostgres =
                mock(PSQLException.class);

        ServerErrorMessage detalhes =
                mock(ServerErrorMessage.class);

        when(erroPostgres.getSQLState())
                .thenReturn(sqlState);

        when(erroPostgres.getServerErrorMessage())
                .thenReturn(detalhes);

        when(detalhes.getConstraint())
                .thenReturn(restricao);

        return new DataIntegrityViolationException(
                "Violação de integridade simulada.",
                erroPostgres
        );
    }

    // ********************************************************
    // TESTE 01 - E-MAIL NORMALIZADO DUPLICADO
    // ********************************************************

    @Test
    void deveTratarDuplicidadeEmailNormalizado() {

        DataIntegrityViolationException violacao =
                criarViolacao(
                        "23505",
                        "idx_usuario_email_normalizado"
                );

        when(repository.saveAndFlush(any(UsuarioJpaEntity.class)))
                .thenThrow(violacao);
    }

    // ********************************************************
    // TESTE 02 - RESTRIÇÃO ORIGINAL DE UNICIDADE
    // ********************************************************

    @Test
    void deveTratarDuplicidadeEmailOriginal() {

        DataIntegrityViolationException violacao =
                criarViolacao(
                        "23505",
                        "usuario_email_key"
                );

        when(repository.saveAndFlush(any(UsuarioJpaEntity.class)))
                .thenThrow(violacao);
    }

    // ********************************************************
    // TESTE 03 - UNIDADE INEXISTENTE
    // ********************************************************

    @Test
    void deveRejeitarUnidadeInexistente() {

        Usuario usuario = new Usuario(
                null,
                "Gerente Teste",
                "gerente@example.invalid",
                "HASH_FICTICIO",
                PerfilUsuario.GERENTE_UNIDADE,
                999999L,
                true
        );

        DataIntegrityViolationException violacao =
                criarViolacao(
                        "23503",
                        "usuario_unidade_id_fkey"
                );

        when(repository.saveAndFlush(any(UsuarioJpaEntity.class)))
                .thenThrow(violacao);

        DadosInvalidosException exception = assertThrows(
                DadosInvalidosException.class,
                () -> adapter.salvar(usuario)
        );

        assertEquals(
                "A unidade informada não existe.",
                exception.getMessage()
        );
    }

    // ********************************************************
    // TESTE 04 - VIOLAÇÃO DE INTEGRIDADE NÃO IDENTIFICADA
    // ********************************************************

    @Test
    void devePreservarExcecaoNaoIdentificada() {

        DataIntegrityViolationException violacao =
                criarViolacao(
                        "23505",
                        "outra_restricao"
                );

        when(repository.saveAndFlush(any(UsuarioJpaEntity.class)))
                .thenThrow(violacao);

        DataIntegrityViolationException resultado =
                assertThrows(
                        DataIntegrityViolationException.class,
                        () -> adapter.salvar(criarUsuario())
                );

        assertSame(violacao, resultado);
    }
}