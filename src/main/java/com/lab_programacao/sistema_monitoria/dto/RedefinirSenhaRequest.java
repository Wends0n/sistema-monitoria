package com.lab_programacao.sistema_monitoria.dto;

import jakarta.validation.constraints.*;

public record RedefinirSenhaRequest(@NotBlank @Pattern(regexp = "[0-9a-f]{64}") String token,
                                    @NotBlank @Size(min = 12, max = 72) String novaSenha) {}
