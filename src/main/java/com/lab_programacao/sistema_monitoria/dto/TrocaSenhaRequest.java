package com.lab_programacao.sistema_monitoria.dto;

import jakarta.validation.constraints.*;

public record TrocaSenhaRequest(@NotBlank @Size(max = 72) String senhaAtual,
                                @NotBlank @Size(min = 12, max = 72) String novaSenha) {}
