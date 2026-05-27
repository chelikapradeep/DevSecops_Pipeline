package com.healthcare.report;

import com.healthcare.report.dto.DownloadReportResponse;
import com.healthcare.report.dto.ReportResponse;
import com.healthcare.common.enums.Role;
import com.healthcare.patient.entity.AppUser;
import com.healthcare.patient.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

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
        log.info("User {} requested upload of report: originalName={} size={}", email, file.getOriginalFilename(), file.getSize());
        AppUser patient = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
        if (patient.getRole() != Role.PATIENT) {
            throw new AccessDeniedException("Only patients can upload reports");
        }
        AppUser doctor = null;
        if (doctorId != null) {
            doctor = userRepository.findById((long) doctorId)
                    .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
            if (doctor.getRole() != Role.DOCTOR) {
                throw new IllegalArgumentException("Selected user is not a doctor");
            }
        }
        String storageKey = storageService.upload(file);
        log.debug("Stored report for user {} at storageKey={}", email, storageKey);
        MedicalReport report = new MedicalReport();
        report.setPatient(patient);
        report.setDoctor(doctor);
        report.setOriginalFileName(storageService.safeFileName(file.getOriginalFilename()));
        report.setContentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        report.setSizeBytes(file.getSize());
        report.setStorageKey(storageKey);
        reportRepository.save(report);
        log.info("Report {} saved for patient {} id={}", report.getOriginalFileName(), patient.getEmail(), report.getId());
        return toResponse(report);
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> list(String email) {
        log.debug("Listing reports for user {}", email);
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
    public List<ReportResponse> listByPatientId(String requesterEmail, Long patientId) {
        log.debug("User {} requesting reports for patientId={}", requesterEmail, patientId);
        AppUser requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        userRepository.findById((long) patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
        boolean allowed = requester.getRole() == Role.ADMIN || requester.getRole() == Role.DOCTOR || requester.getId().equals(patientId);
        if (!allowed) {
            throw new AccessDeniedException("You cannot access these reports");
        }
        java.util.List<MedicalReport> reports = reportRepository.findByPatientIdOrderByUploadedAtDesc(patientId);
        return reports.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DownloadReportResponse download(String email, Long reportId) {
        log.debug("User {} requested download url for reportId={}", email, reportId);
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
        log.debug("Checking access for user {} to reportId={}", email, reportId);
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        MedicalReport report = reportRepository.findById((long) reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found"));
        boolean allowed = user.getRole() == Role.ADMIN
                || report.getPatient().getEmail().equals(email)
                || (report.getDoctor() != null && report.getDoctor().getEmail().equals(email));
        if (!allowed) {
            log.warn("Access denied for user {} to report {}", email, reportId);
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
