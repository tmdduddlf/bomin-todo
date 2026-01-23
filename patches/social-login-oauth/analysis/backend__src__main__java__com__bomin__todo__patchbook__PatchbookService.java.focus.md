## Segment 1 (L1-L11)

```
package com.bomin.todo.patchbook;

import com.bomin.todo.patchbook.dto.PatchbookDetailResponse;
import com.bomin.todo.patchbook.dto.PatchbookFileEntry;
import com.bomin.todo.patchbook.dto.PatchbookListItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 2 (L21-L40)

```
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
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 3 (L42-L80)

```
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

```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.

## Segment 4 (L91-L108)

```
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
```

설명: 핵심 흐름을 구성하는 로직입니다.
