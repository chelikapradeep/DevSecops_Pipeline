package com.healthcare.appointment.dto;

import com.healthcare.appointment.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long patientId,
        String patientName,
        Long doctorId,
        String doctorName,
        LocalDateTime appointmentTime,
        String reason,
        AppointmentStatus status
) {
}
