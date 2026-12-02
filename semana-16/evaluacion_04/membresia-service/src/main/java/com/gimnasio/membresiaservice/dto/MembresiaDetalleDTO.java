package com.gimnasio.membresiaservice.dto;

import com.gimnasio.membresiaservice.model.EstadoMembresia;

import java.time.LocalDate;

public record MembresiaDetalleDTO(
        Long id,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        EstadoMembresia estado,
        SocioDTO socio,
        PlanDTO plan,
        String mensaje
) {
}
