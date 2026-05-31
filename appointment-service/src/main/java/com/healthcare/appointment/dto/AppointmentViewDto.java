package com.healthcare.appointment.dto;

import com.healthcare.appointment.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentViewDto(
        Long id,
        Long patientId,
        String doctorName,
        String specialization,
        LocalDate appointmentDate,
        LocalTime time,
        AppointmentStatus status
) {
}
