package com.lab_programacao.sistema_monitoria.entity;

import jakarta.persistence.*;
import java.time.Instant;
import com.lab_programacao.sistema_monitoria.enums.*;

@Entity
@Table(name = "disciplina")
public class Disciplina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    private Usuario criador;

    @Column(nullable = false)
    private boolean cancelada;

    protected Disciplina() {}

    public Disciplina(String nome, String codigo) {
        this.nome = nome;
        this.codigo = codigo;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCodigo() { return codigo; }

    public Disciplina(String nome, String codigo, Usuario criador) {
        this(nome, codigo);
        this.criador = criador;
    }

    public Usuario getCriador() { return criador; }
    public boolean isCancelada() { return cancelada; }
    public void cancelar() { cancelada = true; }

    public void editar(String nome, String codigo) {
        this.nome = nome;
        this.codigo = codigo;
    }
}
