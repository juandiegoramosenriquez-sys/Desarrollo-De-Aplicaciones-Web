package com.gimnasio.membresiaservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlanDTO(
        Long id,
        String nombre,
        BigDecimal precio,
        Integer duracionMeses,
        String estado
) {
}
