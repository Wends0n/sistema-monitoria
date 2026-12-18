package com.lab_programacao.sistema_monitoria.dto;

import jakarta.validation.constraints.*;

public record PerfilRequest(@NotBlank @Size(max = 255) String nome,
                            @NotBlank @Email @Size(max = 255) String email,
                            @Size(max = 72) String senhaAtual) {}
