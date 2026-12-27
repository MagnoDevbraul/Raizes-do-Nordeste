package br.com.magnodev.raizesdonordeste.seguranca.application.usecase;

import br.com.magnodev.raizesdonordeste.erros.exception.CredenciaisInvalidasException;
import br.com.magnodev.raizesdonordeste.seguranca.application.dto.UsuarioAutenticado;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.CodificadorSenhaPort;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.UsuarioRepositoryPort;
import br.com.magnodev.raizesdonordeste.seguranca.domain.Usuario;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

// ************************************************************
// CASO DE USO - AUTENTICAÇÃO DE USUÁRIO
// ************************************************************

@Service
public class AutenticarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final CodificadorSenhaPort codificadorSenha;

    private final String hashFicticio;

    // ********************************************************
    // INJEÇÃO DE DEPENDÊNCIAS
    // ********************************************************

    public AutenticarUsuarioUseCase(
            UsuarioRepositoryPort usuarioRepository,
            CodificadorSenhaPort codificadorSenha) {

        this.usuarioRepository = usuarioRepository;
        this.codificadorSenha = codificadorSenha;

        // Hash auxiliar gerado uma única vez na inicialização.

        this.hashFicticio = codificadorSenha.codificar(
                UUID.randomUUID().toString()
        );
    }

    // ********************************************************
    // EXECUÇÃO DA AUTENTICAÇÃO
    // ********************************************************

    public UsuarioAutenticado executar(
            String email,
            String senha) {

        // Validação inicial das credenciais.

        if (email == null || email.isBlank()
                || senha == null || senha.isBlank()) {

            throw new CredenciaisInvalidasException();
        }

        // Normalização do e-mail.

        String emailNormalizado = email
                .strip()
                .toLowerCase(Locale.ROOT);

        if (emailNormalizado.length() > 254) {

            throw new CredenciaisInvalidasException();
        }

        // Busca do usuário.

        Optional<Usuario> encontrado =
                usuarioRepository.buscarPorEmail(emailNormalizado);

        // Utiliza um hash fictício quando o usuário não existe,
        // reduzindo diferenças no tempo de processamento.

        String hash = encontrado
                .map(Usuario::senhaHash)
                .orElse(hashFicticio);

        boolean senhaCorreta = codificadorSenha.corresponde(
                senha,
                hash
        );

        // Rejeita usuário inexistente.

        Usuario usuario = encontrado.orElseThrow(
                CredenciaisInvalidasException::new
        );

        // Rejeita senha incorreta ou usuário inativo.

        if (!senhaCorreta || !usuario.ativo()) {

            throw new CredenciaisInvalidasException();
        }

        // Retorna somente os dados necessários à autenticação.

        return new UsuarioAutenticado(
                usuario.id(),
                usuario.perfil(),
                usuario.unidadeId()
        );
    }
}