package com.lab_programacao.sistema_monitoria.repository;

import com.lab_programacao.sistema_monitoria.entity.Encontro;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface EncontroRepository extends JpaRepository<Encontro, Long> {
    @Override
    @EntityGraph(attributePaths = "criador")
    Optional<Encontro> findById(Long id);

    @EntityGraph(attributePaths = "criador")
    List<Encontro> findByTurmaIdOrderByInicioAsc(Long turmaId);
}
