package com.healthcare.appointment.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record BookAppointmentRequest(
        @NotNull Long doctorId,
        @Future @NotNull LocalDateTime appointmentTime,
        @Size(max = 500) String reason
) {
}
