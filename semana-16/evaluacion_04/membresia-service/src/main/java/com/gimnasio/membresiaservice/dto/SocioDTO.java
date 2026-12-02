package com.gimnasio.membresiaservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SocioDTO(
        Long id,
        String dni,
        String nombres,
        String apellidos,
        String correo,
        String estado
) {
}
