package com.lab_programacao.sistema_monitoria.dto;

import com.lab_programacao.sistema_monitoria.enums.PapelTurma;
import com.lab_programacao.sistema_monitoria.entity.Turma;
import com.lab_programacao.sistema_monitoria.enums.StatusTurma;

public record TurmaResponse(
        Long id, String titulo, String periodoLetivo, String fusoHorario, StatusTurma status,
        Long disciplinaId, String disciplinaNome, String disciplinaCodigo,
        Long professorResponsavelId, String professorResponsavelNome, PapelTurma meuPapel) {
    public static TurmaResponse from(Turma turma, PapelTurma papel) {
        var disciplina = turma.getDisciplina();
        var professor = turma.getProfessorResponsavel();
        return new TurmaResponse(turma.getId(), turma.getTitulo(), turma.getPeriodoLetivo(),
                turma.getFusoHorario(), turma.getStatus(), disciplina.getId(), disciplina.getNome(),
                disciplina.getCodigo(), professor.getId(), professor.getNome(), papel);
    }
}
