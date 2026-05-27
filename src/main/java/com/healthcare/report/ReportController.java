package com.healthcare.report;

import com.healthcare.report.dto.DownloadReportResponse;
import com.healthcare.report.dto.ReportResponse;
import jakarta.validation.constraints.NotNull;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;

@Validated
@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;
    private final ReportStorageService storageService;

    public ReportController(ReportService reportService, ReportStorageService storageService) {
        this.reportService = reportService;
        this.storageService = storageService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ReportResponse upload(
            @RequestParam("file") @NotNull MultipartFile file,
            @RequestParam(value = "doctorId", required = false) Long doctorId,
            Authentication authentication
    ) {
        return reportService.upload(authentication.getName(), file, doctorId);
    }

    @GetMapping("/list")
    List<ReportResponse> list(Authentication authentication) {
        return reportService.list(authentication.getName());
    }

    @GetMapping("/download/{reportId}")
    DownloadReportResponse download(@PathVariable Long reportId, Authentication authentication) {
        return reportService.download(authentication.getName(), reportId);
    }

    @GetMapping("/content/{reportId}")
    ResponseEntity<Resource> content(@PathVariable Long reportId, Authentication authentication) throws MalformedURLException {
        MedicalReport report = reportService.accessibleReport(authentication.getName(), reportId);
        if (storageService.isS3()) {
            throw new IllegalStateException("Use the signed S3 URL returned by /reports/download/{reportId}");
        }
        Path path = storageService.localPath(report.getStorageKey());
        @SuppressWarnings("null")
        java.net.URI uri = path.toUri();
        Resource resource = new UrlResource(uri);
        if (!resource.exists() || !resource.isReadable()) {
            throw new IllegalStateException("Report file is not available");
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(report.getContentType() == null ? "application/octet-stream" : report.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(report.getOriginalFileName())
                        .build()
                        .toString())
                .body(resource);
    }
}
