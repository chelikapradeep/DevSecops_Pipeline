package com.healthcare.report;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalReportRepository extends JpaRepository<MedicalReport, Long> {
    List<MedicalReport> findByPatientEmailOrderByUploadedAtDesc(String email);
    List<MedicalReport> findByDoctorEmailOrderByUploadedAtDesc(String email);
    List<MedicalReport> findByPatientIdOrderByUploadedAtDesc(Long patientId);
}
