package com.lab_programacao.sistema_monitoria.security;

import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import com.lab_programacao.sistema_monitoria.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableAsync
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }

    @Bean
    DaoAuthenticationProvider authenticationProvider(UsuarioDetailsService details, PasswordEncoder encoder) {
        var provider = new DaoAuthenticationProvider(details);
        provider.setPasswordEncoder(encoder);
        return provider;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, DaoAuthenticationProvider provider,
                                             UsuarioRepository usuarios) throws Exception {
        http.authenticationProvider(provider)
            .addFilterBefore((request, response, chain) -> {
                var auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado principal
                        && !usuarios.existsByIdAndVersaoCredencial(principal.getId(), principal.getVersaoCredencial())) {
                    SecurityContextHolder.clearContext();
                    var session = ((jakarta.servlet.http.HttpServletRequest) request).getSession(false);
                    if (session != null) session.invalidate();
                    erro((HttpServletResponse) response, 401, "Credenciais alteradas. Entre novamente");
                    return;
                }
                chain.doFilter(request, response);
            }, AuthorizationFilter.class)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/cadastro", "/api/auth/login",
                        "/api/auth/recuperar-senha", "/api/auth/redefinir-senha").permitAll()
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated())
            // CSRF permanece habilitado, inclusive no login, cadastro e logout.
            .requestCache(cache -> cache.disable())
            .formLogin(login -> login
                .loginPage("/api/auth/login")
                .loginProcessingUrl("/api/auth/login")
                .usernameParameter("email")
                .passwordParameter("senha")
                .successHandler((request, response, auth) -> response.setStatus(204))
                .failureHandler((request, response, error) -> erro(response, 401, "Credenciais inválidas")))
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, auth) -> response.setStatus(204)))
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((request, response, error) -> erro(response, 401, "Autenticação necessária"))
                .accessDeniedHandler((request, response, error) -> erro(response, 403, "Acesso negado ou token CSRF inválido")));
        return http.build();
    }

    private static void erro(HttpServletResponse response, int status, String mensagem) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"mensagem\":\"" + mensagem + "\"}");
    }
}
