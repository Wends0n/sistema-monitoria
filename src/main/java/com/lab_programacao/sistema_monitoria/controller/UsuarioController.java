package com.lab_programacao.sistema_monitoria.controller;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.lab_programacao.sistema_monitoria.security.UsuarioAutenticado;
import com.lab_programacao.sistema_monitoria.dto.UsuarioBuscaResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.lab_programacao.sistema_monitoria.dto.UsuarioResponse;
import com.lab_programacao.sistema_monitoria.service.UsuarioService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuários", description = "Consulta de usuários e habilitação de professores.")
public class UsuarioController {
    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuários", security = @SecurityRequirement(name = "bearerAuth"))
    public List<UsuarioResponse> listar() {
        return usuarios.listar().stream().map(UsuarioResponse::from).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    @Operation(summary = "Consultar usuário", security = @SecurityRequirement(name = "bearerAuth"))
    public UsuarioResponse buscar(@PathVariable Long id) {
        return UsuarioResponse.from(usuarios.buscarPorId(id));
    }

    @PutMapping("/{id}/habilitacao-professor")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Habilitar professor", security = @SecurityRequirement(name = "bearerAuth"))
    public UsuarioResponse habilitarProfessor(@PathVariable Long id) {
        return UsuarioResponse.from(usuarios.habilitarProfessor(id));
    }

    @GetMapping("/busca")
    @Operation(summary = "Buscar usuário por email", security = @SecurityRequirement(name = "bearerAuth"))
    public UsuarioBuscaResponse buscarPorEmail(@RequestParam @NotBlank @Email @Size(max = 255) String email,
                                               @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuarios.exigirProfessorHabilitado(usuario.getId());
        var encontrado = usuarios.buscarPorEmail(email);
        return new UsuarioBuscaResponse(encontrado.getId(), encontrado.getNome(), encontrado.getEmail());
    }

    @DeleteMapping("/{id}/habilitacao-professor")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desabilitar professor", security = @SecurityRequirement(name = "bearerAuth"))
    public UsuarioResponse desabilitarProfessor(@PathVariable Long id) {
        return UsuarioResponse.from(usuarios.desabilitarProfessor(id));
    }
}
