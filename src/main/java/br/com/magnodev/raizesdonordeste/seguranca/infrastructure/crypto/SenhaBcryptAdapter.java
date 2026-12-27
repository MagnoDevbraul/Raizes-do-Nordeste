package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.crypto;

import br.com.magnodev.raizesdonordeste.seguranca.application.port.CodificadorSenhaPort;

import br.com.magnodev.raizesdonordeste.erros.exception.DadosInvalidosException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

// ************************************************************
// ADAPTADOR DE PROTEÇÃO DE SENHAS - BCRYPT
// ************************************************************

@Component
public class SenhaBcryptAdapter
        implements CodificadorSenhaPort {

    private static final int LIMITE_BYTES = 72;

    private final PasswordEncoder passwordEncoder;

    // ********************************************************
    // INJEÇÃO DE DEPENDÊNCIA POR CONSTRUTOR
    // ********************************************************

    public SenhaBcryptAdapter(
            PasswordEncoder passwordEncoder) {

        this.passwordEncoder = passwordEncoder;
    }

    // ********************************************************
    // GERAÇÃO DO HASH DA SENHA
    // ********************************************************

    @Override
    public String codificar(String senha) {

        if (!senhaValida(senha)) {

            throw new DadosInvalidosException(
                    "A senha é obrigatória e deve possuir "
                            + "no máximo 72 bytes."
            );
        }

        return passwordEncoder.encode(senha);
    }

    // ********************************************************
    // VERIFICAÇÃO DA SENHA INFORMADA
    // ********************************************************

    @Override
    public boolean corresponde(
            String senha,
            String senhaHash) {

        if (!senhaValida(senha)
                || senhaHash == null
                || senhaHash.isBlank()) {

            return false;
        }

        return passwordEncoder.matches(
                senha,
                senhaHash
        );
    }

    // ********************************************************
    // VALIDAÇÃO DO LIMITE DE ENTRADA DO BCRYPT
    // ********************************************************

    private boolean senhaValida(String senha) {

        return senha != null
                && !senha.isBlank()
                && senha.indexOf('\0') < 0
                && senha.getBytes(
                StandardCharsets.UTF_8
        ).length <= LIMITE_BYTES;
    }
}