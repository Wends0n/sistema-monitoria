package com.lab_programacao.sistema_monitoria.dto;

import com.lab_programacao.sistema_monitoria.entity.Disciplina;
import com.lab_programacao.sistema_monitoria.enums.*;

public record DisciplinaResponse(Long id, String nome, String codigo, boolean cancelada) {
    public static DisciplinaResponse from(Disciplina u) { return new DisciplinaResponse(u.getId(), u.getNome(), u.getCodigo(), u.isCancelada()); }
}
