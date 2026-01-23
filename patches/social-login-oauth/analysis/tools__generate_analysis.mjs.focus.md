## Segment 1 (L1-L30)

```
// [PATCH:social-login-oauth] auto-generate analysis files for patchbook interpretation tab
import fs from "node:fs";
import path from "node:path";

const [patchRoot, ...files] = process.argv.slice(2);

if (!patchRoot || files.length === 0) {
  console.error("Usage: node tools/generate_analysis.mjs <patchRoot> <file...>");
  process.exit(1);
}

const analysisDir = path.join(patchRoot, "analysis");
fs.mkdirSync(analysisDir, { recursive: true });

const toAnalysisName = (filePath, suffix) => {
  const encoded = filePath.replace(/[\\/]/g, "__");
  return `${encoded}.${suffix}.md`;
};

const describeLine = (line) => {
  const trimmed = line.trim();
  if (!trimmed) return "blank line";
  if (trimmed.startsWith("import ")) return "import statement";
  if (trimmed.startsWith("export ")) return "export statement";
  if (trimmed.startsWith("package ")) return "package declaration";
  if (trimmed.startsWith("public ") || trimmed.startsWith("private ") || trimmed.startsWith("class ")) {
    return `declaration: ${trimmed}`;
  }
  if (trimmed.startsWith("const ") || trimmed.startsWith("let ") || trimmed.startsWith("var ")) {
    return `variable definition: ${trimmed}`;
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 2 (L36-L59)

```
};

const keywords = [
  "login",
  "callback",
  "mock",
  "redirect",
  "session",
  "state",
  "oauth",
  "auth",
  "token",
  "user",
  "analysis",
  "patchbook",
  "route",
  "fetch",
  "copy",
];

const analyzeFocus = (lines) => {
  const hits = [];
  lines.forEach((line, idx) => {
    const lower = line.toLowerCase();
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 3 (L83-L102)

```
    const snippet = lines.slice(segment.start, segment.end + 1).join("\n");
    const reason = lines.slice(segment.start, segment.end + 1).join(" ").toLowerCase();
    let explanation = "핵심 흐름을 구성하는 로직입니다.";
    if (reason.includes("state")) {
      explanation = "OAuth state를 검증해 CSRF를 방지하는 구간입니다.";
    } else if (reason.includes("session")) {
      explanation = "세션에 로그인 상태를 저장하거나 해제하는 구간입니다.";
    } else if (reason.includes("redirect")) {
      explanation = "로그인 성공/실패 후 리다이렉트를 제어하는 구간입니다.";
    } else if (reason.includes("mock")) {
      explanation = "Mock 모드에서 가짜 로그인 흐름을 만드는 구간입니다.";
    } else if (reason.includes("analysis")) {
      explanation = "해석 탭/분석 파일을 노출하는 구간입니다.";
    } else if (reason.includes("fetch") || reason.includes("token")) {
      explanation = "외부 API 호출 또는 토큰 교환 처리 구간입니다.";
    }
    return { ...segment, snippet, explanation };
  });
};

```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 4 (L118-L134)

```
    : "## Segment 1\n\n```\n(핵심 구간을 찾지 못했습니다)\n```\n\n설명: 자동 분석 기준에 맞는 키워드가 없어 기본 안내만 제공합니다.\n";

  const relative = filePath.replace(process.cwd() + path.sep, "").replace(/\\/g, "/");
  const lineName = toAnalysisName(relative, "line");
  const focusName = toAnalysisName(relative, "focus");

  fs.writeFileSync(path.join(analysisDir, lineName), lineOutput, "utf8");
  fs.writeFileSync(path.join(analysisDir, focusName), focusOutput, "utf8");

  summaryLines.push(`- ${relative} -> ${lineName}, ${focusName}`);
});

const indexBody = `# Analysis Index\n\n대상 파일 목록:\n${summaryLines.join("\n")}\n`;
fs.writeFileSync(path.join(analysisDir, "INDEX.md"), indexBody, "utf8");

console.log(`Analysis generated: ${analysisDir}`);

```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.
