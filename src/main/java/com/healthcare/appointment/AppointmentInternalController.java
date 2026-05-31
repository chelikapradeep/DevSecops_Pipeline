package com.healthcare.appointment;

import com.healthcare.client.dto.AppointmentInfoDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/internal/appointments")
public class AppointmentInternalController {

    private final AppointmentRepository appointmentRepository;

    public AppointmentInternalController(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/patient/{patientId}")
    public List<AppointmentInfoDto> getByPatientId(@PathVariable Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentTimeDesc(patientId).stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/{appointmentId}")
    public AppointmentInfoDto getById(@PathVariable Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        return toDto(appointment);
    }

    private AppointmentInfoDto toDto(Appointment appointment) {
        return new AppointmentInfoDto(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getDoctor().getId(),
                appointment.getDoctorName(),
                appointment.getDoctorSpecialization(),
                appointment.getAppointmentTime().toLocalDate(),
                appointment.getAppointmentTime().toLocalTime(),
                appointment.getStatus()
        );
    }
}
