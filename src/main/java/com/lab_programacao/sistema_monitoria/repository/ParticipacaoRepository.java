package com.lab_programacao.sistema_monitoria.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import com.lab_programacao.sistema_monitoria.entity.Participacao;
import com.lab_programacao.sistema_monitoria.enums.StatusParticipacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ParticipacaoRepository extends JpaRepository<Participacao, Long> {
    boolean existsByUsuarioIdAndTurmaId(Long usuarioId, Long turmaId);
    Optional<Participacao> findByUsuarioIdAndTurmaIdAndStatus(Long usuarioId, Long turmaId, StatusParticipacao status);
    @EntityGraph(attributePaths = "usuario")
    List<Participacao> findByTurmaId(Long turmaId);
    @EntityGraph(attributePaths = {"turma.disciplina", "turma.professorResponsavel"})
    List<Participacao> findByUsuarioIdAndStatus(Long usuarioId, StatusParticipacao status);
}
