package com.healthcare.client;

import com.healthcare.client.dto.AppointmentInfoDto;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "appointment-service", url = "${appointment.service.url:http://localhost:${server.port}}", configuration = FeignClientConfig.class, fallbackFactory = AppointmentClientFallbackFactory.class)
public interface AppointmentClient {

    @GetMapping("/internal/appointments/patient/{patientId}")
    List<AppointmentInfoDto> findByPatientId(@PathVariable("patientId") Long patientId);

    @GetMapping("/internal/appointments/{appointmentId}")
    AppointmentInfoDto findById(@PathVariable("appointmentId") Long appointmentId);
}

