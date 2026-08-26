package com.sportlink.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class MediaStorageService {
    private static final long MAX_FILE_SIZE = 50L * 1024 * 1024;
    private static final Set<String> ALLOWED_PREFIXES = Set.of("image/", "video/");

    private final Path uploadRoot;

    public MediaStorageService(@Value("${sportlink.upload-dir:./uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadRoot);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload directory", e);
        }
    }

    public String store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Uploaded file is empty");
        if (file.getSize() > MAX_FILE_SIZE) throw new IllegalArgumentException("Maximum file size is 50 MB");
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (ALLOWED_PREFIXES.stream().noneMatch(contentType::startsWith)) {
            throw new IllegalArgumentException("Only image and video uploads are supported");
        }

        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) ext = original.substring(dot).replaceAll("[^a-zA-Z0-9.]", "");
        String safeFolder = folder.replaceAll("[^a-zA-Z0-9_-]", "");
        Path folderPath = uploadRoot.resolve(safeFolder).normalize();
        if (!folderPath.startsWith(uploadRoot)) throw new IllegalArgumentException("Invalid upload folder");
        try {
            Files.createDirectories(folderPath);
            String stored = UUID.randomUUID() + ext;
            Path destination = folderPath.resolve(stored).normalize();
            if (!destination.startsWith(uploadRoot)) throw new IllegalArgumentException("Invalid upload path");
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            return "/api/uploads/" + safeFolder + "/" + stored;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store uploaded file", e);
        }
    }

    public ResourceFile load(String folder, String filename) {
        Path path = uploadRoot.resolve(folder).resolve(filename).normalize();
        if (!path.startsWith(uploadRoot)) throw new IllegalArgumentException("Invalid file path");
        if (!Files.exists(path)) throw new IllegalArgumentException("File not found");
        try {
            return new ResourceFile(path, Files.probeContentType(path));
        } catch (IOException e) {
            throw new IllegalStateException("Could not inspect stored file", e);
        }
    }

    public record ResourceFile(Path path, String contentType) {}
}
