package com.healthcare.report;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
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

    private static final Logger log = LoggerFactory.getLogger(ReportStorageService.class);

    private static final Pattern UNSAFE_FILE_NAME_CHARS = Pattern.compile("[^a-zA-Z0-9._-]");

    private final String storageMode;
    private final Path localDir;
    private final String bucketName;
    private final String s3Endpoint;
    private final Duration signedUrlDuration;
    private volatile boolean s3Enabled = false;

    public ReportStorageService(
            @Value("${app.reports.storage-mode}") String storageMode,
            @Value("${app.reports.local-dir}") String localDir,
            @Value("${app.reports.s3-bucket}") String bucketName,
            @Value("${app.reports.s3-endpoint:}") String s3Endpoint,
            @Value("${app.reports.signed-url-minutes}") long signedUrlMinutes
    ) {
        this.storageMode = storageMode;
        this.localDir = Path.of(localDir);
        this.bucketName = bucketName;
        this.s3Endpoint = s3Endpoint == null ? "" : s3Endpoint.trim();
        this.signedUrlDuration = Duration.ofMinutes(signedUrlMinutes);
    }

    public String upload(MultipartFile file) {
        validateContentTypeOrExtension(file);
        String safeName = safeFileName(file.getOriginalFilename());
        String key = "reports/" + UUID.randomUUID() + "-" + safeName;
        try {
            if (isS3()) {
                log.info("Uploading report {} to S3 bucket {} with key {}", safeName, bucketName, key);
                uploadToS3(file, key);
                log.debug("Uploaded to S3: {}", key);
            } else {
                log.info("Saving report {} to local dir {} with key {}", safeName, localDir, key);
                uploadToLocal(file, key);
                log.debug("Saved locally: {}", key);
            }
            return key;
        } catch (IOException ex) {
            log.error("Failed to store report {}: {}", safeName, ex.getMessage(), ex);
            throw new IllegalStateException("Unable to store report");
        }
    }

    private void validateContentTypeOrExtension(MultipartFile file) {
        String contentType = file.getContentType();
        String original = file.getOriginalFilename();
        if (contentType != null) {
            String ct = contentType.toLowerCase();
            if (ct.equals("application/pdf") || ct.equals("image/png") || ct.equals("image/jpeg")) {
                return;
            }
        }
        // fallback to file extension check
        if (original != null) {
            String lower = original.toLowerCase();
            if (lower.endsWith(".pdf") || lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
                return;
            }
        }
        throw new IllegalArgumentException("Unsupported file type. Allowed: PDF, PNG, JPG, JPEG");
    }

    public URL signedDownloadUrl(String storageKey) {
        if (!isS3()) {
            throw new IllegalStateException("Signed URLs are available only for S3 storage");
        }
        S3Presigner.Builder presignerBuilder = S3Presigner.builder()
                .credentialsProvider(DefaultCredentialsProvider.create());
        String regionEnv = System.getenv("AWS_REGION");
        Region region = (regionEnv == null || regionEnv.isBlank()) ? Region.US_EAST_1 : Region.of(regionEnv);
        presignerBuilder.region(region);
        if (!s3Endpoint.isBlank()) {
            presignerBuilder.endpointOverride(java.net.URI.create(s3Endpoint));
        }
        try (S3Presigner presigner = presignerBuilder.build()) {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(storageKey)
                    .build();
            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(signedUrlDuration)
                    .getObjectRequest(getObjectRequest)
                    .build();
            URL url = presigner.presignGetObject(presignRequest).url();
            log.debug("Generated signed URL for {} (expires in {} seconds)", storageKey, signedUrlDuration.getSeconds());
            return url;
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
        return "s3".equalsIgnoreCase(storageMode) && s3Enabled;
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
        if ("s3".equalsIgnoreCase(storageMode)) {
            if (bucketName == null || bucketName.isBlank()) {
                log.warn("S3 storage requested but no bucket configured; falling back to local storage");
            } else {
                // attempt to create bucket if it does not exist (works for AWS S3 and MinIO)
                try {
                    S3ClientBuilder builder = S3Client.builder()
                            .credentialsProvider(DefaultCredentialsProvider.create());
                    String regionEnv = System.getenv("AWS_REGION");
                    Region region = (regionEnv == null || regionEnv.isBlank()) ? Region.US_EAST_1 : Region.of(regionEnv);
                    builder.region(region);
                    if (!s3Endpoint.isBlank()) {
                        builder.endpointOverride(java.net.URI.create(s3Endpoint));
                        builder.serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build());
                    }
                    try (S3Client s3 = builder.build()) {
                        try {
                            s3.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
                            log.info("S3 bucket {} exists and is reachable", bucketName);
                        } catch (NoSuchBucketException nsb) {
                            log.info("S3 bucket {} not found, creating...", bucketName);
                            s3.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
                            log.info("S3 bucket {} created", bucketName);
                        }
                        s3Enabled = true;
                    }
                } catch (Exception ex) {
                    log.warn("S3 not available or bucket validation failed ({}). Falling back to local storage. Error: {}", bucketName, ex.getMessage());
                    s3Enabled = false;
                }
            }
            if (!s3Enabled) {
                try {
                    Files.createDirectories(localDir.toAbsolutePath().normalize());
                } catch (IOException ex) {
                    throw new IllegalStateException("Unable to create local report storage directory");
                }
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
        S3ClientBuilder builder = S3Client.builder()
                .credentialsProvider(DefaultCredentialsProvider.create());
        String regionEnv = System.getenv("AWS_REGION");
        Region region = (regionEnv == null || regionEnv.isBlank()) ? Region.US_EAST_1 : Region.of(regionEnv);
        builder.region(region);
        if (!s3Endpoint.isBlank()) {
            builder.endpointOverride(java.net.URI.create(s3Endpoint));
            builder.serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build());
        }
        try (S3Client s3Client = builder.build()) {
            s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));
        } catch (Exception ex) {
            log.error("S3 upload failed for key {}: {}", key, ex.getMessage(), ex);
            throw ex;
        }
    }

    private void uploadToLocal(MultipartFile file, String key) throws IOException {
        Path target = localPath(key);
        Files.createDirectories(target.getParent());
        try {
            file.transferTo(target);
        } catch (IOException ex) {
            log.error("Local file save failed for {}: {}", target, ex.getMessage(), ex);
            throw ex;
        }
    }
}
