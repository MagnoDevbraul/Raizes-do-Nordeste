package br.com.magnodev.raizesdonordeste.seguranca.infrastructure.http;

import br.com.magnodev.raizesdonordeste.seguranca.application.dto.TokenGerado;
import br.com.magnodev.raizesdonordeste.seguranca.application.usecase.RealizarLoginUseCase;

import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// ************************************************************
// CONTROLADOR REST - AUTENTICAÇÃO DE USUÁRIOS
// ************************************************************

@RestController
@RequestMapping("/api/auth")
public class AutenticacaoController {

    private final RealizarLoginUseCase realizarLogin;

    // ********************************************************
    // INJEÇÃO DE DEPENDÊNCIA POR CONSTRUTOR
    // ********************************************************

    public AutenticacaoController(
            RealizarLoginUseCase realizarLogin) {

        this.realizarLogin = realizarLogin;
    }

    // ********************************************************
    // ENDPOINT DE AUTENTICAÇÃO
    // ********************************************************

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        TokenGerado resultado = realizarLogin.executar(
                request.email(),
                request.senha()
        );

        LoginResponse response = new LoginResponse(
                resultado.token(),
                "Bearer",
                resultado.expiraEm()
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header("Pragma", "no-cache")
                .body(response);
    }
}