package com.lab_programacao.sistema_monitoria.entity;

import jakarta.persistence.*;
import java.time.Instant;
import com.lab_programacao.sistema_monitoria.enums.*;

@Entity
@Table(name = "participacao", uniqueConstraints = @UniqueConstraint(name = "uk_participacao_usuario_turma", columnNames = {"usuario_id", "turma_id"}))
public class Participacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PapelTurma papel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusParticipacao status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "turma_id", nullable = false)
    private Turma turma;

    protected Participacao() {}

    public Participacao(PapelTurma papel, StatusParticipacao status, Usuario usuario, Turma turma) {
        this.papel = papel;
        this.status = status;
        this.usuario = usuario;
        this.turma = turma;
    }

    public Long getId() { return id; }
    public PapelTurma getPapel() { return papel; }
    public StatusParticipacao getStatus() { return status; }
    public Usuario getUsuario() { return usuario; }
    public Turma getTurma() { return turma; }

    public void cancelar() { status = StatusParticipacao.CANCELADA; }

    public void ativarComo(PapelTurma papel) {
        this.papel = papel;
        this.status = StatusParticipacao.ATIVA;
    }
}
