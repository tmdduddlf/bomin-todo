package com.bomin.todo.patchbook;

import com.bomin.todo.patchbook.dto.PatchbookDetailResponse;
import com.bomin.todo.patchbook.dto.PatchbookFileEntry;
import com.bomin.todo.patchbook.dto.PatchbookListItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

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

        List<PatchbookListItem> items = new ArrayList<>();
        try (DirectoryStream<Path> paths = Files.newDirectoryStream(root)) {
            for (Path path : paths) {
                if (!Files.isDirectory(path)) {
                    continue;
                }
                PatchbookListItem item = readListItem(path);
                if (item != null) {
                    items.add(item);
                }
            }
        }
        items.sort(new Comparator<PatchbookListItem>() {
            @Override
            public int compare(PatchbookListItem left, PatchbookListItem right) {
                String leftDate = left == null ? null : left.getDate();
                String rightDate = right == null ? null : right.getDate();
                if (leftDate == null && rightDate == null) {
                    return 0;
                }
                if (leftDate == null) {
                    return 1;
                }
                if (rightDate == null) {
                    return -1;
                }
                return rightDate.compareTo(leftDate);
            }
        });
        return items;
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

    private PatchbookListItem readListItem(Path patchDir) {
        try {
            Map<String, Object> manifest = readManifest(patchDir);
            return new PatchbookListItem(
                    String.valueOf(manifest.getOrDefault("slug", patchDir.getFileName().toString())),
                    String.valueOf(manifest.getOrDefault("display_title", "")),
                    String.valueOf(manifest.getOrDefault("title", "")),
                    String.valueOf(manifest.getOrDefault("request", "")),
                    String.valueOf(manifest.getOrDefault("date", "")),
                    toStringList(manifest.get("tags")),
                    String.valueOf(manifest.getOrDefault("demo_route", ""))
            );
        } catch (IOException ex) {
            return null;
        }
    }

    private Map<String, Object> readManifest(Path patchDir) throws IOException {
        Path manifestPath = patchDir.resolve("manifest.json");
        byte[] bytes = Files.readAllBytes(manifestPath);
        return objectMapper.readValue(bytes, new TypeReference<Map<String, Object>>() {});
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
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) throws IOException {
                if (attrs != null && attrs.isRegularFile()) {
                    String relative = root.relativize(path).toString().replace("\\", "/");
                    files.add(new PatchbookFileEntry(relative, Files.readString(path, StandardCharsets.UTF_8)));
                }
                return FileVisitResult.CONTINUE;
            }
        });
        return files;
    }

    private List<String> toStringList(Object value) {
        if (value instanceof List<?>) {
            List<?> list = (List<?>) value;
            List<String> output = new ArrayList<>();
            for (Object entry : list) {
                output.add(String.valueOf(entry));
            }
            return output;
        }
        return Collections.emptyList();
    }
}
