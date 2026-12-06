package com.sigev.api.dto;

public record LoginRespuesta(
        String token,
        Long id,
        String nombre,
        String correo,
        String rol
) {
}
