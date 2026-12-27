package br.com.magnodev.raizesdonordeste.seguranca.application.usecase;

import br.com.magnodev.raizesdonordeste.erros.exception.DadosInvalidosException;
import br.com.magnodev.raizesdonordeste.erros.exception.UsuarioDuplicadoException;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.CodificadorSenhaPort;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.SalvarUsuarioPort;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.UsuarioRepositoryPort;
import br.com.magnodev.raizesdonordeste.seguranca.domain.PerfilUsuario;
import br.com.magnodev.raizesdonordeste.seguranca.domain.Usuario;

import org.springframework.stereotype.Service;

import java.util.Locale;

// ************************************************************
// CASO DE USO - CADASTRO SEGURO DE USUÁRIO
// ************************************************************

@Service
public class CadastrarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final SalvarUsuarioPort salvarUsuario;
    private final CodificadorSenhaPort codificadorSenha;

    // ********************************************************
    // INJEÇÃO DE DEPENDÊNCIAS
    // ********************************************************

    public CadastrarUsuarioUseCase(
            UsuarioRepositoryPort usuarioRepository,
            SalvarUsuarioPort salvarUsuario,
            CodificadorSenhaPort codificadorSenha) {

        this.usuarioRepository = usuarioRepository;
        this.salvarUsuario = salvarUsuario;
        this.codificadorSenha = codificadorSenha;
    }

    // ********************************************************
    // EXECUÇÃO DO CADASTRO
    // ********************************************************

    public Usuario executar(
            String nome,
            String email,
            String senha,
            PerfilUsuario perfil,
            Long unidadeId) {

        // Verifica o preenchimento do e-mail.

        if (email == null || email.isBlank()) {

            throw new DadosInvalidosException(
                    "O e-mail do usuário é obrigatório."
            );
        }

        // Normaliza o endereço de e-mail.

        String emailNormalizado = email
                .strip()
                .toLowerCase(Locale.ROOT);

        // Verifica a existência de usuário com o mesmo e-mail.

        if (usuarioRepository
                .buscarPorEmail(emailNormalizado)
                .isPresent()) {

            throw new UsuarioDuplicadoException();
        }

        // Protege a senha utilizando o codificador BCrypt.

        String senhaHash = codificadorSenha.codificar(senha);

        // Cria o usuário e aplica as validações do domínio.

        Usuario usuario = new Usuario(
                null,
                nome,
                emailNormalizado,
                senhaHash,
                perfil,
                unidadeId,
                true
        );

        // Persiste o usuário no banco de dados.

        return salvarUsuario.salvar(usuario);
    }
}