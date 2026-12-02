package com.gimnasio.membresiaservice.services;

import com.gimnasio.membresiaservice.client.PlanClient;
import com.gimnasio.membresiaservice.dto.PlanDTO;
import com.gimnasio.membresiaservice.exception.RecursoNoEncontradoException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanCircuitService {

    public static final String NO_DISPONIBLE = "NO_DISPONIBLE";

    private final PlanClient planClient;

    @CircuitBreaker(name = "planService", fallbackMethod = "planFallback")
    public PlanDTO buscarPlan(Long idPlan) {
        log.info("Consultando plan {} en plan-service mediante OpenFeign", idPlan);
        try {
            return planClient.buscarPlan(idPlan);
        } catch (FeignException.NotFound ex) {
            throw new RecursoNoEncontradoException("No existe un plan con id " + idPlan);
        }
    }

    public PlanDTO planFallback(Long idPlan, Throwable ex) {
        if (ex instanceof RecursoNoEncontradoException noEncontrado) {
            throw noEncontrado;
        }
        log.warn("Fallback de plan-service ejecutado: {}", ex.getMessage());
        return new PlanDTO(idPlan, "Plan no disponible", null, null, NO_DISPONIBLE);
    }

    public boolean esRespuestaAlternativa(PlanDTO plan) {
        return NO_DISPONIBLE.equals(plan.estado());
    }
}
