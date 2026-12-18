package com.lab_programacao.sistema_monitoria.controller;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.lab_programacao.sistema_monitoria.dto.DisciplinaRequest;
import com.lab_programacao.sistema_monitoria.dto.DisciplinaResponse;
import com.lab_programacao.sistema_monitoria.security.UsuarioAutenticado;
import com.lab_programacao.sistema_monitoria.service.DisciplinaService;
import com.lab_programacao.sistema_monitoria.service.UsuarioService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/disciplinas")
@Tag(name = "Disciplinas", description = "Consulta e gerenciamento de disciplinas.")
public class DisciplinaController {
    private final DisciplinaService disciplinas;
    private final UsuarioService usuarios;

    public DisciplinaController(DisciplinaService disciplinas, UsuarioService usuarios) {
        this.disciplinas = disciplinas;
        this.usuarios = usuarios;
    }

    @PostMapping
    @Operation(summary = "Cadastrar disciplina", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<DisciplinaResponse> cadastrar(
            @Valid @RequestBody DisciplinaRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        var professor = usuarios.exigirProfessorHabilitado(usuario.getId());
        var disciplina = disciplinas.cadastrar(request.nome(), request.codigo(), professor);
        return ResponseEntity.created(URI.create("/api/disciplinas/" + disciplina.getId()))
                .body(DisciplinaResponse.from(disciplina));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar disciplina")
    public DisciplinaResponse buscar(@PathVariable Long id) {
        return DisciplinaResponse.from(disciplinas.buscarPorId(id));
    }

    @GetMapping
    @Operation(summary = "Listar disciplinas")
    public List<DisciplinaResponse> listar() {
        return disciplinas.listar().stream().map(DisciplinaResponse::from).toList();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar disciplina", security = @SecurityRequirement(name = "bearerAuth"))
    public DisciplinaResponse editar(@PathVariable Long id, @Valid @RequestBody DisciplinaRequest request,
                                     @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return DisciplinaResponse.from(disciplinas.editar(id, usuarios.buscarPorId(usuario.getId()),
                request.nome(), request.codigo()));
    }

    @PutMapping("/{id}/cancelamento")
    @Operation(summary = "Cancelar disciplina", security = @SecurityRequirement(name = "bearerAuth"))
    public DisciplinaResponse cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return DisciplinaResponse.from(disciplinas.cancelar(id, usuarios.buscarPorId(usuario.getId())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir disciplina", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        disciplinas.excluir(id, usuarios.buscarPorId(usuario.getId()));
        return ResponseEntity.noContent().build();
    }
}
