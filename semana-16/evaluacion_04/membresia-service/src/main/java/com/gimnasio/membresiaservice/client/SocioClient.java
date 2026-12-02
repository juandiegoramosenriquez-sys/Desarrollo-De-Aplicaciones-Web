package com.gimnasio.membresiaservice.client;

import com.gimnasio.membresiaservice.dto.SocioDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "socio-service")
public interface SocioClient {

    @GetMapping("/api/socios/{id}")
    SocioDTO buscarSocio(@PathVariable("id") Long id);
}
