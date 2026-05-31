package com.healthcare.report.dto;

import java.time.Instant;

public record DownloadReportResponse(
        Long reportId,
        String fileName,
        String downloadUrl,
        Instant expiresAt
) {
}
