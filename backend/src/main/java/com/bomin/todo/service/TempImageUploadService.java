package com.bomin.todo.service;

import com.bomin.todo.dto.TempImageUploadFailure;
import com.bomin.todo.dto.TempImageUploadItem;
import com.bomin.todo.dto.TempImageUploadResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class TempImageUploadService {
    private static final int MAX_FILES = 20;
    private static final long MAX_FILE_SIZE = 10L * 1024L * 1024L;
    private static final long MAX_TOTAL_SIZE = 50L * 1024L * 1024L;
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Map<String, String> ALLOWED_TYPES = new HashMap<>();

    static {
        ALLOWED_TYPES.put("image/png", ".png");
        ALLOWED_TYPES.put("image/jpeg", ".jpg");
        ALLOWED_TYPES.put("image/jpg", ".jpg");
        ALLOWED_TYPES.put("image/webp", ".webp");
        ALLOWED_TYPES.put("image/gif", ".gif");
    }

    public TempImageUploadResponse store(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Files are required");
        }
        TempImageUploadResponse response = new TempImageUploadResponse();
        response.setFailures(new ArrayList<>());
        response.setItems(new ArrayList<>());

        if (files.size() > MAX_FILES) {
            for (MultipartFile file : files) {
                response.getFailures().add(buildFailure(file, "최대 20장까지 업로드할 수 있습니다."));
            }
            response.setTempDirAbsolutePath(resolveTempDir().toAbsolutePath().toString());
            return response;
        }

        long totalSize = files.stream().mapToLong(MultipartFile::getSize).sum();
        if (totalSize > MAX_TOTAL_SIZE) {
            for (MultipartFile file : files) {
                response.getFailures().add(buildFailure(file, "총 업로드 용량(50MB)을 초과했습니다."));
            }
            response.setTempDirAbsolutePath(resolveTempDir().toAbsolutePath().toString());
            return response;
        }

        Path targetDir = resolveTempDir();
        response.setTempDirAbsolutePath(targetDir.toAbsolutePath().toString());
        Set<String> seenKeys = new HashSet<>();

        for (MultipartFile file : files) {
            String originalName = sanitizeFilename(file.getOriginalFilename());
            String key = originalName + ":" + file.getSize();
            if (seenKeys.contains(key)) {
                response.getFailures().add(buildFailure(file, "중복 파일은 제외되었습니다."));
                continue;
            }
            seenKeys.add(key);

            String failureReason = validate(file);
            if (failureReason != null) {
                response.getFailures().add(buildFailure(file, failureReason));
                continue;
            }

            String extension = resolveExtension(originalName, file.getContentType());
            String baseName = stripExtension(originalName);
            String safeBaseName = sanitizeFilename(baseName);
            String filename = buildUniqueName(safeBaseName, extension);
            Path target = targetDir.resolve(filename);
            try {
                file.transferTo(target);
            } catch (IOException ex) {
                response.getFailures().add(buildFailure(file, "파일 저장에 실패했습니다."));
                continue;
            }

            TempImageUploadItem item = new TempImageUploadItem();
            item.setOriginalName(originalName);
            item.setSavedName(filename);
            item.setAbsolutePath(target.toAbsolutePath().toString());
            item.setSize(file.getSize());
            item.setMimeType(file.getContentType());
            response.getItems().add(item);
        }

        return response;
    }

    private Path resolveTempDir() {
        String userHome = System.getProperty("user.home");
        if (userHome == null || userHome.isBlank()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "User home not available");
        }
        Path downloads = Paths.get(userHome, "Downloads");
        Path tempDir = downloads.resolve("temp");
        try {
            Files.createDirectories(tempDir);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Temp directory create failed", ex);
        }
        return tempDir;
    }

    private String validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "빈 파일은 업로드할 수 없습니다.";
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.containsKey(contentType.toLowerCase(Locale.ROOT))) {
            return "지원하지 않는 이미지 형식입니다.";
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            return "파일당 최대 10MB까지 업로드할 수 있습니다.";
        }
        return null;
    }

    private TempImageUploadFailure buildFailure(MultipartFile file, String reason) {
        TempImageUploadFailure failure = new TempImageUploadFailure();
        failure.setOriginalName(sanitizeFilename(file != null ? file.getOriginalFilename() : null));
        failure.setSize(file != null ? file.getSize() : 0);
        failure.setMimeType(file != null ? file.getContentType() : null);
        failure.setReason(reason);
        return failure;
    }

    private String sanitizeFilename(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "image";
        }
        String base = Paths.get(name).getFileName().toString();
        return base.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String resolveExtension(String originalName, String contentType) {
        String ext = extractExtension(originalName);
        if (!ext.isEmpty()) {
            return ext;
        }
        if (contentType != null) {
            String mapped = ALLOWED_TYPES.get(contentType.toLowerCase(Locale.ROOT));
            if (mapped != null) {
                return mapped;
            }
        }
        return "";
    }

    private String extractExtension(String name) {
        if (name == null) {
            return "";
        }
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex <= 0 || dotIndex == name.length() - 1) {
            return "";
        }
        return name.substring(dotIndex).toLowerCase(Locale.ROOT);
    }

    private String stripExtension(String name) {
        if (name == null) {
            return "image";
        }
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex <= 0) {
            return name;
        }
        return name.substring(0, dotIndex);
    }

    private String buildUniqueName(String baseName, String extension) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String safeBase = baseName == null || baseName.isBlank() ? "image" : baseName;
        return safeBase + "-" + timestamp + "-" + uuid + extension;
    }
}
