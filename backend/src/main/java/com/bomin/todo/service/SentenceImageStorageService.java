package com.bomin.todo.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.UUID;

@Service
public class SentenceImageStorageService {
    public static final String BASE_URL = "/sentence-images/";
    private static final String BASE_DIR = "data/sentence-images";
    private final Path rootPath;

    public SentenceImageStorageService() {
        this.rootPath = Paths.get(BASE_DIR);
        try {
            Files.createDirectories(rootPath);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Image storage init failed", ex);
        }
    }

    public StoredImage store(Long sentenceId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Empty image file");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image type");
        }
        String safeName = sanitizeFilename(file.getOriginalFilename());
        String extension = extractExtension(safeName);
        String filename = UUID.randomUUID() + extension;
        Path sentenceDir = rootPath.resolve(String.valueOf(sentenceId));
        try {
            Files.createDirectories(sentenceDir);
            Path target = sentenceDir.resolve(filename);
            file.transferTo(target);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Image save failed", ex);
        }
        String url = BASE_URL + sentenceId + "/" + filename;
        return new StoredImage(url);
    }

    public void deleteBySentenceId(Long sentenceId) {
        Path sentenceDir = rootPath.resolve(String.valueOf(sentenceId));
        if (!Files.exists(sentenceDir)) {
            return;
        }
        try {
            Files.walk(sentenceDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                            // Best-effort cleanup.
                        }
                    });
        } catch (IOException ignored) {
            // Best-effort cleanup.
        }
    }

    public void deleteByImageUrl(String imageUrl) {
        Path path = resolvePath(imageUrl);
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Best-effort cleanup.
        }
    }

    private Path resolvePath(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith(BASE_URL)) {
            return null;
        }
        String relative = imageUrl.substring(BASE_URL.length());
        Path path = rootPath.resolve(relative).normalize();
        if (!path.startsWith(rootPath)) {
            return null;
        }
        return path;
    }

    private String sanitizeFilename(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "image";
        }
        String base = Paths.get(name).getFileName().toString();
        return base.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String extractExtension(String name) {
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex <= 0 || dotIndex == name.length() - 1) {
            return "";
        }
        return name.substring(dotIndex);
    }

    public static class StoredImage {
        private final String imageUrl;

        public StoredImage(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public String getImageUrl() {
            return imageUrl;
        }
    }
}
