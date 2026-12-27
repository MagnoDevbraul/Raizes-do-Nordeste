package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.persistence;

import br.com.magnodev.raizesdonordeste.seguranca.application.port.UsuarioRepositoryPort;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.SalvarUsuarioPort;
import br.com.magnodev.raizesdonordeste.seguranca.domain.Usuario;
import br.com.magnodev.raizesdonordeste.erros.exception.DadosInvalidosException;
import br.com.magnodev.raizesdonordeste.erros.exception.UsuarioDuplicadoException;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

// ************************************************************
// ADAPTADOR DE PERSISTÊNCIA - USUÁRIO
// ************************************************************

@Repository
public class UsuarioPersistenceAdapter
        implements UsuarioRepositoryPort,
        SalvarUsuarioPort {

    private final UsuarioJpaRepository repository;

    // ********************************************************
    // INJEÇÃO DE DEPENDÊNCIA POR CONSTRUTOR
    // ********************************************************

    public UsuarioPersistenceAdapter(
            UsuarioJpaRepository repository) {

        this.repository = repository;
    }

    // ********************************************************
    // BUSCA DE USUÁRIO POR ID
    // ********************************************************

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(Long id) {

        return repository.findById(id)
                .map(this::converterParaDominio);
    }

    // ********************************************************
    // BUSCA DE USUÁRIO POR E-MAIL
    // ********************************************************

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {

        if (email == null || email.isBlank()) {

            return Optional.empty();
        }

        String emailNormalizado = email
                .strip()
                .toLowerCase(Locale.ROOT);

        return repository.findByEmail(emailNormalizado)
                .map(this::converterParaDominio);
    }

    // ********************************************************
    // CADASTRO DE USUÁRIO
    // ********************************************************

    @Override
    @Transactional
    public Usuario salvar(Usuario usuario) {

        // Operação exclusiva para novos usuários.

        if (usuario.id() != null) {

            throw new DadosInvalidosException(
                    "A operação é exclusiva para cadastro de usuários."
            );
        }

        UsuarioJpaEntity entidade = new UsuarioJpaEntity(
                usuario.nome(),
                usuario.email(),
                usuario.senhaHash(),
                usuario.perfil(),
                usuario.unidadeId(),
                usuario.ativo()
        );

        try {

            UsuarioJpaEntity entidadeSalva =
                    repository.saveAndFlush(entidade);

            return converterParaDominio(entidadeSalva);

        } catch (DataIntegrityViolationException exception) {

            throw traduzirViolacaoIntegridade(exception);
        }
    }

    // ********************************************************
    // TRATAMENTO DAS VIOLAÇÕES DE INTEGRIDADE
    // ********************************************************

    private RuntimeException traduzirViolacaoIntegridade(
            DataIntegrityViolationException exception) {

        Throwable causa = exception;

        while (causa != null) {

            if (causa instanceof PSQLException erroPostgres) {

                ServerErrorMessage detalhes =
                        erroPostgres.getServerErrorMessage();

                if (detalhes != null) {

                    String restricao = detalhes.getConstraint();

                    String sqlState = erroPostgres.getSQLState();

                    // SQLSTATE 23505 - Violação de unicidade.

                    if ("23505".equals(sqlState)
                            && ("idx_usuario_email_normalizado".equals(restricao)
                            || "usuario_email_key".equals(restricao))) {

                        return new UsuarioDuplicadoException();
                    }

                    // SQLSTATE 23503 - Violação de chave estrangeira.

                    if ("23503".equals(sqlState)
                            && "usuario_unidade_id_fkey".equals(restricao)) {

                        return new DadosInvalidosException(
                                "A unidade informada não existe."
                        );
                    }
                }
            }

            causa = causa.getCause();
        }

        // Preserva exceções de integridade não identificadas.

        return exception;
    }

    // ********************************************************
    // CONVERSÃO DA ENTIDADE PARA O DOMÍNIO
    // ********************************************************

    private Usuario converterParaDominio(
            UsuarioJpaEntity entidade) {

        return new Usuario(
                entidade.getId(),
                entidade.getNome(),
                entidade.getEmail(),
                entidade.getSenhaHash(),
                entidade.getPerfil(),
                entidade.getUnidadeId(),
                entidade.isAtivo()
        );
    }
}