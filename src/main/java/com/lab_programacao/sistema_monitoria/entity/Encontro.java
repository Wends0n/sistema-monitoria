package com.lab_programacao.sistema_monitoria.entity;

import jakarta.persistence.*;
import java.time.Instant;
import com.lab_programacao.sistema_monitoria.enums.*;

@Entity
@Table(name = "encontro")
public class Encontro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = true, length = 4000)
    private String descricao;

    @Column(nullable = false)
    private Instant inicio;

    @Column(nullable = false)
    private Instant fim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModalidadeEncontro modalidade;

    @Column(nullable = true)
    private String local;

    @Column(nullable = true)
    private String link;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusEncontro status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "turma_id", nullable = false)
    private Turma turma;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criador_id", nullable = false)
    private Usuario criador;

    protected Encontro() {}

    public Encontro(String titulo, String descricao, Instant inicio, Instant fim, ModalidadeEncontro modalidade, String local, String link, StatusEncontro status, Turma turma, Usuario criador) {
        editar(titulo, descricao, inicio, fim, modalidade, local, link);
        this.status = status;
        this.turma = turma;
        this.criador = criador;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public Instant getInicio() { return inicio; }
    public Instant getFim() { return fim; }
    public ModalidadeEncontro getModalidade() { return modalidade; }
    public String getLocal() { return local; }
    public String getLink() { return link; }
    public StatusEncontro getStatus() { return status; }
    public Turma getTurma() { return turma; }
    public Usuario getCriador() { return criador; }

    public void cancelar() { status = StatusEncontro.CANCELADO; }

    public void editar(String titulo, String descricao, Instant inicio, Instant fim,
                       ModalidadeEncontro modalidade, String local, String link) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.inicio = inicio;
        this.fim = fim;
        this.modalidade = modalidade;
        this.local = local;
        this.link = link;
    }
}
