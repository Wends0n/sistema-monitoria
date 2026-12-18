package com.lab_programacao.sistema_monitoria.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
