package br.com.magnodev.raizesdonordeste.seguranca;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

// ************************************************************
// CONFIGURAÇÃO DE SEGURANÇA - AMBIENTE LOCAL
// ************************************************************

@Configuration
@Profile("local")
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Identifica as rotas de login e de escrita no catálogo.
        var rotas = PathPatternRequestMatcher.withDefaults();
        var login = rotas.matcher(HttpMethod.POST, "/api/auth/login");
        var cadastroProduto = rotas.matcher(HttpMethod.POST, "/api/produtos");
        var atualizacaoProduto = rotas.matcher(HttpMethod.PUT, "/api/produtos/{id}");
        var criarPedidoBalcao = rotas.matcher(HttpMethod.POST, "/api/pedidos/balcao");

        // A autenticação da API usa o token Bearer em cada requisição.
        http.sessionManagement(sessao -> sessao
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

        // Aplica a exceção de CSRF somente às rotas listadas.
        http.csrf(csrf -> csrf.ignoringRequestMatchers(
                login,
                cadastroProduto,
                atualizacaoProduto,
                criarPedidoBalcao
        ));

        // Converte o campo "perfil" do JWT em uma autoridade como ROLE_ADMIN_CENTRAL.
        var conversorPerfis = new JwtGrantedAuthoritiesConverter();
        conversorPerfis.setAuthoritiesClaimName("perfil");
        conversorPerfis.setAuthorityPrefix("ROLE_");

        var conversorJwt = new JwtAuthenticationConverter();
        conversorJwt.setJwtGrantedAuthoritiesConverter(conversorPerfis);

        // Usa o JwtDecoder do JwtConfig para validar o token recebido.
        http.oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(conversorJwt))
        );

        // Retorna 401 quando uma rota protegida exige autenticação.
        http.exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
        );

        // ************************************************************
        // PERMISSÕES DE ACESSO
        // ************************************************************

        http.authorizeHttpRequests(auth -> auth
                // Permite o processamento interno de erros.
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // Permite que o usuário envie as credenciais para obter o token.
                .requestMatchers(login).permitAll()

                // Libera a documentação Swagger e OpenAPI.
                .requestMatchers(
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**"
                ).permitAll()

                // Libera a verificação de saúde da aplicação.
                .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()

                // Libera a listagem e a consulta de produtos por ID.
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/produtos",
                        "/api/produtos/{id}"
                ).permitAll()

                // Restringe o cadastro e a atualização à administração central.
                .requestMatchers(cadastroProduto, atualizacaoProduto)
                .hasRole("ADMIN_CENTRAL")

                // Permite criar pedidos de balcão com o perfil de atendente.
                .requestMatchers(criarPedidoBalcao).hasRole("ATENDENTE")
                .requestMatchers(HttpMethod.GET, "/api/pedidos/{id}").hasRole("ATENDENTE")

                // Bloqueia as demais requisições.
                .anyRequest().denyAll()


        );

        return http.build();

    }
}