package com.healthcare.report;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class ReportStorageService {

    private static final Pattern UNSAFE_FILE_NAME_CHARS = Pattern.compile("[^a-zA-Z0-9._-]");

    private final String storageMode;
    private final Path localDir;
    private final String bucketName;
    private final Duration signedUrlDuration;

    public ReportStorageService(
            @Value("${app.reports.storage-mode}") String storageMode,
            @Value("${app.reports.local-dir}") String localDir,
            @Value("${app.reports.s3-bucket}") String bucketName,
            @Value("${app.reports.signed-url-minutes}") long signedUrlMinutes
    ) {
        this.storageMode = storageMode;
        this.localDir = Path.of(localDir);
        this.bucketName = bucketName;
        this.signedUrlDuration = Duration.ofMinutes(signedUrlMinutes);
    }

    public String upload(MultipartFile file) {
        String safeName = safeFileName(file.getOriginalFilename());
        String key = "reports/" + UUID.randomUUID() + "-" + safeName;
        try {
            if (isS3()) {
                uploadToS3(file, key);
            } else {
                uploadToLocal(file, key);
            }
            return key;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to store report");
        }
    }

    public URL signedDownloadUrl(String storageKey) {
        if (!isS3()) {
            throw new IllegalStateException("Signed URLs are available only for S3 storage");
        }
        try (S3Presigner presigner = S3Presigner.create()) {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(storageKey)
                    .build();
            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(signedUrlDuration)
                    .getObjectRequest(getObjectRequest)
                    .build();
            return presigner.presignGetObject(presignRequest).url();
        }
    }

    public Path localPath(String storageKey) {
        Path root = localDir.toAbsolutePath().normalize();
        Path filePath = root.resolve(storageKey).normalize();
        if (!filePath.startsWith(root)) {
            throw new AccessDeniedException("Invalid report path");
        }
        return filePath;
    }

    public boolean isS3() {
        return "s3".equalsIgnoreCase(storageMode);
    }

    public String safeFileName(String originalFileName) {
        String fileName = originalFileName == null || originalFileName.isBlank()
                ? "report"
                : Path.of(originalFileName).getFileName().toString();
        String safeName = UNSAFE_FILE_NAME_CHARS.matcher(fileName).replaceAll("_");
        return safeName.isBlank() ? "report" : safeName;
    }

    public Duration signedUrlDuration() {
        return signedUrlDuration;
    }

    public void validateStorageConfiguration() {
        if (isS3()) {
            if (bucketName == null || bucketName.isBlank()) {
                throw new IllegalStateException("REPORT_S3_BUCKET is required when REPORT_STORAGE_MODE=s3");
            }
            return;
        }
        try {
            Files.createDirectories(localDir.toAbsolutePath().normalize());
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to create local report storage directory");
        }
    }

    private void uploadToS3(MultipartFile file, String key) throws IOException {
        if (bucketName == null || bucketName.isBlank()) {
            throw new IllegalStateException("REPORT_S3_BUCKET is required for S3 storage");
        }
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(file.getContentType())
                .build();
        try (S3Client s3Client = S3Client.create()) {
            s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));
        }
    }

    private void uploadToLocal(MultipartFile file, String key) throws IOException {
        Path target = localPath(key);
        Files.createDirectories(target.getParent());
        file.transferTo(target);
    }
}
