package com.healthcare.report.dto;

import java.time.Instant;

public record ReportResponse(
        Long id,
        Long patientId,
        String patientName,
        Long doctorId,
        String doctorName,
        String originalFileName,
        String contentType,
        long sizeBytes,
        Instant uploadedAt
) {
}
