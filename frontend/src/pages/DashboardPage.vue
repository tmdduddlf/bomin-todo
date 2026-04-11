<template>
  <section class="page dashboard-page">
    <header class="topbar">
      <div class="profile">
        <div class="avatar">
          <span>🧠</span>
          <div class="level">Lvl {{ quest.summary.level }}</div>
        </div>
        <div>
          <div class="role">Student</div>
          <div class="title">{{ displayName }}'s Homework</div>
        </div>
      </div>
      <div class="stars">⭐ <strong>{{ quest.summary.stars }}</strong></div>
      <button class="button-ghost" type="button" @click="logout">로그아웃</button>
    </header>

    <div
      v-if="levelUpFxVisible"
      class="levelup-overlay"
      role="status"
      aria-live="polite"
      aria-label="레벨업 효과"
    >
      <div class="levelup-burst" aria-hidden="true"></div>
      <div class="levelup-burst second" aria-hidden="true"></div>
      <div class="levelup-card">
        <div class="levelup-title">LEVEL UP!</div>
        <div class="levelup-value">Lv {{ levelUpFxLevel }}</div>
      </div>
      <div class="levelup-confetti" aria-hidden="true">
        <span v-for="piece in levelUpPieces" :key="piece" :style="levelUpPieceStyle(piece)"></span>
      </div>
    </div>

    <div class="hero">
      <h1>오늘의 숙제 등록</h1>
      <p class="small-text">생각수학, 연산 등 숙제를 추가하고 타이머로 도전하세요.</p>
      <button class="button-ghost preview-fx-btn" type="button" @click="previewLevelUpFx">
        레벨업 이펙트 미리보기
      </button>
      <button class="button-ghost preview-fx-btn" type="button" @click="goUwLab">
        UW 테스트 랩
      </button>
      <button class="button-ghost preview-fx-btn" type="button" @click="goPremiumCalculator">
        보험료 계산기
      </button>
      <button class="button-ghost preview-fx-btn" type="button" @click="goInstaLab">
        인스타 프론트 랩
      </button>
      <button class="button-ghost preview-fx-btn" type="button" @click="goRadioPage">
        라디오 버튼 샘플
      </button>
      <button class="button-ghost preview-fx-btn" type="button" @click="goCheckboxPage">
        체크박스 샘플
      </button>
    </div>

    <div class="card neo-card form-card">
      <form class="task-form" @submit.prevent="submitTask">
        <label class="field">
          <span>숙제 이름</span>
          <input v-model.trim="form.title" type="text" placeholder="예: 곱셈 연산 20문제" />
        </label>
        <label class="field">
          <span>카테고리</span>
          <input v-model.trim="form.category" list="task-categories" placeholder="생각수학" />
          <datalist id="task-categories">
            <option value="생각수학" />
            <option value="연산" />
            <option value="문제풀이" />
            <option value="복습" />
          </datalist>
        </label>
        <label class="field">
          <span>제한 시간(분)</span>
          <input v-model.number="form.timeLimitMin" type="number" min="1" max="180" />
        </label>
        <button class="button-primary" type="submit">숙제 추가</button>
      </form>
      <div v-if="formError" class="alert error">
        <strong>입력 오류</strong>
        <div>{{ formError }}</div>
      </div>
    </div>

    <div class="card neo-card list-card">
      <div class="list-header">
        <h2>등록된 숙제</h2>
        <span class="small-text">{{ quest.tasks.length }}개</span>
      </div>

      <div v-if="quest.loading" class="muted">불러오는 중...</div>
      <div v-else-if="quest.error" class="alert error">
        <strong>불러오기 실패</strong>
        <div>{{ quest.error }}</div>
      </div>
      <div v-else-if="quest.tasks.length === 0" class="empty">
        아직 등록된 숙제가 없습니다.
      </div>

      <div v-else class="task-list">
        <article
          v-for="task in quest.tasks"
          :key="task.id"
          class="task-card"
          :class="{ completed: task.completed, editing: editingTaskId === task.id }"
        >
          <div class="task-meta">
            <span class="pill">{{ task.category }}</span>
            <span class="small-text">{{ formatMinutes(task.timeLimitSec) }}</span>
            <span v-if="task.completed" class="status done">DONE</span>
          </div>
          <template v-if="editingTaskId === task.id">
            <form class="task-edit-form" @submit.prevent="saveTaskEdit(task)">
              <label class="field">
                <span>숙제 이름</span>
                <input v-model.trim="editForm.title" type="text" placeholder="예: 곱셈 연산 20문제" />
              </label>
              <label class="field">
                <span>카테고리</span>
                <input v-model.trim="editForm.category" list="task-categories" placeholder="생각수학" />
              </label>
              <label class="field">
                <span>제한 시간(분)</span>
                <input v-model.number="editForm.timeLimitMin" type="number" min="1" max="180" />
              </label>
              <div class="task-edit-actions">
                <button class="button-primary" type="submit" :disabled="savingEdit">수정 저장</button>
                <button class="button-ghost" type="button" :disabled="savingEdit" @click="cancelTaskEdit">
                  취소
                </button>
              </div>
            </form>
            <div v-if="editError" class="alert error task-edit-error">
              <strong>수정 오류</strong>
              <div>{{ editError }}</div>
            </div>
          </template>
          <template v-else>
            <div class="task-title">{{ task.title }}</div>
            <div class="task-actions">
              <button
                class="button-primary"
                type="button"
                :disabled="task.completed || isEditingLocked"
                @click="startTask(task)"
              >
                타이머 시작
              </button>
              <button class="button-ghost" type="button" :disabled="isEditingLocked" @click="toggleComplete(task)">
                {{ task.completed ? "완료 취소" : "완료 처리" }}
              </button>
              <button
                v-if="!task.completed"
                class="button-ghost"
                type="button"
                :disabled="isEditingLocked"
                @click="beginTaskEdit(task)"
              >
                수정
              </button>
              <button class="button-ghost danger" type="button" :disabled="isEditingLocked" @click="removeTask(task)">
                삭제
              </button>
            </div>
          </template>
        </article>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";
import { useQuestStore, type QuestTask } from "../stores/quest";

const router = useRouter();
const auth = useAuthStore();
const quest = useQuestStore();

const form = reactive({
  title: "",
  category: "생각수학",
  timeLimitMin: 15,
});

const formError = ref("");
const editingTaskId = ref<number | null>(null);
const savingEdit = ref(false);
const editError = ref("");
const editForm = reactive({
  title: "",
  category: "생각수학",
  timeLimitMin: 15,
});
const levelUpFxVisible = ref(false);
const levelUpFxLevel = ref(0);
const levelUpPieces = Array.from({ length: 18 }, (_, index) => index);
let levelUpFxTimer: number | null = null;

const displayName = computed(() => auth.user?.username ?? "Player");
const isEditingLocked = computed(() => editingTaskId.value !== null);

onMounted(async () => {
  await auth.loadSession();
  if (!auth.loggedIn) {
    router.replace("/login");
    return;
  }
  try {
    await quest.loadTasks();
    tryPlayPendingLevelUpFx();
  } catch (err) {
    if (err instanceof Error && err.message === "unauthorized") {
      router.replace("/login");
      return;
    }
  }
});

onBeforeUnmount(() => {
  if (typeof window !== "undefined" && levelUpFxTimer !== null) {
    window.clearTimeout(levelUpFxTimer);
  }
});

watch(
  () => quest.levelUpFxToken,
  () => {
    tryPlayPendingLevelUpFx();
  }
);

const formatMinutes = (timeLimitSec: number) => {
  const minutes = Math.max(1, Math.round(timeLimitSec / 60));
  return `${minutes}분`;
};

const levelUpPieceStyle = (index: number) => {
  const colors = ["#1fe76b", "#ffd44d", "#3ec7d8", "#ff8f6b"];
  const left = 4 + ((index * 13) % 92);
  return {
    left: `${left}%`,
    background: colors[index % colors.length],
    animationDelay: `${(index % 6) * 0.08}s`,
  };
};

const playLevelUpFx = (level: number) => {
  levelUpFxLevel.value = Math.max(0, level);
  levelUpFxVisible.value = false;
  if (typeof window !== "undefined" && levelUpFxTimer !== null) {
    window.clearTimeout(levelUpFxTimer);
  }
  if (typeof window !== "undefined") {
    window.requestAnimationFrame(() => {
      levelUpFxVisible.value = true;
    });
    levelUpFxTimer = window.setTimeout(() => {
      levelUpFxVisible.value = false;
      levelUpFxTimer = null;
    }, 1900);
  }
};

const tryPlayPendingLevelUpFx = () => {
  if (!quest.hasPendingLevelUpEffect) return;
  const level = quest.levelUpFxLevel ?? quest.summary.level;
  quest.consumeLevelUpEffect();
  playLevelUpFx(level);
};

const previewLevelUpFx = () => {
  quest.triggerLevelUpEffect(quest.summary.level + 1);
};

const goUwLab = () => {
  router.push("/uw-sim");
};

const goPremiumCalculator = () => {
  router.push("/premium-calculator-packages");
};

const goInstaLab = () => {
  router.push("/insta-lab");
};

const goRadioPage = () => {
  router.push("/radio-page");
};

const goCheckboxPage = () => {
  router.push("/checkbox-page");
};

const submitTask = async () => {
  formError.value = "";
  if (!form.title || !form.category) {
    formError.value = "숙제 이름과 카테고리를 입력하세요.";
    return;
  }
  const minutes = Number.isFinite(form.timeLimitMin)
    ? Math.max(1, Math.floor(form.timeLimitMin))
    : 1;
  const timeLimitSec = minutes * 60;
  try {
    await quest.createTask({
      title: form.title,
      category: form.category,
      timeLimitSec,
    });
    form.title = "";
  } catch (err) {
    formError.value = "저장에 실패했습니다.";
  }
};

const normalizeMinutes = (value: number) => {
  if (!Number.isFinite(value)) {
    return 1;
  }
  return Math.min(180, Math.max(1, Math.floor(value)));
};

const beginTaskEdit = (task: QuestTask) => {
  if (task.completed) {
    return;
  }
  editingTaskId.value = task.id;
  editError.value = "";
  editForm.title = task.title;
  editForm.category = task.category;
  editForm.timeLimitMin = Math.max(1, Math.round(task.timeLimitSec / 60));
};

const cancelTaskEdit = () => {
  editingTaskId.value = null;
  savingEdit.value = false;
  editError.value = "";
};

const saveTaskEdit = async (task: QuestTask) => {
  editError.value = "";
  if (task.completed) {
    editError.value = "완료된 숙제는 수정할 수 없습니다.";
    return;
  }
  const title = editForm.title.trim();
  const category = editForm.category.trim();
  if (!title || !category) {
    editError.value = "숙제 이름과 카테고리를 입력하세요.";
    return;
  }
  const timeLimitMin = normalizeMinutes(editForm.timeLimitMin);
  editForm.timeLimitMin = timeLimitMin;
  const payload: Partial<{
    title: string;
    category: string;
    timeLimitSec: number;
  }> = {};
  if (title !== task.title) {
    payload.title = title;
  }
  if (category !== task.category) {
    payload.category = category;
  }
  const timeLimitSec = timeLimitMin * 60;
  if (timeLimitSec !== task.timeLimitSec) {
    payload.timeLimitSec = timeLimitSec;
  }
  if (Object.keys(payload).length === 0) {
    cancelTaskEdit();
    return;
  }
  savingEdit.value = true;
  try {
    await quest.updateTask(task.id, payload);
    cancelTaskEdit();
  } catch (err) {
    editError.value = "수정에 실패했습니다.";
  } finally {
    savingEdit.value = false;
  }
};

const startTask = (task: QuestTask) => {
  quest.startQuest(task);
  router.push("/timer");
};

const toggleComplete = async (task: QuestTask) => {
  await quest.updateTask(task.id, { completed: !task.completed });
};

const removeTask = async (task: QuestTask) => {
  await quest.deleteTask(task.id);
};

const logout = async () => {
  await auth.logout();
  router.push("/login");
};
</script>

<style scoped>
.dashboard-page {
  padding-bottom: 90px;
}

.topbar {
  display: grid;
  grid-template-columns: 1fr auto auto;
  align-items: center;
  gap: 12px;
}

.profile {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  position: relative;
  width: 54px;
  height: 54px;
  border-radius: 50%;
  background: linear-gradient(140deg, #a7f3ce, #65d7ff);
  display: grid;
  place-items: center;
  font-size: 24px;
  border: 3px solid var(--color-ink);
}

.level {
  position: absolute;
  bottom: -8px;
  right: -6px;
  background: var(--color-primary);
  border-radius: 999px;
  padding: 2px 8px;
  font-size: 10px;
  font-weight: 800;
  border: 2px solid var(--color-ink);
}

.role {
  font-size: 12px;
  font-weight: 700;
  color: var(--color-muted);
}

.title {
  font-weight: 900;
}

.stars {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 800;
}

.hero {
  margin: 18px 0;
  display: grid;
  gap: 10px;
}

.preview-fx-btn {
  width: fit-content;
}

.form-card {
  margin-bottom: 18px;
}

.task-form {
  display: grid;
  gap: 12px;
}

.field {
  display: grid;
  gap: 6px;
  font-weight: 700;
}

.field input {
  border: 2px solid rgba(16, 34, 22, 0.15);
  border-radius: 14px;
  padding: 10px 12px;
  font-size: 14px;
}

.list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.task-list {
  display: grid;
  gap: 12px;
  margin-top: 12px;
}

.task-card {
  border: 2px solid rgba(16, 34, 22, 0.15);
  border-radius: 16px;
  padding: 12px;
  background: var(--color-surface);
  display: grid;
  gap: 10px;
}

.task-card.completed {
  opacity: 0.7;
}

.task-card.editing {
  border-color: var(--color-ink);
  box-shadow: 4px 4px 0 rgba(16, 34, 22, 0.45);
}

.task-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.task-title {
  font-weight: 800;
}

.status.done {
  font-size: 10px;
  font-weight: 800;
  background: #1fe76b;
  padding: 2px 8px;
  border-radius: 999px;
}

.task-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.task-actions .button-primary {
  width: auto;
  padding: 10px 14px;
  font-size: 14px;
  box-shadow: none;
}

.task-edit-form {
  border: 2px dashed rgba(16, 34, 22, 0.25);
  border-radius: 14px;
  padding: 10px;
  background: rgba(31, 231, 107, 0.08);
  display: grid;
  gap: 10px;
}

.task-edit-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.task-edit-actions .button-primary {
  width: auto;
  padding: 10px 14px;
  font-size: 14px;
  box-shadow: none;
}

.task-edit-error {
  margin-top: -2px;
}

.danger {
  color: #a11;
}

.empty {
  margin-top: 12px;
  font-weight: 700;
  color: var(--color-muted);
}

.levelup-overlay {
  position: fixed;
  inset: 0;
  z-index: 40;
  pointer-events: none;
  display: grid;
  place-items: center;
}

.levelup-card {
  background: #fff6b3;
  border: 4px solid var(--color-ink);
  border-radius: 22px;
  padding: 18px 22px;
  min-width: 220px;
  text-align: center;
  box-shadow: 10px 10px 0 rgba(16, 34, 22, 0.65);
  animation: levelup-pop 0.5s ease-out both;
}

.levelup-title {
  font-size: 14px;
  font-weight: 900;
  letter-spacing: 0.18em;
}

.levelup-value {
  margin-top: 8px;
  font-size: 34px;
  font-weight: 900;
  line-height: 1;
}

.levelup-burst {
  position: absolute;
  width: 260px;
  height: 260px;
  border: 12px solid rgba(255, 212, 77, 0.8);
  border-radius: 50%;
  animation: levelup-ring 0.8s ease-out both;
}

.levelup-burst.second {
  border-color: rgba(31, 231, 107, 0.7);
  animation-delay: 0.12s;
}

.levelup-confetti {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.levelup-confetti span {
  position: absolute;
  top: -8px;
  width: 11px;
  height: 22px;
  border-radius: 3px;
  animation: levelup-confetti 1.2s ease-in forwards;
}

@keyframes levelup-pop {
  0% {
    transform: scale(0.6) rotate(-3deg);
    opacity: 0;
  }
  70% {
    transform: scale(1.05) rotate(1deg);
    opacity: 1;
  }
  100% {
    transform: scale(1) rotate(0deg);
    opacity: 1;
  }
}

@keyframes levelup-ring {
  0% {
    transform: scale(0.45);
    opacity: 0.85;
  }
  100% {
    transform: scale(1.2);
    opacity: 0;
  }
}

@keyframes levelup-confetti {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 1;
  }
  100% {
    transform: translateY(105vh) rotate(250deg);
    opacity: 0;
  }
}
</style>
