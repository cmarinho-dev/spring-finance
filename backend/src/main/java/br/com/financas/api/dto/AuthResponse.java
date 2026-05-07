package br.com.financas.api.dto;

public record AuthResponse(
        String token,
        Long usuarioId,
        String nome,
        String email
) {}
