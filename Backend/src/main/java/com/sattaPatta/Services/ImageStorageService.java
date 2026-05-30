package com.sattaPatta.Services;

import com.sattaPatta.Config.MinioStorageProperties;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImageStorageService {

    private static final String UPLOAD_DIR = "src/main/resources/static/images/uploads";

    private final MinioClient minioClient;
    private final MinioStorageProperties properties;

    public String storeImage(MultipartFile file, String folder, String baseName) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        validateImage(file.getContentType());

        String objectKey = normalizeFolder(folder) + sanitizeBaseName(baseName) + extensionOf(file.getOriginalFilename());
        try (InputStream inputStream = file.getInputStream()) {
            ensureBucket();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .contentType(file.getContentType())
                    .stream(inputStream, file.getSize(), -1)
                    .build());
            return objectKey;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to store image. Please try again.", ex);
        }
    }

    public String storeImage(MultipartFile file, String folder) {
        return storeImage(file, folder, UUID.randomUUID().toString());
    }

    public String presignedUrl(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            return null;
        }
        if (isPublicUrl(objectKey) || objectKey.startsWith("/images/")) {
            return objectKey;
        }
        try {
            MinioClient presignClient = MinioClient.builder()
                    .endpoint(normalizeEndpoint(properties.effectivePublicEndpoint()))
                    .credentials(properties.getAccessKey(), properties.getSecretKey())
                    .region(properties.getRegion())
                    .build();
            return presignClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .expiry(properties.getPresignedExpirySeconds())
                    .build());
        } catch (Exception ex) {
            log.warn("Unable to generate MinIO presigned URL for object '{}': {}", objectKey, ex.getMessage());
            throw new IllegalStateException("Unable to generate image URL. Please try again.", ex);
        }
    }

    public String resolveImageUrl(String storedValue, String fallback) {
        if (storedValue == null || storedValue.isBlank()) {
            return fallback;
        }
        return presignedUrl(storedValue);
    }

    public String resolveProductImageUrl(String storedValue) {
        return resolveProductImageUrl(storedValue, "/images/product-01.jpg");
    }

    public String resolveProductImageUrl(String storedValue, String fallback) {
        if (storedValue == null || storedValue.isBlank()) {
            return fallback;
        }
        if (isPublicUrl(storedValue) || storedValue.startsWith("/images/")) {
            return storedValue;
        }
        if (!storedValue.contains("/")) {
            return "/images/uploads/" + storedValue;
        }
        return presignedUrl(storedValue);
    }

    public void deleteObjectIfManaged(String storedValue) {
        if (!isManagedObjectKey(storedValue)) {
            return;
        }
        try {
            ensureBucket();
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(storedValue)
                    .build());
        } catch (Exception ignored) {
            // Image cleanup should not block the user-facing update.
        }
    }

    public String migrateImageReference(String currentValue, String targetObjectKey, String fallbackStaticPath) {
        if (isManagedObjectKey(currentValue)) {
            return currentValue;
        }

        String source = (currentValue == null || currentValue.isBlank()) ? fallbackStaticPath : currentValue;
        if (source == null || source.isBlank() || isPublicUrl(source)) {
            return currentValue;
        }

        try (InputStream inputStream = openLocalImage(source)) {
            ensureBucket();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(targetObjectKey)
                    .contentType(contentTypeFor(targetObjectKey))
                    .stream(inputStream, -1, 10 * 1024 * 1024)
                    .build());
            return targetObjectKey;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to migrate image " + source + " to MinIO.", ex);
        }
    }

    public String migrateUploadedFileName(String fileName, String targetObjectKey) {
        if (fileName == null || fileName.isBlank() || isPublicUrl(fileName) || fileName.startsWith("/images/")) {
            return fileName;
        }
        if (fileName.contains("/")) {
            return fileName;
        }

        Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR, fileName);
        if (!Files.exists(uploadPath)) {
            return fileName;
        }

        try (InputStream inputStream = Files.newInputStream(uploadPath)) {
            ensureBucket();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(targetObjectKey)
                    .contentType(contentTypeFor(fileName))
                    .stream(inputStream, Files.size(uploadPath), -1)
                    .build());
            return targetObjectKey;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to migrate uploaded image " + fileName + " to MinIO.", ex);
        }
    }

    public boolean isManagedObjectKey(String value) {
        return value != null && !value.isBlank() && value.contains("/") && !isPublicUrl(value) && !value.startsWith("/images/");
    }

    private void ensureBucket() throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                .bucket(properties.getBucket())
                .build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder()
                    .bucket(properties.getBucket())
                    .build());
        }
    }

    private InputStream openLocalImage(String imagePath) throws IOException {
        String normalized = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
        ClassPathResource classPathResource = new ClassPathResource("static/" + normalized);
        if (classPathResource.exists()) {
            return classPathResource.getInputStream();
        }

        if (normalized.startsWith("images/uploads/")) {
            String fileName = normalized.substring("images/uploads/".length());
            Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR, fileName);
            if (Files.exists(uploadPath)) {
                return Files.newInputStream(uploadPath);
            }
        }

        throw new IOException("Local image not found: " + imagePath);
    }

    private void validateImage(String contentType) {
        if (contentType == null || !contentType.toLowerCase(Locale.ENGLISH).startsWith("image/")) {
            throw new IllegalArgumentException("Only image uploads are allowed");
        }
    }

    private String normalizeFolder(String folder) {
        String normalized = folder == null ? "" : folder.trim().replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        return normalized.endsWith("/") ? normalized : normalized + "/";
    }

    private String sanitizeBaseName(String baseName) {
        String sanitized = baseName == null ? "" : baseName.replaceAll("[^A-Za-z0-9_-]", "-");
        return sanitized.isBlank() ? UUID.randomUUID().toString() : sanitized;
    }

    private String extensionOf(String originalName) {
        if (originalName == null || !originalName.contains(".")) {
            return "";
        }
        return originalName.substring(originalName.lastIndexOf(".")).toLowerCase(Locale.ENGLISH);
    }

    private String contentTypeFor(String objectKey) {
        String lower = objectKey.toLowerCase(Locale.ENGLISH);
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".gif")) {
            return "image/gif";
        }
        return "image/jpeg";
    }

    private boolean isPublicUrl(String value) {
        return value.startsWith("http://") || value.startsWith("https://");
    }

    private String normalizeEndpoint(String endpoint) {
        if (endpoint == null || endpoint.isBlank()) {
            return endpoint;
        }
        if (endpoint.startsWith("http://") || endpoint.startsWith("https://")) {
            return endpoint;
        }
        return "http://" + endpoint;
    }
}
