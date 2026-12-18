package com.lab_programacao.sistema_monitoria.controller;

import com.lab_programacao.sistema_monitoria.enums.PapelTurma;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.lab_programacao.sistema_monitoria.dto.TurmaRequest;
import com.lab_programacao.sistema_monitoria.dto.TurmaResponse;
import com.lab_programacao.sistema_monitoria.security.UsuarioAutenticado;
import com.lab_programacao.sistema_monitoria.service.TurmaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/turmas")
@Tag(name = "Turmas", description = "Criação, consulta e gerenciamento de turmas.")
public class TurmaController {
    private final TurmaService turmas;

    public TurmaController(TurmaService turmas) {
        this.turmas = turmas;
    }

    @PostMapping
    @Operation(summary = "Criar turma", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<TurmaResponse> criar(
            @Valid @RequestBody TurmaRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        var turma = turmas.criar(
                request.titulo(),
                request.periodoLetivo(),
                request.fusoHorario(),
                request.disciplinaId(),
                usuario.getId());
        return ResponseEntity.created(URI.create("/api/turmas/" + turma.getId()))
                .body(TurmaResponse.from(turma, PapelTurma.PROFESSOR));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar turma", security = @SecurityRequirement(name = "bearerAuth"))
    public TurmaResponse buscar(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return turmas.detalhar(id, usuario.getId());
    }

    @GetMapping
    @Operation(summary = "Listar minhas turmas", security = @SecurityRequirement(name = "bearerAuth"))
    public List<TurmaResponse> listar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return turmas.listarRespostas(usuario.getId());
    }

    @PutMapping("/{id}/ativacao")
    @Operation(summary = "Ativar turma", security = @SecurityRequirement(name = "bearerAuth"))
    public TurmaResponse ativar(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return TurmaResponse.from(turmas.ativar(id, usuario.getId()), PapelTurma.PROFESSOR);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar turma", security = @SecurityRequirement(name = "bearerAuth"))
    public TurmaResponse editar(@PathVariable Long id, @Valid @RequestBody TurmaRequest request,
                                @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return TurmaResponse.from(turmas.editar(id, usuario.getId(), request.titulo(),
                request.periodoLetivo(), request.fusoHorario(), request.disciplinaId()), PapelTurma.PROFESSOR);
    }

    @PutMapping("/{id}/cancelamento")
    @Operation(summary = "Cancelar turma", security = @SecurityRequirement(name = "bearerAuth"))
    public TurmaResponse cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return TurmaResponse.from(turmas.cancelar(id, usuario.getId()), PapelTurma.PROFESSOR);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir turma", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        turmas.excluir(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }
}
