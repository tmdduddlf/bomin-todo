## Segment 1 (L1-L34)

```
<template>
  <section class="panel patchbook-detail">
    <div v-if="state.loading" class="muted">불러오는 중...</div>
    <div v-else-if="state.error" class="alert error">
      <strong>불러오기 실패</strong>
      <div>{{ state.error }}</div>
      <button class="btn primary" @click="load">재시도</button>
      <details class="debug-panel" open>
        <summary>Debug info</summary>
        <pre>{{ debugPayload }}</pre>
      </details>
    </div>
    <div v-else-if="!state.detail" class="empty">상세 정보를 찾지 못했습니다.</div>
    <div v-else>
      <header class="patchbook-detail-header">
        <div>
          <h2>{{ displayTitle }}</h2>
          <div class="patchbook-meta">
            <span>{{ manifest.date }}</span>
            <span v-if="tags.length">{{ tags.join(", ") }}</span>
          </div>
        </div>
        <button class="btn primary demo-btn" @click="goDemo">구현 화면 보기</button>
      </header>

      <div
        ref="tabContainerRef"
        class="patchbook-tabs"
        :class="{ 'tabs-scroll': tabLayoutMode === 'scroll' }"
      >
        <button
          v-for="tab in tabs"
          :key="tab.key"
          class="tab"
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 2 (L41-L105)

```

      <details v-if="showTabDebug" class="debug-panel" open>
        <summary class="debug-summary">
          <button class="btn ghost debug-copy small" @click.stop="copyTabDebug($event)">
            Copy
          </button>
          <span>Tab Debug</span>
        </summary>
        <pre>{{ tabDebugPayload }}</pre>
      </details>

      <div class="patchbook-body">
        <pre v-if="currentTab === 'summary'">{{ state.detail.summary }}</pre>
        <pre v-else-if="currentTab === 'apply'">{{ state.detail.applyGuide }}</pre>
        <pre v-else-if="currentTab === 'filelist'">{{ state.detail.fileList }}</pre>
        <pre v-else-if="currentTab === 'diff'">{{ state.detail.diff }}</pre>
        <div v-else-if="currentTab === 'interpretation'" class="analysis">
          <div v-if="analysisIndex" class="analysis-section">
            <div class="analysis-header">
              <strong>INDEX</strong>
              <button class="btn ghost small" @click="copyAnalysis(analysisIndex, $event)">
                Copy
              </button>
            </div>
            <pre>{{ analysisIndex }}</pre>
          </div>
          <div v-if="analysisKeys.length" class="analysis-files">
            <div class="analysis-file-list">
              <button
                v-for="key in analysisKeys"
                :key="key"
                class="tab"
                :class="{ active: key === selectedAnalysisKey }"
                @click="selectedAnalysisKey = key"
              >
                <span class="tab-label">{{ key }}</span>
              </button>
            </div>
            <div class="analysis-section">
              <div class="analysis-header">
                <strong>Line-by-line</strong>
                <button class="btn ghost small" @click="copyAnalysis(lineAnalysis, $event)">
                  Copy
                </button>
              </div>
              <pre>{{ lineAnalysis }}</pre>
            </div>
            <div class="analysis-section">
              <div class="analysis-header">
                <strong>Focus</strong>
                <button class="btn ghost small" @click="copyAnalysis(focusAnalysis, $event)">
                  Copy
                </button>
              </div>
              <pre>{{ focusAnalysis }}</pre>
            </div>
          </div>
          <div v-if="!analysisIndex && analysisKeys.length === 0" class="muted">
            해석 결과물이 없습니다. patches/<code>&lt;slug&gt;</code>/analysis를 확인하세요.
          </div>
        </div>
        <div v-else-if="currentTab === 'highlights'" class="highlight-grid">
          <div class="highlight-intro">
            핵심 로직만 뽑아서 자연어 요약과 함께 강조합니다. 이 탭만 보면 전체 흐름을 빠르게 파악할 수 있습니다.
          </div>
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 3 (L113-L139)

```
          </article>
        </div>
        <div v-else>
          <div class="patchbook-files-actions">
            <button
              class="btn ghost small"
              :class="{ copied: copiedAll }"
              @click="copyAll($event)"
            >
              {{ copiedAll ? "Copied" : "Copy all" }}
            </button>
          </div>
          <div v-for="file in state.detail.files" :key="file.path" class="patchbook-file">
            <div class="patchbook-file-header">
              <span>{{ file.path }}</span>
              <button
                class="btn ghost small"
                :class="{ copied: copiedFilePath === file.path }"
                @click="copyFile(file, $event)"
              >
                {{ copiedFilePath === file.path ? "Copied" : "Copy file" }}
              </button>
            </div>
            <pre>{{ file.content }}</pre>
          </div>
        </div>
      </div>
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 4 (L158-L178)

```
<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, reactive, ref, watch } from "vue";
import {
  fetchPatchDetail,
  getPatchbookDebug,
  type PatchDetail,
  type PatchFileEntry,
} from "../../patchbook/api";
import { setPath } from "../../router";

// [PATCH:insurance-premium-period-sheet] patchbook detail view for copy-ready artifacts

const props = defineProps<{ slug: string }>();

const state = reactive<{ loading: boolean; error: string; detail: PatchDetail | null }>(
  {
    loading: false,
    error: "",
    detail: null,
  }
);
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 5 (L196-L205)

```
  }[]
>([]);

let copyTimer: number | undefined;
let toastCounter = 0;
let resizeObserver: ResizeObserver | null = null;

const tabs = [
  { key: "summary", label: "SUMMARY" },
  { key: "apply", label: "APPLY GUIDE" },
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 6 (L211-L233)

```
];

const load = async () => {
  state.loading = true;
  state.error = "";
  try {
    // [PATCH:insurance-premium-period-sheet] load patchbook detail
    state.detail = await fetchPatchDetail(props.slug);
  } catch (error) {
    state.error = error instanceof Error ? error.message : String(error);
    lastFailedAt.value = new Date().toISOString();
  } finally {
    state.loading = false;
  }
};

const manifest = computed(() => state.detail?.manifest ?? {});
const displayTitle = computed(() => String(manifest.value.display_title ?? ""));
const tags = computed(() => {
  const value = manifest.value.tags;
  return Array.isArray(value) ? value.map(String) : [];
});

```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 7 (L238-L249)

```
    path: window.location.pathname,
    href: window.location.href,
    origin: window.location.origin,
    userAgent: navigator.userAgent,
    online: navigator.onLine,
    transport: getPatchbookDebug(),
  };
  return JSON.stringify(payload, null, 2);
});

const tabDebugPayload = computed(() => JSON.stringify(tabMetrics.value, null, 2));

```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 8 (L314-L323)

```
    },
    tabs: tabsSnapshot,
  };
  console.info("[patchbook tabs] metrics", tabMetrics.value);
};

const escapeHtml = (value: string) =>
  value
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 9 (L328-L353)

```
const escapeRegExp = (value: string) => value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

const fileMap = computed(() => {
  const entries = state.detail?.files ?? [];
  return new Map(entries.map((file) => [file.path, file.content]));
});

// [PATCH:social-login-oauth] interpretation tab sources from analysis files
const analysisEntries = computed(() =>
  [...(state.detail?.analysis ?? [])].sort((a, b) => a.path.localeCompare(b.path))
);

const analysisIndex = computed(() => {
  const entry = analysisEntries.value.find((item) => item.path === "INDEX.md");
  return entry?.content ?? "";
});

const analysisMap = computed(() => {
  const map = new Map<string, { line?: string; focus?: string }>();
  for (const entry of analysisEntries.value) {
    if (entry.path === "INDEX.md") continue;
    const isLine = entry.path.endsWith(".line.md");
    const isFocus = entry.path.endsWith(".focus.md");
    if (!isLine && !isFocus) continue;
    const base = entry.path
      .replace(/\.line\.md$/, "")
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 10 (L361-L380)

```
  return map;
});

const analysisKeys = computed(() => Array.from(analysisMap.value.keys()));
const selectedAnalysisKey = ref("");

const lineAnalysis = computed(() => {
  if (!selectedAnalysisKey.value) return "";
  return analysisMap.value.get(selectedAnalysisKey.value)?.line ?? "";
});

const focusAnalysis = computed(() => {
  if (!selectedAnalysisKey.value) return "";
  return analysisMap.value.get(selectedAnalysisKey.value)?.focus ?? "";
});

const buildSnippet = (content: string, target: string, contextLines = 4) => {
  const lines = content.split("\n");
  const hitIndex = lines.findIndex((line) => line.includes(target));
  const start = hitIndex >= 0 ? Math.max(0, hitIndex - contextLines) : 0;
```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.

## Segment 11 (L406-L466)

```
  addItem(
    "frontend/src/api.ts",
    "API 기본 포트",
    "프론트의 기본 API 포트를 8080으로 고정해 patchbook 호출이 즉시 동작하도록 맞췄습니다.",
    "const defaultApiPort = \"8080\";"
  );
  addItem(
    "frontend/src/components/patchbook/PatchbookDetail.vue",
    "복사 성공/실패 토스트",
    "복사 성공 여부를 실제로 판정해 성공/실패 토스트와 버튼 상태를 갱신합니다.",
    "const copyText = async (text: string) => {"
  );
  addItem(
    "frontend/src/components/insurance/InsurancePremiumDemo.vue",
    "mock API 호출",
    "보험료 납입기간 목록은 mock API에서 가져오며 실패 시 에러 상태로 전환합니다.",
    "fetch(`${API_BASE}/api/mock/payment-periods`)"
  );
  addItem(
    "frontend/src/components/insurance/PaymentPeriodSheet.vue",
    "bottom sheet 상태 UI",
    "로딩/에러/빈값/성공 상태를 분리해 하단 시트가 실수 없이 동작합니다.",
    "state.status === 'error'"
  );
  addItem(
    "backend/src/main/java/com/bomin/todo/insurance/MockInsuranceController.java",
    "납입기간 mock API",
    "보험료 납입기간 선택 리스트를 목데이터로 내려주는 백엔드 엔드포인트입니다.",
    "@GetMapping(\"/payment-periods\")"
  );
  addItem(
    "backend/src/main/java/com/bomin/todo/patchbook/PatchbookController.java",
    "Patchbook API 노출",
    "패치 목록/상세를 제공하는 관리자용 API 엔드포인트입니다.",
    "@RequestMapping(\"/__patchbook\")"
  );
  addItem(
    "backend/src/main/java/com/bomin/todo/patchbook/PatchbookService.java",
    "패치 묶음 읽기",
    "manifest/SUMMARY/FILES 등 패치 묶음을 읽어 관리자 UI로 전달합니다.",
    "readManifest"
  );
  addItem(
    "backend/src/main/java/com/bomin/todo/config/WebConfig.java",
    "Patchbook CORS 허용",
    "관리자 페이지에서 patchbook API 호출이 차단되지 않도록 CORS를 열었습니다.",
    "registry.addMapping(\"/__patchbook/**\")"
  );

  return items;
});

const goDemo = () => {
  const route = String(manifest.value.demo_route ?? "");
  if (route) setPath(route);
};

const getToastPosition = (event?: MouseEvent) => {
  const fallbackX = window.innerWidth - 340;
  const fallbackY = window.innerHeight - 120;
  if (!event) {
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 12 (L490-L586)

```
  }, 2200);
};

const clearCopyState = () => {
  copiedAll.value = false;
  copiedFilePath.value = "";
  if (copyTimer) {
    window.clearTimeout(copyTimer);
    copyTimer = undefined;
  }
};

const setCopied = (path?: string) => {
  clearCopyState();
  if (path) {
    copiedFilePath.value = path;
  } else {
    copiedAll.value = true;
  }
  copyTimer = window.setTimeout(() => {
    clearCopyState();
  }, 1200);
};

const copyText = async (text: string) => {
  try {
    await navigator.clipboard.writeText(text);
    return true;
  } catch {
    try {
      const textarea = document.createElement("textarea");
      textarea.value = text;
      document.body.appendChild(textarea);
      textarea.select();
      const ok = document.execCommand("copy");
      textarea.remove();
      return ok;
    } catch {
      return false;
    }
  }
};

const copyFile = async (file: PatchFileEntry, event?: MouseEvent) => {
  const ok = await copyText(file.content);
  if (ok) {
    setCopied(file.path);
    pushToast("Copy OK", "파일이 클립보드에 복사되었습니다.", "success", event);
  } else {
    clearCopyState();
    pushToast("Copy Failed", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
  }
};

const copyAll = async (event?: MouseEvent) => {
  const all = state.detail?.files
    .map((file) => `# ${file.path}\n${file.content}`)
    .join("\n\n");
  if (all) {
    const ok = await copyText(all);
    if (ok) {
      setCopied();
      pushToast("Copy OK", "전체 파일이 클립보드에 복사되었습니다.", "success", event);
    } else {
      clearCopyState();
      pushToast("Copy Failed", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
    }
  }
};

const copyTabDebug = async (event?: MouseEvent) => {
  const payload = tabDebugPayload.value ?? "";
  if (!payload) return;
  const ok = await copyText(payload);
  if (ok) {
    pushToast("Copy OK", "탭 디버그 로그가 복사되었습니다.", "success", event);
  } else {
    pushToast("Copy Failed", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
  }
};

const copyAnalysis = async (content: string, event?: MouseEvent) => {
  if (!content) {
    pushToast("Copy Failed", "복사할 내용이 없습니다.", "error", event);
    return;
  }
  const ok = await copyText(content);
  if (ok) {
    pushToast("Copy OK", "해석 결과가 복사되었습니다.", "success", event);
  } else {
    pushToast("Copy Failed", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
  }
};

onMounted(() => {
  showTabDebug.value = new URLSearchParams(window.location.search).has("debugTabs");
  void load();
```

설명: OAuth state를 검증해 CSRF를 방지하는 구간입니다.

## Segment 13 (L607-L616)

```
  updateTabMetrics();
});

watch(analysisKeys, (keys) => {
  if (!selectedAnalysisKey.value && keys.length > 0) {
    selectedAnalysisKey.value = keys[0];
  }
});
</script>

```

설명: 해석 탭/분석 파일을 노출하는 구간입니다.
