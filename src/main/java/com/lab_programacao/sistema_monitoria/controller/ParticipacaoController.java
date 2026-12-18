package com.lab_programacao.sistema_monitoria.controller;

import com.lab_programacao.sistema_monitoria.dto.PapelRequest;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.lab_programacao.sistema_monitoria.dto.ParticipacaoEmailRequest;
import com.lab_programacao.sistema_monitoria.dto.ParticipacaoRequest;
import com.lab_programacao.sistema_monitoria.dto.ParticipacaoResponse;
import com.lab_programacao.sistema_monitoria.security.UsuarioAutenticado;
import com.lab_programacao.sistema_monitoria.service.ParticipacaoService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/turmas/{turmaId}/participacoes")
@Tag(name = "Participações", description = "Vínculos de alunos e monitores às turmas.")
public class ParticipacaoController {
    private final ParticipacaoService participacoes;

    public ParticipacaoController(ParticipacaoService participacoes) {
        this.participacoes = participacoes;
    }

    @PostMapping("/alunos")
    @Operation(summary = "Vincular aluno por ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ParticipacaoResponse> vincularAluno(
            @PathVariable Long turmaId,
            @Valid @RequestBody ParticipacaoRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        var participacao = participacoes.vincularAluno(turmaId, request.usuarioId(), usuario.getId());
        return ResponseEntity.status(201).body(ParticipacaoResponse.from(participacao, true));
    }

    @PostMapping("/monitores")
    @Operation(summary = "Vincular monitor por ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ParticipacaoResponse> vincularMonitor(
            @PathVariable Long turmaId,
            @Valid @RequestBody ParticipacaoRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        var participacao = participacoes.vincularMonitor(turmaId, request.usuarioId(), usuario.getId());
        return ResponseEntity.status(201).body(ParticipacaoResponse.from(participacao, true));
    }

    @PostMapping("/alunos/por-email")
    @Operation(summary = "Vincular aluno por email", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ParticipacaoResponse> vincularAlunoPorEmail(
            @PathVariable Long turmaId,
            @Valid @RequestBody ParticipacaoEmailRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        var participacao = participacoes.vincularAlunoPorEmail(turmaId, request.email(), usuario.getId());
        return ResponseEntity.status(201).body(ParticipacaoResponse.from(participacao, true));
    }

    @PostMapping("/monitores/por-email")
    @Operation(summary = "Vincular monitor por email", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ParticipacaoResponse> vincularMonitorPorEmail(
            @PathVariable Long turmaId,
            @Valid @RequestBody ParticipacaoEmailRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        var participacao = participacoes.vincularMonitorPorEmail(turmaId, request.email(), usuario.getId());
        return ResponseEntity.status(201).body(ParticipacaoResponse.from(participacao, true));
    }

    @GetMapping
    @Operation(summary = "Listar participações da turma", security = @SecurityRequirement(name = "bearerAuth"))
    public List<ParticipacaoResponse> listar(
            @PathVariable Long turmaId,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return participacoes.listarRespostasPorTurma(turmaId, usuario.getId());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Alterar papel da participação", security = @SecurityRequirement(name = "bearerAuth"))
    public ParticipacaoResponse editar(@PathVariable Long turmaId, @PathVariable Long id,
            @Valid @RequestBody PapelRequest request, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return participacoes.editar(turmaId, id, usuario.getId(), request.papel());
    }

    @PutMapping("/{id}/cancelamento")
    @Operation(summary = "Cancelar participação", security = @SecurityRequirement(name = "bearerAuth"))
    public ParticipacaoResponse cancelar(@PathVariable Long turmaId, @PathVariable Long id,
                                         @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return participacoes.cancelar(turmaId, id, usuario.getId());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover participação", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> excluir(@PathVariable Long turmaId, @PathVariable Long id,
                                        @AuthenticationPrincipal UsuarioAutenticado usuario) {
        participacoes.excluir(turmaId, id, usuario.getId());
        return ResponseEntity.noContent().build();
    }
}
