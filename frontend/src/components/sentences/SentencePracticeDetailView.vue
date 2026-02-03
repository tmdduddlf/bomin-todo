<template>
  <section class="panel sentence-practice sentence-detail-page sentence-theme">
    <div class="sentence-shell">
      <aside class="sentence-sidebar">
        <div class="sentence-sidebar-header">
          <span class="sentence-sidebar-icon">■</span>
          <div>
            <strong>Sentences</strong>
            <span>Sentence detail</span>
          </div>
        </div>
        <button class="btn ghost small" type="button" @click="goBack">목록으로</button>
        <nav class="sentence-sidebar-nav">
          <button type="button" @click="scrollToSection('sentence-images')">
            Visual Context
          </button>
          <button type="button" @click="scrollToSection('sentence-current')">Current Sentence</button>
          <button type="button" @click="scrollToSection('sentence-calendar')">Calendar</button>
        </nav>
      </aside>

      <div ref="mainPanelRef" class="sentence-main" tabindex="-1">
        <div class="sentence-topbar">
          <div class="sentence-breadcrumb">Sentences / {{ sentenceLabel }}</div>
          <div class="sentence-topbar-actions">
            <button class="btn ghost small" type="button">Export</button>
            <button class="btn primary" :disabled="saveLoading" @click="saveSentence($event)">
              {{ saveLoading ? "Saving..." : "Save Changes" }}
            </button>
          </div>
        </div>

        <div v-if="store.loading" class="muted">문장을 불러오는 중…</div>
        <div v-else-if="!selectedSentence" class="empty">
          문장을 찾을 수 없습니다.
          <div class="sentence-detail-empty-actions">
            <button class="btn primary" type="button" @click="goBack">목록으로 돌아가기</button>
          </div>
        </div>
        <div v-else class="sentence-detail-card">
          <section id="sentence-images" class="sentence-section sentence-detail-section">
            <div class="sentence-section-head">
              <div>
              <h3 tabindex="-1">Visual Context</h3>
              <p class="muted">문장의 맥락을 보여주는 이미지</p>
              </div>
              <button class="btn ghost small" type="button">Manage Images</button>
            </div>
            <div class="sentence-section-body sentence-images">
              <div class="sentence-image-upload">
                <label
                  ref="imageTriggerRef"
                  class="btn ghost small"
                  role="button"
                  tabindex="0"
                  @keydown.enter.prevent="triggerImagePicker"
                  @keydown.space.prevent="triggerImagePicker"
                >
                  이미지 선택
                  <input
                    ref="imageInputRef"
                    class="sentence-file-input"
                    type="file"
                    accept="image/*"
                    name="sentence-images"
                    @change="onImageFilesSelected"
                  />
                </label>
                <span class="sentence-upload-hint">최대 1장</span>
              </div>
              <div v-if="store.imageLoading" class="muted">이미지를 불러오는 중…</div>
              <div v-else-if="visibleImages.length === 0" class="sentence-image-empty">
                등록된 이미지가 없습니다.
              </div>
              <div v-else class="sentence-image-grid single">
                <article
                  v-for="image in visibleImages"
                  :key="image.panelIndex"
                  class="sentence-image-card"
                >
                  <div class="sentence-image-preview">
                    <img
                      :src="resolveImageUrl(image.imageUrl)"
                      :alt="`컷 ${image.panelIndex}`"
                      width="320"
                      height="240"
                      loading="lazy"
                    />
                    <span class="sentence-image-badge">컷 {{ image.panelIndex }}</span>
                    <button
                      class="sentence-image-open"
                      type="button"
                      :aria-label="`컷 ${image.panelIndex} 크게 보기`"
                      @click="openImageModal(image.panelIndex)"
                    >
                      크게 보기
                    </button>
                    <button
                      class="sentence-image-remove"
                      type="button"
                      :aria-label="`컷 ${image.panelIndex} 삭제`"
                      @click="deleteImage(image.panelIndex)"
                    >
                      삭제
                    </button>
                  </div>
                </article>
              </div>
            </div>
          </section>

          <section id="sentence-current" class="sentence-detail-section sentence-current">
            <div class="sentence-section-head">
              <div>
                <h3 tabindex="-1">Current Sentence</h3>
                <p class="muted">사용자가 매일 실천하는 문구</p>
              </div>
              <button class="btn ghost small" type="button" @click="focusEdit">Edit Text</button>
            </div>
            <div class="sentence-current-card">
              <p class="sentence-current-text">“{{ selectedSentence.text }}”</p>
              <div class="sentence-current-meta">
                Active · {{ formatDateTime(selectedSentence.updatedAt || selectedSentence.createdAt) }}
              </div>
            </div>
            <section class="sentence-editor">
              <label class="sentence-label" :for="editInputId">문장 텍스트</label>
              <input
                :id="editInputId"
                ref="editInputRef"
                class="sentence-input"
                type="text"
                name="sentence-edit"
                autocomplete="off"
                :value="editText"
                @input="onEditText"
              />
              <div class="sentence-editor-actions">
                <button class="btn primary" :disabled="saveLoading" @click="saveSentence($event)">
                  {{ saveLoading ? "저장중..." : "저장" }}
                </button>
                <button class="btn ghost" @click="removeSentence">삭제</button>
              </div>
            </section>
          </section>

          <section id="sentence-calendar" class="sentence-section sentence-detail-section">
            <button
              class="sentence-section-toggle"
              type="button"
              :aria-expanded="isCalendarOpen"
              ref="calendarToggleRef"
              @click="toggleCalendarSection"
            >
              <div class="sentence-section-title">
                <span class="sentence-section-label">달력</span>
                <span class="sentence-section-meta">{{ monthLabel }}</span>
              </div>
              <svg
                class="sentence-section-chevron"
                :class="{ 'is-open': isCalendarOpen }"
                viewBox="0 0 16 16"
                aria-hidden="true"
              >
                <path
                  d="M3.2 5.8a.9.9 0 0 1 1.3 0L8 9.3l3.5-3.5a.9.9 0 1 1 1.3 1.3L8.7 11.2a1 1 0 0 1-1.4 0L3.2 7.1a.9.9 0 0 1 0-1.3Z"
                  fill="currentColor"
                />
              </svg>
            </button>
            <div v-if="isCalendarOpen" class="sentence-section-body practice-calendar">
              <div class="calendar-header">
                <div class="calendar-title">{{ monthLabel }}</div>
                <div class="calendar-actions">
                  <button class="btn ghost small" @click="prevMonth">이전</button>
                  <button class="btn ghost small" @click="nextMonth">다음</button>
                </div>
              </div>
              <div v-if="store.practiceLoading" class="muted">실천 기록을 불러오는 중…</div>
              <div class="calendar-grid" v-else>
                <div v-for="day in weekdayLabels" :key="day" class="calendar-weekday">
                  {{ day }}
                </div>
                <button
                  v-for="cell in calendarCells"
                  :key="cell.key"
                  class="calendar-cell"
                  :class="{
                    'is-muted': !cell.inMonth,
                    'is-today': cell.isToday,
                    'is-done': cell.isDone,
                  }"
                  :disabled="!cell.inMonth"
                  @click="toggleDate(cell)"
                >
                  <span>{{ cell.label }}</span>
                </button>
              </div>
            </div>
          </section>
        </div>

        <div v-if="store.error" class="alert error">
          <strong>오류</strong>
          <div>{{ store.error }}</div>
        </div>
      </div>
    </div>

    <teleport to="body">
      <div v-if="modalImage" class="sentence-image-modal" role="dialog" aria-modal="true">
        <div class="sentence-image-modal-backdrop" @click="closeImageModal"></div>
        <div ref="modalPanelRef" class="sentence-image-modal-panel" tabindex="-1">
          <header class="sentence-image-modal-header">
            <div class="sentence-image-modal-title">컷 {{ modalImage.panelIndex }}</div>
            <div class="sentence-image-modal-count">
              {{ modalIndexDisplay }} / {{ visibleImages.length }}
            </div>
            <button
              ref="modalCloseRef"
              class="sentence-image-modal-close"
              type="button"
              @click="closeImageModal"
            >
              닫기
            </button>
          </header>
          <div class="sentence-image-modal-body">
            <img
              :src="resolveImageUrl(modalImage.imageUrl)"
              :alt="`컷 ${modalImage.panelIndex}`"
              width="900"
              height="675"
            />
          </div>
          <footer class="sentence-image-modal-actions">
            <button class="btn ghost small" :disabled="!canPrevImage" @click="showPrevImage">
              이전
            </button>
            <button class="btn ghost small" :disabled="!canNextImage" @click="showNextImage">
              다음
            </button>
          </footer>
        </div>
      </div>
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
import { computed, nextTick, onMounted, onUnmounted, ref, watch, withDefaults } from "vue";
import { API_BASE } from "../../api";
import { setPath } from "../../router";
import { useSentencePracticeStore } from "../../stores/sentencePractice";

const props = withDefaults(
  defineProps<{ sentenceId: number; backPath?: string }>(),
  { backPath: "/admin/sentences" }
);

const store = useSentencePracticeStore();

const editText = ref("");
const saveLoading = ref(false);
const monthCursor = ref(new Date());
const imageInputRef = ref<HTMLInputElement | null>(null);
const imageTriggerRef = ref<HTMLElement | null>(null);
const editInputRef = ref<HTMLInputElement | null>(null);
const mainPanelRef = ref<HTMLElement | null>(null);
const modalCloseRef = ref<HTMLButtonElement | null>(null);
const modalPanelRef = ref<HTMLDivElement | null>(null);
const calendarToggleRef = ref<HTMLButtonElement | null>(null);
const lastActiveElement = ref<HTMLElement | null>(null);
const modalIndex = ref<number | null>(null);
const isCalendarOpen = ref(true);
const editInputId = "sentence-edit-input";
const highlightStorageKey = "sentenceHighlightId";
const listFocusKey = "sentenceListFocusTarget";

const weekdayLabels = ["일", "월", "화", "수", "목", "금", "토"];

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

const selectedSentence = computed(() =>
  store.sentences.find((sentence) => sentence.id === props.sentenceId)
);

const sentenceLabel = computed(() => `Sentence #${props.sentenceId}`);

const monthKey = computed(() => formatMonthKey(monthCursor.value));
const monthLabel = computed(() => formatMonthLabel(monthCursor.value));

const practiceSet = computed(() => new Set(store.practiceDates));
const visibleImages = computed(() =>
  [...store.images].sort((a, b) => a.panelIndex - b.panelIndex).slice(0, 3)
);
const modalImage = computed(() => {
  if (modalIndex.value === null) return null;
  return visibleImages.value[modalIndex.value] ?? null;
});
const modalIndexDisplay = computed(() => (modalIndex.value === null ? 0 : modalIndex.value + 1));
const canPrevImage = computed(() => modalIndex.value !== null && modalIndex.value > 0);
const canNextImage = computed(() =>
  modalIndex.value !== null && modalIndex.value < visibleImages.value.length - 1
);

const calendarCells = computed(() => {
  const current = monthCursor.value;
  const year = current.getFullYear();
  const month = current.getMonth();
  const firstDay = new Date(year, month, 1);
  const startOffset = firstDay.getDay();
  const lastDay = new Date(year, month + 1, 0);
  const daysInMonth = lastDay.getDate();
  const cells: {
    key: string;
    label: string;
    date: string;
    inMonth: boolean;
    isToday: boolean;
    isDone: boolean;
  }[] = [];

  for (let i = 0; i < startOffset; i += 1) {
    cells.push({
      key: `blank-${i}`,
      label: "",
      date: "",
      inMonth: false,
      isToday: false,
      isDone: false,
    });
  }

  const todayKey = formatDateKey(new Date());

  for (let day = 1; day <= daysInMonth; day += 1) {
    const date = new Date(year, month, day);
    const dateKey = formatDateKey(date);
    cells.push({
      key: dateKey,
      label: String(day),
      date: dateKey,
      inMonth: true,
      isToday: dateKey === todayKey,
      isDone: practiceSet.value.has(dateKey),
    });
  }

  const remainder = cells.length % 7;
  if (remainder !== 0) {
    const padCount = 7 - remainder;
    for (let i = 0; i < padCount; i += 1) {
      const index = startOffset + daysInMonth + i;
      cells.push({
        key: `tail-${index}`,
        label: "",
        date: "",
        inMonth: false,
        isToday: false,
        isDone: false,
      });
    }
  }

  return cells;
});

const loadSentence = async () => {
  if (store.sentences.length === 0) {
    await store.fetchSentences();
  }
  if (selectedSentence.value) {
    editText.value = selectedSentence.value.text;
    await Promise.all([
      store.fetchPracticeRecords(selectedSentence.value.id, monthKey.value),
      store.fetchImages(selectedSentence.value.id),
    ]);
  }
};

const onEditText = (event: Event) => {
  editText.value = (event.target as HTMLInputElement).value;
};

const goBack = () => {
  sessionStorage.setItem(listFocusKey, "search");
  setPath(props.backPath);
};

const scrollToSection = (sectionId: string) => {
  const target = document.getElementById(sectionId);
  if (!target) return;
  target.scrollIntoView({ behavior: "smooth", block: "start" });
  window.setTimeout(() => {
    const focusTarget =
      target.querySelector<HTMLElement>("[tabindex='-1']") ??
      target.querySelector<HTMLElement>("button, [href], input, select, textarea");
    focusTarget?.focus({ preventScroll: true });
  }, 240);
};

const focusEdit = () => {
  editInputRef.value?.focus();
};

const toggleCalendarSection = () => {
  isCalendarOpen.value = !isCalendarOpen.value;
  if (!isCalendarOpen.value) {
    calendarToggleRef.value?.focus();
    return;
  }
  nextTick(() => {
    const section = document.getElementById("sentence-calendar");
    const firstCell = section?.querySelector<HTMLButtonElement>(
      ".calendar-cell:not(:disabled)"
    );
    firstCell?.focus({ preventScroll: true });
  });
};

const saveSentence = async (event?: MouseEvent) => {
  if (!selectedSentence.value) return;
  if (saveLoading.value) return;
  const text = editText.value.trim();
  if (!text) return;
  saveLoading.value = true;
  const updated = await store.updateSentence(selectedSentence.value.id, text);
  if (updated) {
    editText.value = updated.text;
    pushToast("저장했습니다", "변경 내용을 저장했습니다.", "success", event);
    sessionStorage.setItem(highlightStorageKey, String(updated.id));
    window.setTimeout(() => {
      goBack();
    }, 1200);
    return;
  }
  pushToast("저장 실패", "저장에 실패했습니다. 다시 시도하세요.", "error", event);
  saveLoading.value = false;
};

const removeSentence = async () => {
  if (!selectedSentence.value) return;
  const ok = window.confirm("선택한 문장을 삭제할까요?");
  if (!ok) return;
  const deleted = await store.deleteSentence(selectedSentence.value.id);
  if (deleted) {
    goBack();
  }
};

const prevMonth = () => {
  const current = monthCursor.value;
  monthCursor.value = new Date(current.getFullYear(), current.getMonth() - 1, 1);
};

const nextMonth = () => {
  const current = monthCursor.value;
  monthCursor.value = new Date(current.getFullYear(), current.getMonth() + 1, 1);
};

const toggleDate = async (cell: { inMonth: boolean; date: string }) => {
  if (!cell.inMonth || !selectedSentence.value) return;
  await store.togglePractice(selectedSentence.value.id, cell.date);
};

const onImageFilesSelected = async (event: Event) => {
  if (!selectedSentence.value) return;
  const input = event.target as HTMLInputElement;
  const files = Array.from(input.files ?? []);
  if (files.length === 0) return;
  if (files.length > 1) {
    store.error = "이미지는 최대 1장까지 업로드할 수 있습니다.";
    if (imageInputRef.value) {
      imageInputRef.value.value = "";
    }
    imageTriggerRef.value?.focus();
    return;
  }
  await store.uploadImages(selectedSentence.value.id, files);
  if (imageInputRef.value) {
    imageInputRef.value.value = "";
  }
  imageTriggerRef.value?.focus();
};

const deleteImage = async (panelIndex: number) => {
  if (!selectedSentence.value) return;
  await store.deleteImage(selectedSentence.value.id, panelIndex);
  imageTriggerRef.value?.focus();
};

const openImageModal = (panelIndex: number) => {
  const index = visibleImages.value.findIndex((image) => image.panelIndex === panelIndex);
  if (index === -1) return;
  lastActiveElement.value = document.activeElement as HTMLElement | null;
  modalIndex.value = index;
};

const closeImageModal = () => {
  modalIndex.value = null;
  nextTick(() => {
    lastActiveElement.value?.focus();
  });
};

const showPrevImage = () => {
  if (modalIndex.value === null) return;
  if (modalIndex.value > 0) {
    modalIndex.value -= 1;
  }
};

const showNextImage = () => {
  if (modalIndex.value === null) return;
  if (modalIndex.value < visibleImages.value.length - 1) {
    modalIndex.value += 1;
  }
};

const formatDateKey = (date: Date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

const formatMonthKey = (date: Date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  return `${year}-${month}`;
};

const formatMonthLabel = (date: Date) => {
  const year = date.getFullYear();
  const month = date.getMonth() + 1;
  return `${year}년 ${month}월`;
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

const handleModalKeydown = (event: KeyboardEvent) => {
  if (modalIndex.value === null) return;
  if (event.key === "Escape") {
    closeImageModal();
    return;
  }
  if (event.key === "ArrowLeft") {
    showPrevImage();
  } else if (event.key === "ArrowRight") {
    showNextImage();
  }
};

const triggerImagePicker = () => {
  imageInputRef.value?.click();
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

watch(
  () => props.sentenceId,
  async () => {
    await loadSentence();
  },
  { immediate: true }
);

watch(
  monthKey,
  async (value) => {
    if (selectedSentence.value) {
      await store.fetchPracticeRecords(selectedSentence.value.id, value);
    }
  },
  { immediate: false }
);

watch(
  visibleImages,
  (images) => {
    if (modalIndex.value === null) return;
    if (images.length === 0) {
      modalIndex.value = null;
      return;
    }
    if (modalIndex.value >= images.length) {
      modalIndex.value = images.length - 1;
    }
  },
  { immediate: false }
);

watch(
  modalIndex,
  (value) => {
    if (value !== null) {
      window.addEventListener("keydown", handleModalKeydown);
      nextTick(() => {
        const focusTarget = modalCloseRef.value ?? modalPanelRef.value;
        focusTarget?.focus({ preventScroll: true });
      });
      return;
    }
    window.removeEventListener("keydown", handleModalKeydown);
  },
  { immediate: false }
);

onMounted(() => {
  void loadSentence();
  nextTick(() => {
    mainPanelRef.value?.focus();
  });
});

onUnmounted(() => {
  window.removeEventListener("keydown", handleModalKeydown);
});
</script>
