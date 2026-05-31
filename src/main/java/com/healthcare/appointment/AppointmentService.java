package com.healthcare.appointment;

import com.healthcare.appointment.dto.AppointmentResponse;
import com.healthcare.appointment.dto.BookAppointmentRequest;
import com.healthcare.common.enums.Role;
import com.healthcare.patient.entity.AppUser;
import com.healthcare.patient.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final com.healthcare.client.PatientClient patientClient;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            com.healthcare.client.PatientClient patientClient
    ) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.patientClient = patientClient;
    }

    @Transactional
    public AppointmentResponse book(String patientEmail, BookAppointmentRequest request) {
        log.debug("Booking request by {} for doctor {} at {}", patientEmail, request.doctorId(), request.appointmentTime());
        com.healthcare.patient.dto.UserProfileResponse patientProfile = patientClient.getByEmail(patientEmail);
        if (patientProfile == null) {
            throw new IllegalArgumentException("Patient not found");
        }
        if (patientProfile.role() != Role.PATIENT) {
            throw new AccessDeniedException("Only patients can book appointments");
        }
        com.healthcare.patient.dto.UserProfileResponse doctorProfile = patientClient.getById((long) request.doctorId());
        if (doctorProfile == null) {
            throw new IllegalArgumentException("Doctor not found");
        }
        if (doctorProfile.role() != Role.DOCTOR) {
            throw new IllegalArgumentException("Selected user is not a doctor");
        }
        AppUser patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
        AppUser doctor = userRepository.findById((long) request.doctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        boolean alreadyBooked = appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(
                doctor.getId(), request.appointmentTime(), AppointmentStatus.BOOKED);
        if (alreadyBooked) {
            log.warn("Double booking prevented for doctor {} at {}", doctor.getId(), request.appointmentTime());
            throw new IllegalStateException("Doctor already has an appointment at this time");
        }
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDoctorName(doctor.getFullName());
        appointment.setDoctorSpecialization(null);
        appointment.setAppointmentTime(request.appointmentTime());
        appointment.setReason(request.reason());
        try {
            appointmentRepository.saveAndFlush(appointment);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("Doctor already has an appointment at this time");
        }
        notificationService.appointmentBooked(appointment);
        log.info("Appointment booked id={} patient={} doctor={} time={}", appointment.getId(), patient.getEmail(), doctor.getEmail(), appointment.getAppointmentTime());
        return toResponse(appointment);
    }

    @Transactional
    public com.healthcare.appointment.dto.AppointmentViewDto bookByPatientId(Long patientId, com.healthcare.appointment.dto.NewBookAppointmentRequest request) {
        com.healthcare.patient.dto.UserProfileResponse patientProfile = patientClient.getById(patientId);
        if (patientProfile == null) {
            throw new IllegalArgumentException("Patient not found");
        }
        if (patientProfile.role() != Role.PATIENT) {
            throw new AccessDeniedException("Only patients can book appointments");
        }
        com.healthcare.patient.dto.UserProfileResponse doctorProfile = patientClient.getById((long) request.doctorId());
        if (doctorProfile == null) {
            throw new IllegalArgumentException("Doctor not found");
        }
        if (doctorProfile.role() != Role.DOCTOR) {
            throw new IllegalArgumentException("Selected user is not a doctor");
        }
        com.healthcare.patient.entity.AppUser patient = userRepository.findById((long) patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
        com.healthcare.patient.entity.AppUser doctor = userRepository.findById((long) request.doctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        java.time.LocalDateTime appointmentDateTime = java.time.LocalDateTime.of(request.appointmentDate(), request.time());
        boolean alreadyBooked = appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatus(
                doctor.getId(), appointmentDateTime, AppointmentStatus.BOOKED);
        if (alreadyBooked) {
            log.warn("Double booking prevented for doctor {} at {}", doctor.getId(), appointmentDateTime);
            throw new IllegalStateException("Slot already booked");
        }
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDoctorName(doctor.getFullName());
        appointment.setDoctorSpecialization(null);
        appointment.setAppointmentTime(appointmentDateTime);
        appointment.setReason(request.reason());
        try {
            appointmentRepository.saveAndFlush(appointment);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new IllegalStateException("Slot already booked");
        }
        notificationService.appointmentBooked(appointment);
        log.info("Appointment booked id={} patientId={} doctorId={} time={}", appointment.getId(), patient.getId(), doctor.getId(), appointment.getAppointmentTime());
        return new com.healthcare.appointment.dto.AppointmentViewDto(
            appointment.getId(),
            appointment.getPatient().getId(),
            appointment.getDoctorName(),
            appointment.getDoctorSpecialization(),
            appointment.getAppointmentTime().toLocalDate(),
            appointment.getAppointmentTime().toLocalTime(),
            appointment.getStatus()
        );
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
        Appointment appointment = appointmentRepository.findById((long) appointmentId)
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

        @Transactional
        public com.healthcare.appointment.dto.AppointmentViewDto cancelById(Long appointmentId, Long requesterId) {
        com.healthcare.patient.entity.AppUser requester = userRepository.findById((long) requesterId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Appointment appointment = appointmentRepository.findById((long) appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        boolean canCancel = requester.getRole() == Role.ADMIN
                || appointment.getPatient().getId().equals(requesterId)
                || appointment.getDoctor().getId().equals(requesterId);
        if (!canCancel) {
            throw new AccessDeniedException("You cannot cancel this appointment");
        }
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be cancelled");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.saveAndFlush(appointment);
        return new com.healthcare.appointment.dto.AppointmentViewDto(
            appointment.getId(),
            appointment.getPatient().getId(),
            appointment.getDoctorName(),
            appointment.getDoctorSpecialization(),
            appointment.getAppointmentTime().toLocalDate(),
            appointment.getAppointmentTime().toLocalTime(),
            appointment.getStatus()
        );
    }

    @Transactional(readOnly = true)
    public java.util.List<com.healthcare.appointment.dto.AppointmentViewDto> historyByPatientId(Long patientId) {
        java.util.List<Appointment> appointments = appointmentRepository.findByPatientIdOrderByAppointmentTimeDesc(patientId);
        return appointments.stream().map(a -> new com.healthcare.appointment.dto.AppointmentViewDto(
            a.getId(),
            a.getPatient().getId(),
            a.getDoctorName(),
            a.getDoctorSpecialization(),
            a.getAppointmentTime().toLocalDate(),
            a.getAppointmentTime().toLocalTime(),
            a.getStatus()
        )).toList();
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
