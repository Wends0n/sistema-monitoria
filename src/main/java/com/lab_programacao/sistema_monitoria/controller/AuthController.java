package com.lab_programacao.sistema_monitoria.controller;

import com.lab_programacao.sistema_monitoria.dto.RedefinirSenhaRequest;
import com.lab_programacao.sistema_monitoria.dto.RecuperarSenhaRequest;
import com.lab_programacao.sistema_monitoria.dto.LoginRequest;
import com.lab_programacao.sistema_monitoria.dto.TokenResponse;
import com.lab_programacao.sistema_monitoria.service.RecuperacaoSenhaService;
import com.lab_programacao.sistema_monitoria.service.TokenService;
import org.springframework.web.bind.annotation.PutMapping;
import com.lab_programacao.sistema_monitoria.dto.TrocaSenhaRequest;
import com.lab_programacao.sistema_monitoria.dto.PerfilRequest;
import com.lab_programacao.sistema_monitoria.dto.PerfilResponse;
import com.lab_programacao.sistema_monitoria.dto.UsuarioRequest;
import com.lab_programacao.sistema_monitoria.dto.UsuarioResponse;
import com.lab_programacao.sistema_monitoria.security.UsuarioAutenticado;
import com.lab_programacao.sistema_monitoria.service.UsuarioService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação e perfil", description = "Cadastro, login JWT, perfil e recuperação de senha.")
public class AuthController {
    private final UsuarioService usuarios;

    private final RecuperacaoSenhaService recuperacao;
    private final AuthenticationManager autenticacao;
    private final TokenService tokens;

    public AuthController(UsuarioService usuarios, RecuperacaoSenhaService recuperacao,
                          AuthenticationManager autenticacao, TokenService tokens) {
        this.recuperacao = recuperacao;
        this.usuarios = usuarios;
        this.autenticacao = autenticacao;
        this.tokens = tokens;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sessão", description = "Valida email e senha e retorna um JWT para usar como Bearer token.")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        var autenticado = autenticacao.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.senha()));
        var usuario = (UsuarioAutenticado) autenticado.getPrincipal();
        return new TokenResponse(tokens.gerarToken(usuario), "Bearer", tokens.getDuracaoSegundos());
    }

    @PostMapping("/cadastro")
    @Operation(summary = "Cadastrar usuário", description = "Cria uma conta e retorna os dados públicos do usuário.")
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody UsuarioRequest request) {
        var usuario = usuarios.cadastrar(request.nome(), request.email(), request.senha());
        return ResponseEntity.created(URI.create("/api/usuarios/" + usuario.getId()))
                .body(UsuarioResponse.from(usuario));
    }

    @GetMapping("/me")
    @Operation(summary = "Consultar meu perfil", security = @SecurityRequirement(name = "bearerAuth"))
    public PerfilResponse me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return PerfilResponse.from(usuarios.buscarPorId(usuario.getId()));
    }

    @PutMapping("/me")
    @Operation(summary = "Editar meu perfil", description = "Atualiza nome e email mediante confirmação da senha atual.", security = @SecurityRequirement(name = "bearerAuth"))
    public PerfilResponse editar(@Valid @RequestBody PerfilRequest request,
                                  @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return PerfilResponse.from(usuarios.editarPerfil(usuario.getId(), request.nome(),
                request.email(), request.senhaAtual()));
    }

    @PutMapping("/senha")
    @Operation(summary = "Trocar senha", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> trocarSenha(@Valid @RequestBody TrocaSenhaRequest request,
                                            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuarios.trocarSenha(usuario.getId(), request.senhaAtual(), request.novaSenha());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recuperar-senha")
    @Operation(summary = "Solicitar recuperação de senha", description = "Envia instruções de recuperação quando o serviço de email está configurado.")
    public ResponseEntity<Void> recuperar(@Valid @RequestBody RecuperarSenhaRequest request) {
        if (!recuperacao.disponivel()) return ResponseEntity.status(503).build();
        recuperacao.solicitar(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/redefinir-senha")
    @Operation(summary = "Redefinir senha", description = "Redefine a senha usando o token enviado por email.")
    public ResponseEntity<Void> redefinir(@Valid @RequestBody RedefinirSenhaRequest request) {
        recuperacao.redefinir(request.token(), request.novaSenha());
        return ResponseEntity.noContent().build();
    }
}
