<template>
  <section class="panel upload-page sentence-theme">
    <div class="sentence-shell upload-shell">
      <aside class="sentence-sidebar upload-sidebar">
        <div class="sentence-sidebar-header">
          <span class="sentence-sidebar-icon">■</span>
          <div>
            <strong>Temp Uploads</strong>
            <span>Downloads/temp</span>
          </div>
        </div>
        <div class="upload-sidebar-info">
          <div class="upload-meta">
            <span>선택된 파일</span>
            <strong>{{ selectedFiles.length }} / {{ maxFiles }}</strong>
          </div>
          <div class="upload-meta">
            <span>총 용량</span>
            <strong>{{ totalSizeLabel }}</strong>
          </div>
        </div>
        <div class="upload-sidebar-actions">
          <button class="btn ghost small" type="button" @click="goEntry">메인으로</button>
          <button class="btn ghost small" type="button" @click="goSentenceAdmin">
            문장 관리
          </button>
        </div>
      </aside>

      <div class="sentence-main upload-main">
        <div class="sentence-topbar">
          <div class="sentence-breadcrumb">Uploads / Temp Images</div>
          <div class="sentence-topbar-actions">
            <button
              ref="uploadButtonRef"
              class="btn primary"
              type="button"
              :disabled="!canUpload"
              @click="uploadFiles($event)"
            >
              {{ uploading ? "업로드 중..." : "업로드" }}
            </button>
          </div>
        </div>

        <section class="sentence-section upload-card">
          <div class="sentence-section-head">
            <div>
              <h3>이미지 업로드</h3>
              <p class="muted">Downloads/temp에 저장되며, 저장된 풀 경로를 복사할 수 있습니다.</p>
            </div>
            <button class="btn ghost small" type="button" @click="clearSelection">
              선택 초기화
            </button>
          </div>
          <div class="sentence-section-body upload-body">
            <div
              class="upload-dropzone"
              :class="{ 'is-dragging': isDragging }"
              @dragenter.prevent="onDragEnter"
              @dragover.prevent="onDragOver"
              @dragleave.prevent="onDragLeave"
              @drop.prevent="onDrop"
            >
              <div class="upload-dropzone-content">
                <div class="upload-dropzone-icon">⬚</div>
                <div class="upload-dropzone-title">이미지를 끌어다 놓으세요</div>
                <p class="muted">png, jpg, jpeg, webp, gif · 최대 {{ maxFiles }}장</p>
              </div>
              <label class="btn ghost small upload-file-button">
                파일 선택
                <input
                  ref="fileInputRef"
                  class="sentence-file-input"
                  type="file"
                  accept="image/*"
                  multiple
                  @change="onFileChange"
                />
              </label>
            </div>

            <div v-if="invalidFiles.length > 0" class="upload-issues">
              <div class="upload-issues-title">제외된 파일</div>
              <ul>
                <li v-for="issue in invalidFiles" :key="issue.id">
                  <strong>{{ issue.name }}</strong> · {{ issue.reason }}
                </li>
              </ul>
            </div>

            <div v-if="selectedFiles.length === 0" class="upload-empty muted">
              아직 선택된 이미지가 없습니다.
            </div>
            <div v-else ref="fileListRef" class="upload-file-list">
              <article
                v-for="file in selectedFiles"
                :key="file.id"
                class="upload-file-card"
                tabindex="-1"
                :data-file-id="file.id"
              >
                <div class="upload-file-thumb">
                  <img :src="file.previewUrl" :alt="file.name" />
                </div>
                <div class="upload-file-info">
                  <strong>{{ file.name }}</strong>
                  <span class="muted">{{ file.sizeLabel }} · {{ file.typeLabel }}</span>
                </div>
                <button
                  class="btn ghost small"
                  type="button"
                  @click="removeFile(file.id)"
                >
                  제거
                </button>
              </article>
            </div>
          </div>
        </section>

        <section ref="resultSectionRef" class="sentence-section upload-card">
          <div class="sentence-section-head">
            <div>
              <h3>업로드 결과</h3>
              <p class="muted">저장된 절대경로를 복사할 수 있습니다.</p>
            </div>
            <div class="upload-result-actions">
              <button
                class="btn ghost small"
                type="button"
                :disabled="savedItems.length === 0"
                @click="copyAll($event)"
              >
                전체 복사
              </button>
              <button
                class="btn ghost small"
                type="button"
                :disabled="!tempDirPath"
                @click="copyTempDir($event)"
              >
                temp 경로 복사
              </button>
            </div>
          </div>
          <div class="sentence-section-body upload-body">
            <div v-if="savedItems.length === 0" class="upload-empty muted">
              아직 업로드 결과가 없습니다.
            </div>
            <ul v-else class="upload-result-list">
              <li v-for="(item, index) in savedItems" :key="item.absolutePath">
                <code class="upload-result-path">{{ item.absolutePath }}</code>
                <button
                  class="btn ghost small"
                  type="button"
                  ref="copyButtonRefs"
                  @click="copyPath(item.absolutePath, $event)"
                >
                  복사
                </button>
              </li>
            </ul>
            <div v-if="failedItems.length > 0" class="upload-issues">
              <div class="upload-issues-title">실패한 항목</div>
              <ul>
                <li v-for="failure in failedItems" :key="failure.id">
                  <strong>{{ failure.originalName }}</strong> · {{ failure.reason }}
                </li>
              </ul>
            </div>
            <div v-if="tempDirPath" class="upload-temp-path">
              <span class="upload-temp-label">temp 디렉토리</span>
              <code>{{ tempDirPath }}</code>
            </div>
          </div>
        </section>
      </div>
    </div>

    <teleport to="body">
      <div class="app-toast-stack" aria-live="polite" aria-atomic="true">
        <div
          v-for="toast in toasts"
          :key="toast.id"
          class="app-toast"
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
import { computed, nextTick, onBeforeUnmount, ref } from "vue";
import { API_BASE } from "../../api";
import { setPath } from "../../router";

interface SelectedFile {
  id: number;
  file: File;
  name: string;
  size: number;
  sizeLabel: string;
  typeLabel: string;
  previewUrl: string;
  key: string;
}

interface InvalidFile {
  id: number;
  name: string;
  reason: string;
}

interface UploadItem {
  originalName: string;
  savedName: string;
  absolutePath: string;
  size: number;
  mimeType: string;
}

interface UploadFailure {
  id: number;
  originalName: string;
  size: number;
  mimeType: string;
  reason: string;
}

const maxFiles = 20;
const maxFileSize = 10 * 1024 * 1024;
const maxTotalSize = 50 * 1024 * 1024;
const allowedTypes = ["image/png", "image/jpeg", "image/jpg", "image/webp", "image/gif"];

const fileInputRef = ref<HTMLInputElement | null>(null);
const uploadButtonRef = ref<HTMLButtonElement | null>(null);
const fileListRef = ref<HTMLElement | null>(null);
const resultSectionRef = ref<HTMLElement | null>(null);
const copyButtonRefs = ref<HTMLButtonElement[]>([]);

const selectedFiles = ref<SelectedFile[]>([]);
const invalidFiles = ref<InvalidFile[]>([]);
const savedItems = ref<UploadItem[]>([]);
const failedItems = ref<UploadFailure[]>([]);
const tempDirPath = ref("");
const uploading = ref(false);
const isDragging = ref(false);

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
let toastCounter = 0;
let fileCounter = 0;
let failureCounter = 0;

const totalSize = computed(() =>
  selectedFiles.value.reduce((sum, item) => sum + item.size, 0)
);
const totalSizeLabel = computed(() => formatSize(totalSize.value));
const canUpload = computed(() => selectedFiles.value.length > 0 && !uploading.value);

const goEntry = () => {
  setPath("/");
};

const goSentenceAdmin = () => {
  setPath("/admin/sentences");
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

const formatSize = (value: number) => {
  if (value >= 1024 * 1024) {
    return `${(value / (1024 * 1024)).toFixed(1)}MB`;
  }
  if (value >= 1024) {
    return `${Math.round(value / 1024)}KB`;
  }
  return `${value}B`;
};

const resetInvalidFiles = () => {
  invalidFiles.value = [];
};

const focusFirstFileCard = async () => {
  await nextTick();
  const item = fileListRef.value?.querySelector<HTMLElement>(".upload-file-card");
  item?.focus({ preventScroll: true });
};

const addInvalid = (name: string, reason: string, issues: InvalidFile[]) => {
  issues.push({ id: ++fileCounter, name, reason });
};

const buildKey = (file: File) => `${file.name}:${file.size}`;

const onDragEnter = () => {
  isDragging.value = true;
};

const onDragOver = () => {
  isDragging.value = true;
};

const onDragLeave = () => {
  isDragging.value = false;
};

const onDrop = (event: DragEvent) => {
  isDragging.value = false;
  const files = Array.from(event.dataTransfer?.files ?? []);
  addFiles(files, "drop");
};

const onFileChange = (event: Event) => {
  const input = event.target as HTMLInputElement;
  const files = Array.from(input.files ?? []);
  addFiles(files, "select");
  if (fileInputRef.value) {
    fileInputRef.value.value = "";
  }
};

const addFiles = (files: File[], source: "select" | "drop") => {
  if (files.length === 0) return;
  const issues: InvalidFile[] = [];
  const next = [...selectedFiles.value];
  const existingKeys = new Set(next.map((item) => item.key));
  let total = next.reduce((sum, item) => sum + item.size, 0);

  files.forEach((file) => {
    const key = buildKey(file);
    const type = file.type || "";
    if (existingKeys.has(key)) {
      addInvalid(file.name, "중복 파일은 제외되었습니다.", issues);
      return;
    }
    if (next.length >= maxFiles) {
      addInvalid(file.name, `최대 ${maxFiles}장까지만 선택할 수 있습니다.`, issues);
      return;
    }
    if (!allowedTypes.includes(type)) {
      addInvalid(file.name, "지원하지 않는 이미지 형식입니다.", issues);
      return;
    }
    if (file.size > maxFileSize) {
      addInvalid(file.name, "파일당 최대 10MB까지 업로드 가능합니다.", issues);
      return;
    }
    if (total + file.size > maxTotalSize) {
      addInvalid(file.name, "총 50MB 용량 제한을 초과했습니다.", issues);
      return;
    }
    const previewUrl = URL.createObjectURL(file);
    next.push({
      id: ++fileCounter,
      file,
      name: file.name,
      size: file.size,
      sizeLabel: formatSize(file.size),
      typeLabel: type || "unknown",
      previewUrl,
      key,
    });
    existingKeys.add(key);
    total += file.size;
  });

  selectedFiles.value = next;
  invalidFiles.value = issues;

  if (issues.length > 0) {
    pushToast(
      "일부 파일 제외",
      `총 ${issues.length}개 파일이 제외되었습니다.`,
      "error"
    );
  }
  if (files.length > 0 && selectedFiles.value.length > 0) {
    const label = source === "drop" ? "드롭" : "선택";
    pushToast("파일 추가", `${label}로 이미지가 추가되었습니다.`, "success");
  }

  void focusFirstFileCard();
};

const removeFile = (id: number) => {
  const target = selectedFiles.value.find((file) => file.id === id);
  if (!target) return;
  URL.revokeObjectURL(target.previewUrl);
  selectedFiles.value = selectedFiles.value.filter((file) => file.id !== id);
  nextTick(() => {
    const item = fileListRef.value?.querySelector<HTMLElement>(".upload-file-card");
    item?.focus({ preventScroll: true });
  });
};

const clearSelection = () => {
  selectedFiles.value.forEach((file) => URL.revokeObjectURL(file.previewUrl));
  selectedFiles.value = [];
  resetInvalidFiles();
  uploadButtonRef.value?.focus();
};

const uploadFiles = async (event?: MouseEvent) => {
  if (!canUpload.value) return;
  uploading.value = true;
  pushToast("업로드 시작", "이미지를 저장하고 있습니다.", "success", event);

  const formData = new FormData();
  selectedFiles.value.forEach((item) => formData.append("files", item.file));

  try {
    const res = await fetch(`${API_BASE}/api/uploads/images`, {
      method: "POST",
      body: formData,
    });
    const data = await res.json().catch(() => null);
    const items = Array.isArray(data?.items) ? data.items : [];
    const failures = Array.isArray(data?.failures) ? data.failures : [];

    savedItems.value = items;
    failedItems.value = failures.map((failure: UploadFailure) => ({
      ...failure,
      id: ++failureCounter,
    }));
    tempDirPath.value = data?.tempDirAbsolutePath ?? "";

    if (!res.ok) {
      pushToast("업로드 실패", data?.message || "업로드에 실패했습니다.", "error", event);
      uploadButtonRef.value?.focus();
    } else {
      pushToast("업로드 완료", `${items.length}개 저장 완료`, "success", event);
    }

    if (items.length > 0) {
      selectedFiles.value.forEach((file) => URL.revokeObjectURL(file.previewUrl));
      selectedFiles.value = [];
      resetInvalidFiles();
      await nextTick();
      resultSectionRef.value?.scrollIntoView({ behavior: "smooth", block: "start" });
      copyButtonRefs.value[0]?.focus({ preventScroll: true });
      return;
    }

    if (failures.length > 0) {
      await nextTick();
      uploadButtonRef.value?.focus();
    }
  } catch (error) {
    console.error("uploadFiles failed", error);
    pushToast("업로드 실패", "네트워크 오류가 발생했습니다.", "error", event);
    uploadButtonRef.value?.focus();
  } finally {
    uploading.value = false;
  }
};

const copyText = async (text: string, event?: MouseEvent) => {
  if (!text) return;
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(text);
      pushToast("복사 완료", "클립보드에 복사했습니다.", "success", event);
      return;
    }
    const textarea = document.createElement("textarea");
    textarea.value = text;
    textarea.setAttribute("readonly", "true");
    textarea.style.position = "fixed";
    textarea.style.opacity = "0";
    document.body.appendChild(textarea);
    textarea.focus();
    textarea.select();
    const ok = document.execCommand("copy");
    document.body.removeChild(textarea);
    if (!ok) {
      throw new Error("copy failed");
    }
    pushToast("복사 완료", "클립보드에 복사했습니다.", "success", event);
  } catch (error) {
    console.error("copyText failed", error);
    pushToast("복사 실패", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
  }
};

const copyPath = (path: string, event?: MouseEvent) => {
  void copyText(path, event);
};

const copyAll = (event?: MouseEvent) => {
  if (savedItems.value.length === 0) return;
  const payload = savedItems.value.map((item) => item.absolutePath).join("\n");
  void copyText(payload, event);
};

const copyTempDir = (event?: MouseEvent) => {
  if (!tempDirPath.value) return;
  void copyText(tempDirPath.value, event);
};

onBeforeUnmount(() => {
  selectedFiles.value.forEach((file) => URL.revokeObjectURL(file.previewUrl));
});
</script>
