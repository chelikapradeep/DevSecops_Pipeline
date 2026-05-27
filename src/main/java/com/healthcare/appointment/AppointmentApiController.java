package com.healthcare.appointment;

import com.healthcare.appointment.dto.AppointmentViewDto;
import com.healthcare.appointment.dto.NewBookAppointmentRequest;
import com.healthcare.doctor.DoctorRepository;
import com.healthcare.doctor.dto.DoctorDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping
@Tag(name = "Appointments API", description = "Public appointment endpoints")
@Validated
public class AppointmentApiController {

    private final DoctorRepository doctorRepository;
    private final AppointmentService appointmentService;

    public AppointmentApiController(DoctorRepository doctorRepository, AppointmentService appointmentService) {
        this.doctorRepository = doctorRepository;
        this.appointmentService = appointmentService;
    }

    @Operation(summary = "List doctors")
    @GetMapping("/doctors")
    public List<DoctorDto> listDoctors() {
        return doctorRepository.findAll().stream()
                .map(d -> new DoctorDto(d.getId(), d.getDoctorName(), d.getSpecialization(), d.getExperience(), d.getAvailability()))
                .collect(Collectors.toList());
    }

    @Operation(summary = "Book an appointment")
    @PostMapping("/appointments")
    public ResponseEntity<AppointmentViewDto> book(@Valid @RequestBody NewBookAppointmentRequest request) {
        AppointmentViewDto dto = appointmentService.bookByPatientId(request.patientId(), request);
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Cancel appointment by id")
    @DeleteMapping("/appointments/{id}")
    public ResponseEntity<AppointmentViewDto> cancel(@PathVariable("id") Long id, @RequestParam(required = false) Long requesterId) {
        if (requesterId == null) {
            return ResponseEntity.badRequest().build();
        }
        AppointmentViewDto dto = appointmentService.cancelById(id, requesterId);
        return ResponseEntity.ok(dtoToView(dto));
    }

    @Operation(summary = "Get appointments for a patient")
    @GetMapping("/appointments/{patientId}")
    public List<AppointmentViewDto> history(@PathVariable Long patientId) {
        return appointmentService.historyByPatientId(patientId);
    }

    private AppointmentViewDto dtoToView(AppointmentViewDto dto) {
        return dto;
    }
}
