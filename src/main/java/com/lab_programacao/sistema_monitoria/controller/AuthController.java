package com.lab_programacao.sistema_monitoria.controller;

import com.lab_programacao.sistema_monitoria.dto.RedefinirSenhaRequest;
import com.lab_programacao.sistema_monitoria.dto.RecuperarSenhaRequest;
import com.lab_programacao.sistema_monitoria.service.RecuperacaoSenhaService;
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
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UsuarioService usuarios;

    private final RecuperacaoSenhaService recuperacao;

    public AuthController(UsuarioService usuarios, RecuperacaoSenhaService recuperacao) {
        this.recuperacao = recuperacao;
        this.usuarios = usuarios;
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken token) {
        return new CsrfResponse(token.getHeaderName(), token.getParameterName(), token.getToken());
    }

    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody UsuarioRequest request) {
        var usuario = usuarios.cadastrar(request.nome(), request.email(), request.senha());
        return ResponseEntity.created(URI.create("/api/usuarios/" + usuario.getId()))
                .body(UsuarioResponse.from(usuario));
    }

    @GetMapping("/me")
    public PerfilResponse me(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return PerfilResponse.from(usuarios.buscarPorId(usuario.getId()));
    }

    public record CsrfResponse(String headerName, String parameterName, String token) {}

    @PutMapping("/me")
    public PerfilResponse editar(@Valid @RequestBody PerfilRequest request,
                                  @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return PerfilResponse.from(usuarios.editarPerfil(usuario.getId(), request.nome(),
                request.email(), request.senhaAtual()));
    }

    @PutMapping("/senha")
    public ResponseEntity<Void> trocarSenha(@Valid @RequestBody TrocaSenhaRequest request,
                                            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuarios.trocarSenha(usuario.getId(), request.senhaAtual(), request.novaSenha());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recuperar-senha")
    public ResponseEntity<Void> recuperar(@Valid @RequestBody RecuperarSenhaRequest request) {
        if (!recuperacao.disponivel()) return ResponseEntity.status(503).build();
        recuperacao.solicitar(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/redefinir-senha")
    public ResponseEntity<Void> redefinir(@Valid @RequestBody RedefinirSenhaRequest request) {
        recuperacao.redefinir(request.token(), request.novaSenha());
        return ResponseEntity.noContent().build();
    }
}
