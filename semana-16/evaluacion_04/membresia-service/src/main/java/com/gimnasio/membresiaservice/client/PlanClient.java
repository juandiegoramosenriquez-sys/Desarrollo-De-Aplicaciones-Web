package com.gimnasio.membresiaservice.client;

import com.gimnasio.membresiaservice.dto.PlanDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "plan-service")
public interface PlanClient {

    @GetMapping("/api/planes/{id}")
    PlanDTO buscarPlan(@PathVariable("id") Long id);
}
