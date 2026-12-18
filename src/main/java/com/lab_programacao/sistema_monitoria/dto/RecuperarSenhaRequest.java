package com.lab_programacao.sistema_monitoria.dto;

import jakarta.validation.constraints.*;

public record RecuperarSenhaRequest(@NotBlank @Email @Size(max = 255) String email) {}
