package com.healthcare.appointment;

import com.healthcare.appointment.dto.AppointmentResponse;
import com.healthcare.appointment.dto.BookAppointmentRequest;
import com.healthcare.user.AppUser;
import com.healthcare.user.Role;
import com.healthcare.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            UserRepository userRepository,
            NotificationService notificationService
    ) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public AppointmentResponse book(String patientEmail, BookAppointmentRequest request) {
        AppUser patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
        if (patient.getRole() != Role.PATIENT) {
            throw new AccessDeniedException("Only patients can book appointments");
        }
        AppUser doctor = userRepository.findById(request.doctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        if (doctor.getRole() != Role.DOCTOR) {
            throw new IllegalArgumentException("Selected user is not a doctor");
        }
        boolean alreadyBooked = appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(
                doctor.getId(), request.appointmentTime(), AppointmentStatus.BOOKED);
        if (alreadyBooked) {
            throw new IllegalStateException("Doctor already has an appointment at this time");
        }
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentTime(request.appointmentTime());
        appointment.setReason(request.reason());
        try {
            appointmentRepository.saveAndFlush(appointment);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("Doctor already has an appointment at this time");
        }
        notificationService.appointmentBooked(appointment);
        return toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> history(String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<Appointment> appointments = switch (user.getRole()) {
            case PATIENT -> appointmentRepository.findByPatientEmailOrderByAppointmentTimeDesc(email);
            case DOCTOR -> appointmentRepository.findByDoctorEmailOrderByAppointmentTimeDesc(email);
            case ADMIN -> appointmentRepository.findAll();
        };
        return appointments.stream().map(this::toResponse).toList();
    }

    @Transactional
    public AppointmentResponse cancel(String email, Long appointmentId) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        boolean canCancel = user.getRole() == Role.ADMIN
                || appointment.getPatient().getEmail().equals(email)
                || appointment.getDoctor().getEmail().equals(email);
        if (!canCancel) {
            throw new AccessDeniedException("You cannot cancel this appointment");
        }
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be cancelled");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return toResponse(appointment);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFullName(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(),
                appointment.getAppointmentTime(),
                appointment.getReason(),
                appointment.getStatus()
        );
    }
}
