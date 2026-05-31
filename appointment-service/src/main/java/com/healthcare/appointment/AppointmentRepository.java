package com.healthcare.appointment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByDoctor_IdAndAppointmentTimeAndStatus(Long doctorId, LocalDateTime appointmentTime, AppointmentStatus status);

    List<Appointment> findByPatient_EmailOrderByAppointmentTimeDesc(String email);

    List<Appointment> findByDoctor_EmailOrderByAppointmentTimeDesc(String email);

    List<Appointment> findByPatient_IdOrderByAppointmentTimeDesc(Long patientId);
}
