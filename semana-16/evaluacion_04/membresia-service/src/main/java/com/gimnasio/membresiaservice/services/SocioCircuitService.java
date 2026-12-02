package com.gimnasio.membresiaservice.services;

import com.gimnasio.membresiaservice.client.SocioClient;
import com.gimnasio.membresiaservice.dto.SocioDTO;
import com.gimnasio.membresiaservice.exception.RecursoNoEncontradoException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SocioCircuitService {

    public static final String NO_DISPONIBLE = "NO_DISPONIBLE";

    private final SocioClient socioClient;

    @CircuitBreaker(name = "socioService", fallbackMethod = "socioFallback")
    public SocioDTO buscarSocio(Long idSocio) {
        log.info("Consultando socio {} en socio-service mediante OpenFeign", idSocio);
        try {
            return socioClient.buscarSocio(idSocio);
        } catch (FeignException.NotFound ex) {
            throw new RecursoNoEncontradoException("No existe un socio con id " + idSocio);
        }
    }

    public SocioDTO socioFallback(Long idSocio, Throwable ex) {
        if (ex instanceof RecursoNoEncontradoException noEncontrado) {
            throw noEncontrado;
        }
        log.warn("Fallback de socio-service ejecutado: {}", ex.getMessage());
        return new SocioDTO(idSocio, null, "Socio no disponible", "", null, NO_DISPONIBLE);
    }

    public boolean esRespuestaAlternativa(SocioDTO socio) {
        return NO_DISPONIBLE.equals(socio.estado());
    }
}
