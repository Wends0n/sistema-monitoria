package com.lab_programacao.sistema_monitoria.dto;

import jakarta.validation.constraints.*;

public record PapelRequest(@NotNull com.lab_programacao.sistema_monitoria.enums.PapelTurma papel) {}
