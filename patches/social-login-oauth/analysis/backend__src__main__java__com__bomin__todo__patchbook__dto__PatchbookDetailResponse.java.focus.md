## Segment 1 (L1-L38)

```
package com.bomin.todo.patchbook.dto;

import java.util.List;
import java.util.Map;

public class PatchbookDetailResponse {
    // [PATCH:insurance-premium-period-sheet] detail DTO for patchbook UI
    private final Map<String, Object> manifest;
    private final String summary;
    private final String applyGuide;
    private final String fileList;
    private final String diff;
    private final List<PatchbookFileEntry> files;
    // [PATCH:social-login-oauth] analysis files for interpretation tab
    private final List<PatchbookFileEntry> analysis;

    public PatchbookDetailResponse(
            Map<String, Object> manifest,
            String summary,
            String applyGuide,
            String fileList,
            String diff,
            List<PatchbookFileEntry> files,
            List<PatchbookFileEntry> analysis
    ) {
        this.manifest = manifest;
        this.summary = summary;
        this.applyGuide = applyGuide;
        this.fileList = fileList;
        this.diff = diff;
        this.files = files;
        this.analysis = analysis;
    }

    public Map<String, Object> getManifest() {
        return manifest;
    }

```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.

## Segment 2 (L52-L63)

```
        return diff;
    }

    public List<PatchbookFileEntry> getFiles() {
        return files;
    }

    public List<PatchbookFileEntry> getAnalysis() {
        return analysis;
    }
}

```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.
