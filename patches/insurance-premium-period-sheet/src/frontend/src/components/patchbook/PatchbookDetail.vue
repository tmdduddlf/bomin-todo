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
        <button class="btn primary" @click="goDemo">구현 화면 보기</button>
      </header>

      <div class="patchbook-tabs">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          class="tab"
          :class="{ active: tab.key === currentTab }"
          @click="currentTab = tab.key"
        >
          {{ tab.label }}
        </button>
      </div>

      <div class="patchbook-body">
        <pre v-if="currentTab === 'summary'">{{ state.detail.summary }}</pre>
        <pre v-else-if="currentTab === 'apply'">{{ state.detail.applyGuide }}</pre>
        <pre v-else-if="currentTab === 'filelist'">{{ state.detail.fileList }}</pre>
        <pre v-else-if="currentTab === 'diff'">{{ state.detail.diff }}</pre>
        <div v-else-if="currentTab === 'highlights'" class="highlight-grid">
          <div class="highlight-intro">
            핵심 로직만 뽑아서 자연어 요약과 함께 강조합니다. 이 탭만 보면 전체 흐름을 빠르게 파악할 수 있습니다.
          </div>
          <article v-for="item in highlightItems" :key="item.file" class="highlight-card">
            <div class="highlight-head">
              <strong>{{ item.title }}</strong>
              <span class="highlight-path">{{ item.file }}</span>
            </div>
            <p class="highlight-summary">{{ item.summary }}</p>
            <pre class="highlight-code" v-html="item.snippet"></pre>
          </article>
        </div>
        <div v-else>
          <div class="patchbook-files-actions">
            <button
              class="btn ghost"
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
                class="btn ghost"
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
    </div>
    <teleport to="body">
      <div class="toast-stack">
        <div
          v-for="toast in toasts"
          :key="toast.id"
          class="toast"
          :class="toast.type"
          :style="{ left: `${toast.x}px`, top: `${toast.y}px` }"
        >
          <strong>{{ toast.title }}</strong>
          <span>{{ toast.message }}</span>
        </div>
      </div>
    </teleport>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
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

const currentTab = ref("summary");
const copiedAll = ref(false);
const copiedFilePath = ref("");
const lastFailedAt = ref("");
const toasts = ref<
  {
    id: number;
    title: string;
    message: string;
    type: "success" | "error";
    x: number;
    y: number;
  }[]
>([]);

let copyTimer: number | undefined;
let toastCounter = 0;

const tabs = [
  { key: "summary", label: "SUMMARY" },
  { key: "apply", label: "APPLY_GUIDE" },
  { key: "filelist", label: "FILELIST" },
  { key: "diff", label: "DIFF" },
  { key: "highlights", label: "HIGHLIGHTS" },
  { key: "files", label: "FILES" },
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

const debugPayload = computed(() => {
  const payload = {
    at: lastFailedAt.value,
    slug: props.slug,
    path: window.location.pathname,
    href: window.location.href,
    origin: window.location.origin,
    userAgent: navigator.userAgent,
    online: navigator.onLine,
    transport: getPatchbookDebug(),
  };
  return JSON.stringify(payload, null, 2);
});

const escapeHtml = (value: string) =>
  value
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;");

const escapeRegExp = (value: string) => value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

const fileMap = computed(() => {
  const entries = state.detail?.files ?? [];
  return new Map(entries.map((file) => [file.path, file.content]));
});

const buildSnippet = (content: string, target: string, contextLines = 4) => {
  const lines = content.split("\n");
  const hitIndex = lines.findIndex((line) => line.includes(target));
  const start = hitIndex >= 0 ? Math.max(0, hitIndex - contextLines) : 0;
  const end = hitIndex >= 0 ? Math.min(lines.length, hitIndex + contextLines + 1) : Math.min(lines.length, 12);
  const snippet = lines.slice(start, end).join("\n");
  const escapedSnippet = escapeHtml(snippet);
  if (hitIndex < 0) {
    return escapedSnippet;
  }
  const escapedTarget = escapeHtml(target);
  return escapedSnippet.replace(new RegExp(escapeRegExp(escapedTarget)), `<mark>${escapedTarget}</mark>`);
};

const highlightItems = computed(() => {
  const getFile = (path: string) => fileMap.value.get(path) ?? "";
  const items: Array<{ title: string; summary: string; file: string; snippet: string }> = [];

  const addItem = (file: string, title: string, summary: string, target: string) => {
    const content = getFile(file);
    if (!content) return;
    items.push({
      title,
      summary,
      file,
      snippet: buildSnippet(content, target),
    });
  };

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
    return { x: Math.max(16, fallbackX), y: Math.max(16, fallbackY) };
  }
  const width = 320;
  const height = 72;
  const offset = 14;
  const rawX = event.clientX + offset;
  const rawY = event.clientY + offset;
  const x = Math.min(Math.max(16, rawX), window.innerWidth - width - 16);
  const y = Math.min(Math.max(16, rawY), window.innerHeight - height - 16);
  return { x, y };
};

const pushToast = (
  title: string,
  message: string,
  type: "success" | "error",
  event?: MouseEvent
) => {
  const id = ++toastCounter;
  const position = getToastPosition(event);
  toasts.value = [...toasts.value, { id, title, message, type, ...position }];
  window.setTimeout(() => {
    toasts.value = toasts.value.filter((item) => item.id !== id);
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

onMounted(() => {
  void load();
});
</script>
