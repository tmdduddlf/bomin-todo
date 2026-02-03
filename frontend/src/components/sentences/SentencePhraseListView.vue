<template>
  <section class="panel sentence-practice sentence-phrase-list sentence-theme">
    <div class="sentence-shell">
      <aside class="sentence-sidebar">
        <div class="sentence-sidebar-header">
          <span class="sentence-sidebar-icon">■</span>
          <div>
            <strong>Sentence List</strong>
            <span>Browse phrases</span>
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
            placeholder="문구 검색…"
            name="sentence-search"
            autocomplete="off"
            aria-label="문구 검색"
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
          등록된 문구가 없습니다.
        </div>
        <div v-if="store.sentences.length > 0 && filteredSentences.length === 0" class="empty">
          검색 결과가 없습니다.
        </div>
        <ul v-else-if="store.sentences.length > 0" class="sentence-list sentence-sidebar-list">
          <li
            v-for="sentence in filteredSentences"
            :key="sentence.id"
            class="sentence-item"
            :class="{ 'is-highlight': highlightedId === sentence.id }"
            :data-sentence-id="sentence.id"
            tabindex="-1"
          >
            <button class="phrase-card-button" type="button" @click="openDetail(sentence.id)">
              <span class="sentence-card-label">문구</span>
              <span class="sentence-card-text" :title="sentence.text">
                {{ sentence.text }}
              </span>
            </button>
          </li>
        </ul>
        <button class="btn ghost small" type="button" @click="goAdmin">
          문장 관리로
        </button>
      </aside>

      <div class="sentence-main">
        <div class="sentence-topbar">
          <div class="sentence-breadcrumb">Sentences / Phrases</div>
          <div class="sentence-topbar-actions">
            <button class="btn ghost small" type="button" @click="goAdmin">
              관리로 이동
            </button>
          </div>
        </div>
        <section class="sentence-current">
          <div class="sentence-section-head">
            <div>
              <h3>Phrase Overview</h3>
              <p class="muted">문구를 선택하면 상세 페이지로 이동합니다.</p>
            </div>
          </div>
          <div class="sentence-current-card">
            <p class="sentence-current-text">
              {{ sentenceCount }}개의 문구가 등록되어 있습니다.
            </p>
            <div class="sentence-current-meta">최근 문구를 클릭해 확인하세요.</div>
          </div>
        </section>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from "vue";
import { setPath } from "../../router";
import { useSentencePracticeStore } from "../../stores/sentencePractice";

const store = useSentencePracticeStore();

const searchQuery = ref("");
const highlightedId = ref<number | null>(null);
const highlightStorageKey = "sentenceHighlightId";
const listFocusKey = "sentenceListFocusTarget";
const searchInputRef = ref<HTMLInputElement | null>(null);

const sentenceCount = computed(() => store.sentences.length);

const normalizeSearch = (value: string) => value.trim().toLowerCase();

const filteredSentences = computed(() => {
  const keyword = normalizeSearch(searchQuery.value);
  if (!keyword) return store.sentences;
  return store.sentences.filter((sentence) =>
    normalizeSearch(sentence.text).includes(keyword)
  );
});

const onSearchQuery = (event: Event) => {
  searchQuery.value = (event.target as HTMLInputElement).value;
};

const clearSearch = () => {
  searchQuery.value = "";
  nextTick(() => {
    searchInputRef.value?.focus();
  });
};

const openDetail = (sentenceId: number) => {
  setPath(`/phrases/${sentenceId}`);
};

const goAdmin = () => {
  setPath("/admin/sentences");
};

const focusPhraseItem = async (sentenceId: number) => {
  await nextTick();
  const item = document.querySelector<HTMLElement>(`[data-sentence-id="${sentenceId}"]`);
  if (!item) return;
  item.scrollIntoView({ behavior: "smooth", block: "start" });
  const focusTarget = item.querySelector<HTMLButtonElement>(".phrase-card-button") ?? item;
  focusTarget.focus({ preventScroll: true });
};

const applyHighlight = async (sentenceId: number) => {
  searchQuery.value = "";
  await focusPhraseItem(sentenceId);
  highlightedId.value = sentenceId;
  window.setTimeout(() => {
    if (highlightedId.value === sentenceId) {
      highlightedId.value = null;
    }
  }, 1000);
};

watch(
  () => store.sentences.length,
  async (count) => {
    if (count === 0) return;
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
