package com.healthcare.report;

import com.healthcare.report.dto.DownloadReportResponse;
import com.healthcare.report.dto.ReportResponse;
import com.healthcare.user.AppUser;
import com.healthcare.user.Role;
import com.healthcare.user.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Instant;
import java.util.List;

@Service
public class ReportService {

    private final MedicalReportRepository reportRepository;
    private final UserRepository userRepository;
    private final ReportStorageService storageService;

    public ReportService(
            MedicalReportRepository reportRepository,
            UserRepository userRepository,
            ReportStorageService storageService
    ) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.storageService = storageService;
    }

    @Transactional
    public ReportResponse upload(String email, MultipartFile file, Long doctorId) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Report file is required");
        }
        AppUser patient = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
        if (patient.getRole() != Role.PATIENT) {
            throw new AccessDeniedException("Only patients can upload reports");
        }
        AppUser doctor = null;
        if (doctorId != null) {
            doctor = userRepository.findById(doctorId)
                    .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
            if (doctor.getRole() != Role.DOCTOR) {
                throw new IllegalArgumentException("Selected user is not a doctor");
            }
        }
        String storageKey = storageService.upload(file);
        MedicalReport report = new MedicalReport();
        report.setPatient(patient);
        report.setDoctor(doctor);
        report.setOriginalFileName(storageService.safeFileName(file.getOriginalFilename()));
        report.setContentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        report.setSizeBytes(file.getSize());
        report.setStorageKey(storageKey);
        reportRepository.save(report);
        return toResponse(report);
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> list(String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<MedicalReport> reports = switch (user.getRole()) {
            case PATIENT -> reportRepository.findByPatientEmailOrderByUploadedAtDesc(email);
            case DOCTOR -> reportRepository.findByDoctorEmailOrderByUploadedAtDesc(email);
            case ADMIN -> reportRepository.findAll();
        };
        return reports.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DownloadReportResponse download(String email, Long reportId) {
        MedicalReport report = accessibleReport(email, reportId);
        Instant expiresAt = Instant.now().plus(storageService.signedUrlDuration());
        String downloadUrl = storageService.isS3()
                ? storageService.signedDownloadUrl(report.getStorageKey()).toString()
                : ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/reports/content/{id}")
                        .buildAndExpand(report.getId())
                        .toUriString();
        return new DownloadReportResponse(report.getId(), report.getOriginalFileName(), downloadUrl, expiresAt);
    }

    @Transactional(readOnly = true)
    public MedicalReport accessibleReport(String email, Long reportId) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        MedicalReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found"));
        boolean allowed = user.getRole() == Role.ADMIN
                || report.getPatient().getEmail().equals(email)
                || (report.getDoctor() != null && report.getDoctor().getEmail().equals(email));
        if (!allowed) {
            throw new AccessDeniedException("You cannot access this report");
        }
        return report;
    }

    private ReportResponse toResponse(MedicalReport report) {
        Long doctorId = report.getDoctor() == null ? null : report.getDoctor().getId();
        String doctorName = report.getDoctor() == null ? null : report.getDoctor().getFullName();
        return new ReportResponse(
                report.getId(),
                report.getPatient().getId(),
                report.getPatient().getFullName(),
                doctorId,
                doctorName,
                report.getOriginalFileName(),
                report.getContentType(),
                report.getSizeBytes(),
                report.getUploadedAt()
        );
    }
}
