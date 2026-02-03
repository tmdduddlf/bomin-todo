<template>
  <section class="panel sentence-practice sentence-theme sentence-admin-page">
    <div class="sentence-shell">
      <aside class="sentence-sidebar">
        <div class="sentence-sidebar-header">
          <span class="sentence-sidebar-icon">■</span>
          <div>
            <strong>Sentences Admin</strong>
            <span>Active habits</span>
          </div>
        </div>

        <form v-if="store.sentences.length > 0" class="sentence-search" role="search" @submit.prevent>
          <svg class="sentence-search-icon" viewBox="0 0 16 16" aria-hidden="true">
            <path
              d="M11.2 10.4 14 13.2a.8.8 0 0 1-1.1 1.1l-2.8-2.8a5 5 0 1 1 1.1-1.1ZM6.5 2.5a4 4 0 1 0 0 8 4 4 0 0 0 0-8Z"
              fill="currentColor"
            />
          </svg>
          <input
            ref="searchInputRef"
            class="sentence-search-input"
            type="search"
            placeholder="문장 검색… (예: 감사)"
            name="sentence-search"
            autocomplete="off"
            aria-label="문장 검색"
            :value="searchQuery"
            @input="onSearchQuery"
          />
          <button
            v-if="searchQuery"
            class="btn ghost small sentence-search-clear"
            type="button"
            @click="clearSearch"
          >
            초기화
          </button>
        </form>

        <div v-if="store.loading" class="muted">문장을 불러오는 중…</div>
        <div v-else-if="store.sentences.length === 0" class="empty">
          아직 문장이 없습니다. 첫 문장을 추가하세요.
        </div>
        <div v-if="store.sentences.length > 0 && filteredSentences.length === 0" class="empty">
          검색 결과가 없습니다.
        </div>
        <ul v-else-if="store.sentences.length > 0" class="sentence-list sentence-sidebar-list">
          <li
            v-for="sentence in filteredSentences"
            :key="sentence.id"
            class="sentence-item"
            :class="{
              'is-open': isExpanded(sentence.id),
              'is-highlight': highlightedId === sentence.id,
              'is-active': selectedId === sentence.id
            }"
            :data-sentence-id="sentence.id"
            tabindex="-1"
          >
            <div class="sentence-item-header">
              <button
                class="sentence-item-toggle"
                type="button"
                :aria-expanded="isExpanded(sentence.id)"
                :aria-controls="sentenceTextId(sentence.id)"
                @click="selectPreview(sentence); toggleFold(sentence)"
              >
                <span class="sentence-item-avatar" aria-hidden="true">
                  {{ avatarLabel(sentence.text) }}
                </span>
                <span class="sentence-item-title">
                  <span class="sentence-item-text">Memory</span>
                  <span class="sentence-item-sub">{{ formatDateTime(sentence.createdAt) }}</span>
                </span>
                <svg
                  class="sentence-item-chevron"
                  :class="{ 'is-open': isExpanded(sentence.id) }"
                  viewBox="0 0 16 16"
                  aria-hidden="true"
                >
                  <path
                    d="M3.2 5.8a.9.9 0 0 1 1.3 0L8 9.3l3.5-3.5a.9.9 0 1 1 1.3 1.3L8.7 11.2a1 1 0 0 1-1.4 0L3.2 7.1a.9.9 0 0 1 0-1.3Z"
                    fill="currentColor"
                  />
                </svg>
              </button>
            </div>
            <div class="sentence-card-media" @click="openDetail(sentence.id)">
              <button
                class="sentence-card-menu"
                type="button"
                aria-label="문장 수정 열기"
                :aria-pressed="selectedId === sentence.id"
                :class="{ 'is-active': selectedId === sentence.id }"
                @click.stop="openDetail(sentence.id)"
              >
                ⋯
              </button>
              <img
                v-if="getCoverImage(sentence.id)"
                :src="resolveImageUrl(getCoverImage(sentence.id)!.imageUrl)"
                :alt="`문장 ${sentence.id} 이미지`"
                width="640"
                height="480"
                loading="lazy"
              />
              <div v-else class="sentence-card-placeholder">
                <span class="sentence-card-placeholder-icon">◻︎</span>
                <span class="sentence-card-placeholder-text">이미지 없음</span>
              </div>
            </div>
            <div class="sentence-card-caption">
              <span class="sentence-card-label">메모</span>
              <span
                class="sentence-card-text"
                :id="sentenceTextId(sentence.id)"
                :class="{ 'is-open': isExpanded(sentence.id) }"
                :title="sentence.text"
              >
                {{ sentence.text }}
              </span>
            </div>
            <div class="sentence-card-actions">
              <button
                class="btn ghost small"
                type="button"
                aria-label="문장 상세"
                @click.stop="openDetail(sentence.id)"
              >
                상세
              </button>
              <button
                class="btn ghost small"
                type="button"
                aria-label="문장 복사"
                @click.stop="copySentence(sentence, $event)"
              >
                복사
              </button>
            </div>
          </li>
        </ul>

        <button class="btn primary sentence-sidebar-action" type="button" @click="focusComposer">
          + 새 문장
        </button>
      </aside>

      <div class="sentence-main">
        <div class="sentence-topbar">
          <div class="sentence-breadcrumb">Sentences / Admin</div>
          <div class="sentence-topbar-actions">
            <button class="btn ghost small" type="button" @click="goPhraseList">
              문구 목록
            </button>
          </div>
        </div>

        <section class="sentence-preview">
          <div class="sentence-section-head">
            <div>
              <h3>Visual Context</h3>
              <p class="muted">선택한 문구의 시각 맥락</p>
            </div>
            <button
              class="btn ghost small"
              type="button"
              :disabled="!previewSentence"
              @click="previewSentence && openDetail(previewSentence.id)"
            >
              Manage Images
            </button>
          </div>
          <div class="sentence-preview-grid">
            <div v-for="slot in previewSlots" :key="slot" class="sentence-preview-card">
              <span class="sentence-preview-badge">{{ slot }}</span>
              <img
                v-if="previewImages[slot - 1]"
                :src="resolveImageUrl(previewImages[slot - 1].imageUrl)"
                :alt="`컷 ${slot}`"
                width="320"
                height="220"
              />
              <div v-else class="sentence-preview-empty">이미지 없음</div>
            </div>
          </div>
        </section>

        <section class="sentence-current">
          <div class="sentence-section-head">
            <div>
              <h3>Current Sentence</h3>
              <p class="muted">사용자가 매일 확인하는 문구</p>
            </div>
            <button
              class="btn ghost small"
              type="button"
              :disabled="!previewSentence"
              @click="previewSentence && openDetail(previewSentence.id)"
            >
              Edit Text
            </button>
          </div>
          <div class="sentence-current-card">
            <p v-if="previewSentence" class="sentence-current-text">
              “{{ previewSentence.text }}”
            </p>
            <p v-else class="muted">문장을 선택하세요.</p>
            <div v-if="previewSentence" class="sentence-current-meta">
              Active · {{ formatDateTime(previewSentence.updatedAt) }}
            </div>
          </div>
        </section>

        <div class="sentence-composer">
          <div class="sentence-composer-head">
            <span class="sentence-composer-label">새 문장</span>
            <span class="sentence-composer-hint">짧고 명확하게</span>
          </div>
          <div class="sentence-composer-row">
            <span class="sentence-composer-avatar" aria-hidden="true">+</span>
            <input
              ref="composerInputRef"
              class="sentence-composer-input"
              type="text"
              placeholder="예: 10분 걷기"
              name="sentence-new"
              autocomplete="off"
              aria-label="새 문장 입력"
              :value="newText"
              @input="onNewText"
              @keyup.enter="createSentence"
            />
            <button class="btn primary sentence-composer-action" @click="createSentence">
              추가
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="store.error" class="alert error">
      <strong>오류</strong>
      <div>{{ store.error }}</div>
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
import { computed, nextTick, onMounted, ref, watch } from "vue";
import { API_BASE } from "../../api";
import { setPath } from "../../router";
import { useSentencePracticeStore, type Sentence } from "../../stores/sentencePractice";

const store = useSentencePracticeStore();

const newText = ref("");
const selectedId = ref<number | null>(null);
const expandedIds = ref<number[]>([]);
const searchQuery = ref("");
const highlightedId = ref<number | null>(null);
const highlightStorageKey = "sentenceHighlightId";
const listFocusKey = "sentenceListFocusTarget";
const composerInputRef = ref<HTMLInputElement | null>(null);
const searchInputRef = ref<HTMLInputElement | null>(null);
const previewSlots = [1];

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

const sentenceTextId = (id: number) => `sentence-text-${id}`;

const isExpanded = (id: number) => expandedIds.value.includes(id);

const ensureExpanded = (id: number) => {
  if (!expandedIds.value.includes(id)) {
    expandedIds.value = [...expandedIds.value, id];
  }
};

const toggleFold = (sentence: Sentence) => {
  const id = sentence.id;
  if (expandedIds.value.includes(id)) {
    expandedIds.value = expandedIds.value.filter((item) => item !== id);
    return;
  }
  expandedIds.value = [...expandedIds.value, id];
};

const normalizeSearch = (value: string) => value.trim().toLowerCase();

const filteredSentences = computed(() => {
  const keyword = normalizeSearch(searchQuery.value);
  if (!keyword) return store.sentences;
  return store.sentences.filter((sentence) =>
    normalizeSearch(sentence.text).includes(keyword)
  );
});

const previewSentence = computed(() => {
  if (selectedId.value !== null) {
    return store.sentences.find((sentence) => sentence.id === selectedId.value) ?? null;
  }
  return store.sentences[0] ?? null;
});

const previewImages = computed(() => {
  if (!previewSentence.value) return [];
  const images = store.imageMap[previewSentence.value.id] ?? [];
  return images.slice(0, 3);
});

const getCoverImage = (sentenceId: number) => {
  const images = store.imageMap[sentenceId];
  if (images && images.length > 0) return images[0];
  return null;
};

const onNewText = (event: Event) => {
  newText.value = (event.target as HTMLInputElement).value;
};

const onSearchQuery = (event: Event) => {
  searchQuery.value = (event.target as HTMLInputElement).value;
};

const clearSearch = () => {
  searchQuery.value = "";
  nextTick(() => {
    searchInputRef.value?.focus();
  });
};

const createSentence = async () => {
  const text = newText.value.trim();
  if (!text) return;
  const created = await store.createSentence(text);
  if (created) {
    newText.value = "";
    selectedId.value = created.id;
    ensureExpanded(created.id);
    void store.fetchImagesFor(created.id);
    await focusSentenceItem(created.id, { highlight: true, scroll: true });
  }
};

const openDetail = (sentenceId: number) => {
  setPath(`/admin/sentences/${sentenceId}`);
};

const goPhraseList = () => {
  setPath("/phrases");
};

const selectPreview = (sentence: Sentence) => {
  selectedId.value = sentence.id;
  ensureExpanded(sentence.id);
  void store.fetchImagesFor(sentence.id);
};

const focusComposer = () => {
  composerInputRef.value?.focus();
};

const avatarLabel = (text: string) => {
  const trimmed = text.trim();
  if (!trimmed) return "M";
  return trimmed.slice(0, 1).toUpperCase();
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

const copySentence = async (sentence: Sentence, event?: MouseEvent) => {
  const text = sentence.text.trim();
  if (!text) return;
  store.error = null;
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(text);
      pushToast("복사 완료", "문장을 클립보드에 복사했습니다.", "success", event);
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
    pushToast("복사 완료", "문장을 클립보드에 복사했습니다.", "success", event);
  } catch (error) {
    console.error("copySentence failed", error);
    store.error = "문장 복사에 실패했습니다.";
    pushToast("복사 실패", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
  }
};

const formatDateTime = (value: string) => {
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return value;
  const date = `${parsed.getFullYear()}.${String(parsed.getMonth() + 1).padStart(2, "0")}.${String(
    parsed.getDate()
  ).padStart(2, "0")}`;
  const time = `${String(parsed.getHours()).padStart(2, "0")}:${String(parsed.getMinutes()).padStart(
    2,
    "0"
  )}`;
  return `${date} ${time}`;
};

const resolveImageUrl = (url: string) => {
  if (!url) return url;
  if (url.startsWith("http://") || url.startsWith("https://")) {
    return url;
  }
  return API_BASE ? `${API_BASE}${url}` : url;
};

const focusSentenceItem = async (
  sentenceId: number,
  options: { highlight?: boolean; scroll?: boolean } = {}
) => {
  await nextTick();
  const item = document.querySelector<HTMLElement>(`[data-sentence-id="${sentenceId}"]`);
  if (!item) return;
  if (options.scroll !== false) {
    item.scrollIntoView({ behavior: "smooth", block: "start" });
  }
  const focusTarget =
    item.querySelector<HTMLButtonElement>(".sentence-item-toggle") ?? item;
  focusTarget.focus({ preventScroll: true });
  if (options.highlight) {
    highlightedId.value = sentenceId;
    window.setTimeout(() => {
      if (highlightedId.value === sentenceId) {
        highlightedId.value = null;
      }
    }, 1000);
  }
};

const applyHighlight = async (sentenceId: number) => {
  searchQuery.value = "";
  await focusSentenceItem(sentenceId, { highlight: true, scroll: true });
};

watch(
  filteredSentences,
  (list) => {
    list.slice(0, 6).forEach((sentence) => {
      void store.fetchImagesFor(sentence.id);
    });
  },
  { immediate: true }
);

watch(
  () => store.sentences.length,
  async (count) => {
    if (count === 0) return;
    if (selectedId.value === null && store.sentences.length > 0) {
      selectedId.value = store.sentences[0].id;
      void store.fetchImagesFor(store.sentences[0].id);
    }
    const raw = sessionStorage.getItem(highlightStorageKey);
    if (!raw) return;
    sessionStorage.removeItem(highlightStorageKey);
    sessionStorage.removeItem(listFocusKey);
    const id = Number(raw);
    if (Number.isFinite(id)) {
      await applyHighlight(id);
    }
  },
  { immediate: true }
);

watch(
  () => store.sentences.length,
  async (count) => {
    if (count === 0) return;
    const focusTarget = sessionStorage.getItem(listFocusKey);
    if (focusTarget !== "search") return;
    sessionStorage.removeItem(listFocusKey);
    await nextTick();
    searchInputRef.value?.focus();
  },
  { immediate: true }
);

onMounted(() => {
  void store.fetchSentences();
});
</script>
