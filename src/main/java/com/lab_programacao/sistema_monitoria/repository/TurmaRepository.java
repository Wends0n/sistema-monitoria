package com.lab_programacao.sistema_monitoria.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import com.lab_programacao.sistema_monitoria.entity.Turma;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TurmaRepository extends JpaRepository<Turma, Long> {

    @Override
    @EntityGraph(attributePaths = {"disciplina", "professorResponsavel"})
    Optional<Turma> findById(Long id);
}
