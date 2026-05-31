package com.healthcare.client;

import com.healthcare.patient.dto.UserProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "patient-service", url = "${patient.service.url:http://localhost:${server.port}}", configuration = FeignClientConfig.class, fallbackFactory = PatientClientFallbackFactory.class)
public interface PatientClient {

    @GetMapping("/internal/users/{id}")
    UserProfileResponse getById(@PathVariable("id") Long id);

    @GetMapping(value = "/internal/users", params = "email")
    UserProfileResponse getByEmail(@RequestParam("email") String email);
}

