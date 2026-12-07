package com.mahila.portal.service;

import com.mahila.portal.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> ALLOWED_DOC_EXTENSIONS = Set.of("jpg", "jpeg", "png", "pdf");

    private final Path rootUploadPath;
    private final long maxSizeBytes;

    public FileStorageService(
            @Value("${app.upload.dir:uploads}") String uploadDir,
            @Value("${app.upload.max-size-bytes:5242880}") long maxSizeBytes) {
        this.rootUploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxSizeBytes = maxSizeBytes;
        try {
            Files.createDirectories(this.rootUploadPath);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize upload directory", ex);
        }
    }

    public String storeImage(MultipartFile file, String subFolder) {
        return storeFile(file, subFolder, ALLOWED_IMAGE_EXTENSIONS);
    }

    public String storeDocument(MultipartFile file, String subFolder) {
        return storeFile(file, subFolder, ALLOWED_DOC_EXTENSIONS);
    }

    private String storeFile(MultipartFile file, String subFolder, Set<String> allowedExtensions) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file cannot be empty.");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BadRequestException("File exceeds maximum allowed size of 5 MB.");
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "file");
        String extension = extractExtension(originalFilename).toLowerCase();
        if (!allowedExtensions.contains(extension)) {
            throw new BadRequestException("Unsupported file type. Allowed types: " + allowedExtensions);
        }

        String safeFolder = subFolder.replaceAll("[^a-zA-Z0-9_-]", "");
        Path targetDir = rootUploadPath.resolve(safeFolder).normalize();
        if (!targetDir.startsWith(rootUploadPath)) {
            throw new BadRequestException("Invalid upload path.");
        }

        try {
            Files.createDirectories(targetDir);
            String storedFilename = UUID.randomUUID() + "." + extension;
            Path targetPath = targetDir.resolve(storedFilename).normalize();
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + safeFolder + "/" + storedFilename;
        } catch (IOException ex) {
            throw new BadRequestException("Failed to store file: " + ex.getMessage());
        }
    }

    private String extractExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot < 0 || lastDot == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDot + 1);
    }
}
