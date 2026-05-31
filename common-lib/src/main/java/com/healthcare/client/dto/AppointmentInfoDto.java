package com.healthcare.client.dto;

import com.healthcare.appointment.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentInfoDto(
        Long id,
        Long patientId,
        Long doctorId,
        String doctorName,
        String specialization,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        AppointmentStatus status
) {
}

