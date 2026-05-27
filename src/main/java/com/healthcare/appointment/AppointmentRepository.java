package com.healthcare.appointment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByDoctorIdAndAppointmentTimeAndStatus(Long doctorId, LocalDateTime appointmentTime, AppointmentStatus status);
    List<Appointment> findByPatientEmailOrderByAppointmentTimeDesc(String email);
    List<Appointment> findByDoctorEmailOrderByAppointmentTimeDesc(String email);
    List<Appointment> findByPatientIdOrderByAppointmentTimeDesc(Long patientId);
    List<Appointment> findByDoctorIdOrderByAppointmentTimeDesc(Long doctorId);
}
