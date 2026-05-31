package com.healthcare.appointment.dto;

import jakarta.validation.constraints.NotNull;

public record CancelAppointmentRequest(@NotNull Long appointmentId) {
}
