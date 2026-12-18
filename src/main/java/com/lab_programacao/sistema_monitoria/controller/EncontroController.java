package com.lab_programacao.sistema_monitoria.controller;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.lab_programacao.sistema_monitoria.dto.EncontroRequest;
import com.lab_programacao.sistema_monitoria.dto.EncontroResponse;
import com.lab_programacao.sistema_monitoria.security.UsuarioAutenticado;
import com.lab_programacao.sistema_monitoria.service.EncontroService;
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

@RestController
@RequestMapping("/api")
public class EncontroController {
    private final EncontroService encontros;

    public EncontroController(EncontroService encontros) {
        this.encontros = encontros;
    }

    @PostMapping("/turmas/{turmaId}/encontros")
    public ResponseEntity<EncontroResponse> agendar(
            @PathVariable Long turmaId,
            @Valid @RequestBody EncontroRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        var encontro = encontros.agendar(
                turmaId,
                usuario.getId(),
                request.titulo(),
                request.descricao(),
                request.inicio(),
                request.fim(),
                request.modalidade(),
                request.local(),
                request.link());
        return ResponseEntity.created(URI.create("/api/encontros/" + encontro.getId()))
                .body(EncontroResponse.from(encontro));
    }

    @GetMapping("/encontros/{id}")
    public EncontroResponse buscar(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return EncontroResponse.from(encontros.buscarPorId(id, usuario.getId()));
    }

    @GetMapping("/turmas/{turmaId}/encontros")
    public List<EncontroResponse> listar(
            @PathVariable Long turmaId,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return encontros.listarPorTurma(turmaId, usuario.getId()).stream()
                .map(EncontroResponse::from)
                .toList();
    }

    @PutMapping("/encontros/{id}")
    public EncontroResponse editar(@PathVariable Long id, @Valid @RequestBody EncontroRequest request,
                                    @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return EncontroResponse.from(encontros.editar(id, usuario.getId(), request.titulo(), request.descricao(),
                request.inicio(), request.fim(), request.modalidade(), request.local(), request.link()));
    }

    @PutMapping("/encontros/{id}/cancelamento")
    public EncontroResponse cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return EncontroResponse.from(encontros.cancelar(id, usuario.getId()));
    }

    @DeleteMapping("/encontros/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        encontros.excluir(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }
}
