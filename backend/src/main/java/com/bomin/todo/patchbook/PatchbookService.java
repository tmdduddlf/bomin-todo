package com.bomin.todo.patchbook;

import com.bomin.todo.patchbook.dto.PatchbookDetailResponse;
import com.bomin.todo.patchbook.dto.PatchbookFileEntry;
import com.bomin.todo.patchbook.dto.PatchbookListItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class PatchbookService {
    // [PATCH:insurance-premium-period-sheet] read patch artifacts for closed-network handoff
    private final PatchbookProperties properties;
    private final ObjectMapper objectMapper;

    public PatchbookService(PatchbookProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public List<PatchbookListItem> listPatches() throws IOException {
        Path root = Path.of(properties.getRoot());
        if (!Files.exists(root)) {
            return Collections.emptyList();
        }

        try (Stream<Path> paths = Files.list(root)) {
            return paths
                    .filter(Files::isDirectory)
                    .map(this::readListItem)
                    .flatMap(Optional::stream)
                    .sorted(Comparator.comparing(PatchbookListItem::getDate, Comparator.nullsLast(String::compareTo)).reversed())
                    .collect(Collectors.toList());
        }
    }

    public PatchbookDetailResponse getDetail(String slug) throws IOException {
        Path base = Path.of(properties.getRoot()).resolve(slug);
        Map<String, Object> manifest = readManifest(base);
        String summary = readOptional(base.resolve("SUMMARY.md"));
        String applyGuide = readOptional(base.resolve("APPLY_GUIDE.md"));
        String fileList = readOptional(base.resolve("FILELIST.md"));
        String diff = readOptional(base.resolve("DIFF.patch"));
        List<PatchbookFileEntry> files = readFiles(base.resolve("src"));
        // [PATCH:social-login-oauth] include analysis artifacts for interpretation tab
        List<PatchbookFileEntry> analysis = readFiles(base.resolve("analysis"));

        return new PatchbookDetailResponse(manifest, summary, applyGuide, fileList, diff, files, analysis);
    }

    private Optional<PatchbookListItem> readListItem(Path patchDir) {
        try {
            Map<String, Object> manifest = readManifest(patchDir);
            return Optional.of(new PatchbookListItem(
                    String.valueOf(manifest.getOrDefault("slug", patchDir.getFileName().toString())),
                    String.valueOf(manifest.getOrDefault("display_title", "")),
                    String.valueOf(manifest.getOrDefault("title", "")),
                    String.valueOf(manifest.getOrDefault("request", "")),
                    String.valueOf(manifest.getOrDefault("date", "")),
                    toStringList(manifest.get("tags")),
                    String.valueOf(manifest.getOrDefault("demo_route", ""))
            ));
        } catch (IOException ex) {
            return Optional.empty();
        }
    }

    private Map<String, Object> readManifest(Path patchDir) throws IOException {
        Path manifestPath = patchDir.resolve("manifest.json");
        byte[] bytes = Files.readAllBytes(manifestPath);
        return objectMapper.readValue(bytes, new TypeReference<>() {});
    }

    private String readOptional(Path path) throws IOException {
        if (!Files.exists(path)) {
            return "";
        }
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    private List<PatchbookFileEntry> readFiles(Path root) throws IOException {
        if (!Files.exists(root)) {
            return Collections.emptyList();
        }
        List<PatchbookFileEntry> files = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.filter(Files::isRegularFile).toList()) {
                String relative = root.relativize(path).toString().replace("\\", "/");
                files.add(new PatchbookFileEntry(relative, Files.readString(path, StandardCharsets.UTF_8)));
            }
        }
        return files;
    }

    private List<String> toStringList(Object value) {
        if (value instanceof List<?> list) {
            return list.stream().map(String::valueOf).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
