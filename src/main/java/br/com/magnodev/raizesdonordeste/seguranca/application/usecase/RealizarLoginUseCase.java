package br.com.magnodev.raizesdonordeste.seguranca.application.usecase;

import br.com.magnodev.raizesdonordeste.seguranca.application.dto.TokenGerado;
import br.com.magnodev.raizesdonordeste.seguranca.application.dto.UsuarioAutenticado;
import br.com.magnodev.raizesdonordeste.seguranca.application.port.GeradorTokenPort;

import org.springframework.stereotype.Service;

// ************************************************************
// CASO DE USO - LOGIN DE USUÁRIO
// ************************************************************

@Service
public class RealizarLoginUseCase {

    private final AutenticarUsuarioUseCase autenticarUsuario;

    private final GeradorTokenPort geradorToken;

    // ********************************************************
    // INJEÇÃO DE DEPENDÊNCIAS POR CONSTRUTOR
    // ********************************************************

    public RealizarLoginUseCase(
            AutenticarUsuarioUseCase autenticarUsuario,
            GeradorTokenPort geradorToken) {

        this.autenticarUsuario = autenticarUsuario;
        this.geradorToken = geradorToken;
    }

    // ********************************************************
    // AUTENTICAÇÃO E GERAÇÃO DO TOKEN JWT
    // ********************************************************

    public TokenGerado executar(
            String email,
            String senha) {

        // Valida as credenciais do usuário.

        UsuarioAutenticado usuario =
                autenticarUsuario.executar(email, senha);

        // Gera o token somente após a autenticação.

        return geradorToken.gerar(usuario);
    }
}