package com.healthcare.doctor.dto;

public record DoctorDto(
        Long id,
        String doctorName,
        String specialization,
        Integer experience,
        String availability
) {
}
