package com.lab_programacao.sistema_monitoria.repository;

import java.time.Instant;
import com.lab_programacao.sistema_monitoria.entity.Usuario;
import com.lab_programacao.sistema_monitoria.enums.StatusParticipacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);

    Optional<Usuario> findByRecuperacaoHashAndRecuperacaoExpiraAfter(String hash, Instant agora);
    boolean existsByIdAndVersaoCredencial(Long id, long versaoCredencial);
}
