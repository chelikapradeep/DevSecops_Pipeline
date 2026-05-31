package com.healthcare.report;

import com.healthcare.report.dto.ReportResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@Validated
@Tag(name = "Reports", description = "Upload and list medical reports")
public class ReportApiController {

    private final ReportService reportService;

    public ReportApiController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "Upload a medical report (PDF/Image)")
    @PostMapping(value = "/upload-report", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ReportResponse uploadReport(
            @RequestParam("file") @NotNull MultipartFile file,
            @RequestParam(value = "doctorId", required = false) Long doctorId,
            Authentication authentication
    ) {
        return reportService.upload(authentication.getName(), file, doctorId);
    }

    @Operation(summary = "List reports for a patient")
    @GetMapping("/reports/{patientId}")
    public List<ReportResponse> reportsForPatient(@PathVariable Long patientId, Authentication authentication) {
        return reportService.listByPatientId(authentication.getName(), patientId);
    }
}
