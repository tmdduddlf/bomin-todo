<template>
  <div class="shell">
    <header class="topbar">
      <div class="brand">
        <span class="brand-dot"></span>
        Bomin
        <span class="season-chip">Merry</span>
      </div>
      <div class="holiday-garland" aria-hidden="true">
        <span class="light red"></span>
        <span class="light gold"></span>
        <span class="light green"></span>
        <span class="light red"></span>
        <span class="light gold"></span>
      </div>
      <nav class="nav">
        <button class="nav-btn">Today</button>
        <button class="nav-btn ghost">Archive</button>
      </nav>
      <div class="top-actions">
        <button class="cta ghost">Focus Mode</button>
        <button class="cta" @click="toggleTheme">
          {{ theme === "light" ? "Dark" : "Light" }}
        </button>
      </div>
    </header>

    <section class="hero reveal" data-reveal>
      <div class="hero-text">
        <p class="eyebrow">Day by Day Planner</p>
        <h1>보민이의 하루를 담는 미니멀 플래너</h1>
        <p class="sub">
          날짜별 투두를 간결하게 정리하고, 오늘의 집중을 시각적으로 관리합니다.
        </p>
        <div class="date-select">
          <label for="date">Date</label>
          <input id="date" type="date" v-model="selectedDate" @change="onDateInput" />
        </div>
      </div>

      <div class="hero-card">
        <div class="santa-hat" aria-hidden="true"></div>
        <div class="hero-meta">
          <span class="chip">Today</span>
          <span class="date-label">{{ selectedDate }}</span>
        </div>
        <div class="stat">
          <div class="stat-value">{{ done }}/{{ total }}</div>
          <div class="stat-label">Completed</div>
        </div>
        <div class="progress">
          <div class="progress-bar" :style="{ width: progressWidth }"></div>
        </div>
        <img class="hero-image" :src="heroImage" alt="Minimal planner illustration" />
        <div class="hero-visual" aria-hidden="true">
          <div class="orb orb-a"></div>
          <div class="orb orb-b"></div>
          <div class="orb orb-c"></div>
        </div>
      </div>
    </section>

    <section class="composer reveal" data-reveal>
      <div class="input-stack">
        <span class="input-label">새로운 투두</span>
        <input
          v-model="newTitle"
          class="title-input"
          type="text"
          placeholder="오늘 하고 싶은 일을 적어보세요."
          @keyup.enter="addTodo"
        />
      </div>
      <div class="priority-stack">
        <span class="input-label">우선순위</span>
        <select v-model="newPriority" class="priority-select" :class="priorityClass(newPriority)">
          <option v-for="option in priorities" :key="option.value" :value="option.value">
            {{ option.label }}
          </option>
        </select>
      </div>
      <button class="add-btn" @click="addTodo">추가하기</button>
    </section>

    <section class="calendar reveal" data-reveal>
      <div class="calendar-head">
        <div>
          <p class="eyebrow">Calendar</p>
          <h2>{{ monthLabel }}</h2>
        </div>
        <div class="calendar-actions">
          <button class="nav-btn ghost" @click="moveMonth(-1)">이전</button>
          <button class="nav-btn" @click="moveMonth(1)">다음</button>
        </div>
      </div>
      <div class="weekdays">
        <span v-for="day in weekDays" :key="day">{{ day }}</span>
      </div>
      <div class="calendar-grid">
        <button
          v-for="(day, index) in monthGrid"
          :key="index"
          class="calendar-cell"
          :class="{
            empty: !day,
            selected: day && isSelected(day),
            today: day && isToday(day)
          }"
          @click="day && selectDay(day)"
        >
          <span v-if="day">{{ day }}</span>
        </button>
      </div>
    </section>

    <section class="list reveal" data-reveal>
      <div v-if="store.error" class="error">
        <div class="error-text">{{ store.error }}</div>
        <button class="error-btn" @click="loadTodos">다시 시도</button>
      </div>

      <div v-if="store.loading" class="cards">
        <div v-for="n in 3" :key="n" class="card skeleton"></div>
      </div>
      <div v-else-if="store.items.length === 0" class="empty">
        <div class="empty-card">
          <span class="empty-title">아직 작성된 투두가 없어요.</span>
          <span class="empty-sub">오늘의 목표를 한 줄로 시작해보세요.</span>
        </div>
      </div>
      <div v-else class="cards" @dragover.prevent @drop="dropToEnd">
        <article
          v-for="(todo, index) in store.items"
          :key="todo.id"
          class="card"
          :class="{
            dragging: draggingId === todo.id,
            'drag-over': overId === todo.id
          }"
          :style="{ animationDelay: `${index * 60}ms` }"
          draggable="true"
          @dragstart="startDrag(todo.id)"
          @dragover.prevent="dragOver(todo.id)"
          @drop="dropOn(todo.id)"
          @dragend="endDrag"
        >
          <div class="drag-handle" aria-hidden="true">⋮⋮</div>
          <label class="checkbox">
            <input type="checkbox" :checked="todo.completed" @change="toggle(todo)" />
            <span></span>
          </label>
          <input
            class="card-title"
            :class="{ done: todo.completed }"
            :value="todo.title"
            @change="edit(todo, $event)"
          />
          <select
            class="priority-select small"
            :class="priorityClass(todo.priority)"
            :value="todo.priority"
            @change="setPriority(todo, $event)"
          >
            <option v-for="option in priorities" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
          <button class="delete-btn" @click="remove(todo.id)">삭제</button>
        </article>
        <div v-if="isDragging" class="drop-zone">끝으로 이동</div>
      </div>
    </section>

    <section class="diagnostics reveal" data-reveal>
      <div class="diagnostics-head">
        <div>
          <p class="eyebrow">Diagnostics</p>
          <h2>오류 로그</h2>
        </div>
        <div class="diagnostics-actions">
          <button class="nav-btn ghost" @click="toggleLogs">
            {{ showLogs ? "숨기기" : "로그 보기" }}
          </button>
          <button class="nav-btn" :disabled="logLoading" @click="loadClientErrors">
            새로고침
          </button>
        </div>
      </div>

      <div v-if="showLogs" class="log-panel">
        <div v-if="logLoading" class="log-state">불러오는 중...</div>
        <div v-else-if="logError" class="log-state error">{{ logError }}</div>
        <div v-else-if="logNotice" class="log-state notice">{{ logNotice }}</div>
        <div v-else-if="logItems.length === 0" class="log-state">
          아직 기록된 로그가 없습니다.
        </div>
        <div v-else class="log-list">
          <article v-for="log in logItems" :key="log.id" class="log-card">
            <div class="log-meta">
              <span class="chip">#{{ log.id }}</span>
              <span class="log-time">{{ formatLogTime(log.createdAt) }}</span>
            </div>
            <div class="log-message">{{ log.message }}</div>
            <pre v-if="log.stack" class="log-stack">{{ log.stack }}</pre>
            <div class="log-details">
              <span v-if="log.url">{{ log.url }}</span>
              <span v-if="log.userAgent">{{ log.userAgent }}</span>
            </div>
          </article>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { API_BASE } from "./api";
import { getLocalClientErrors, LocalClientErrorLog } from "./logStore";
import { useTodoStore } from "./stores/todos";
import heroImage from "./assets/hero-photo.svg";

const store = useTodoStore();
interface ClientErrorLog {
  id: number;
  message: string;
  stack?: string | null;
  url?: string | null;
  userAgent?: string | null;
  context?: string | null;
  createdAt: string;
  source?: "local";
}
const formatDate = (date: Date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

const selectedDate = ref(formatDate(new Date()));
const calendarMonth = ref(new Date());
const newTitle = ref("");
const newPriority = ref<"HIGH" | "MEDIUM" | "LOW">("MEDIUM");
const theme = ref("light");
const draggingId = ref<number | null>(null);
const overId = ref<number | null>(null);
const showLogs = ref(false);
const logItems = ref<ClientErrorLog[]>([]);
const logLoading = ref(false);
const logError = ref<string | null>(null);
const logNotice = ref<string | null>(null);

const priorities = [
  { value: "HIGH", label: "높음" },
  { value: "MEDIUM", label: "보통" },
  { value: "LOW", label: "낮음" }
];

const weekDays = ["일", "월", "화", "수", "목", "금", "토"];

const total = computed(() => store.items.length);
const done = computed(() => store.items.filter((item) => item.completed).length);
const progressWidth = computed(() => {
  if (total.value === 0) return "0%";
  return `${Math.round((done.value / total.value) * 100)}%`;
});
const isDragging = computed(() => draggingId.value !== null);

const monthLabel = computed(() =>
  new Intl.DateTimeFormat("ko-KR", { year: "numeric", month: "long" }).format(
    calendarMonth.value
  )
);

const monthGrid = computed(() => {
  const year = calendarMonth.value.getFullYear();
  const month = calendarMonth.value.getMonth();
  const firstDay = new Date(year, month, 1).getDay();
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const grid: Array<number | null> = Array.from({ length: firstDay }, () => null);
  for (let day = 1; day <= daysInMonth; day += 1) {
    grid.push(day);
  }
  const trailing = (7 - (grid.length % 7)) % 7;
  for (let i = 0; i < trailing; i += 1) {
    grid.push(null);
  }
  return grid;
});

const toggleTheme = () => {
  theme.value = theme.value === "light" ? "dark" : "light";
  document.documentElement.setAttribute("data-theme", theme.value);
  localStorage.setItem("theme", theme.value);
};

const loadTodos = async () => {
  await store.fetchByDate(selectedDate.value);
};

const setDate = async (dateString: string) => {
  selectedDate.value = dateString;
  calendarMonth.value = new Date(`${dateString}T00:00:00`);
  await loadTodos();
};

const onDateInput = async () => {
  await setDate(selectedDate.value);
};

const addTodo = async () => {
  const title = newTitle.value.trim();
  if (!title) return;
  await store.addTodo(selectedDate.value, title, newPriority.value);
  newTitle.value = "";
};

const toggle = async (todo: Parameters<typeof store.updateTodo>[0]) => {
  await store.updateTodo(todo, { completed: !todo.completed });
};

const edit = async (todo: Parameters<typeof store.updateTodo>[0], event: Event) => {
  const target = event.target as HTMLInputElement;
  const title = target.value.trim();
  if (!title) {
    target.value = todo.title;
    return;
  }
  await store.updateTodo(todo, { title });
};

const setPriority = async (todo: Parameters<typeof store.updateTodo>[0], event: Event) => {
  const target = event.target as HTMLSelectElement;
  await store.updateTodo(todo, { priority: target.value as "HIGH" | "MEDIUM" | "LOW" });
};

const priorityClass = (value: "HIGH" | "MEDIUM" | "LOW") => `priority-${value.toLowerCase()}`;

const remove = async (id: number) => {
  await store.deleteTodo(id);
};

const startDrag = (id: number) => {
  draggingId.value = id;
};

const dragOver = (id: number) => {
  if (draggingId.value === id) return;
  overId.value = id;
};

const endDrag = () => {
  draggingId.value = null;
  overId.value = null;
};

const persistOrder = async () => {
  await store.persistOrder(
    selectedDate.value,
    store.items.map((item) => item.id)
  );
};

const reorder = (fromId: number, toId: number) => {
  if (fromId === toId) return;
  const list = [...store.items];
  const fromIndex = list.findIndex((item) => item.id === fromId);
  const toIndex = list.findIndex((item) => item.id === toId);
  if (fromIndex === -1 || toIndex === -1) return;
  const [moved] = list.splice(fromIndex, 1);
  list.splice(toIndex, 0, moved);
  store.items = list;
};

const dropOn = async (id: number) => {
  if (draggingId.value === null) return;
  reorder(draggingId.value, id);
  await persistOrder();
  endDrag();
};

const dropToEnd = async () => {
  if (draggingId.value === null) return;
  const list = [...store.items];
  const fromIndex = list.findIndex((item) => item.id === draggingId.value);
  if (fromIndex === -1) return;
  const [moved] = list.splice(fromIndex, 1);
  list.push(moved);
  store.items = list;
  await persistOrder();
  endDrag();
};

const moveMonth = (offset: number) => {
  const year = calendarMonth.value.getFullYear();
  const month = calendarMonth.value.getMonth();
  calendarMonth.value = new Date(year, month + offset, 1);
};

const selectDay = async (day: number) => {
  const year = calendarMonth.value.getFullYear();
  const month = calendarMonth.value.getMonth();
  await setDate(formatDate(new Date(year, month, day)));
};

const isSelected = (day: number) => {
  const year = calendarMonth.value.getFullYear();
  const month = calendarMonth.value.getMonth();
  return selectedDate.value === formatDate(new Date(year, month, day));
};

const isToday = (day: number) => {
  const year = calendarMonth.value.getFullYear();
  const month = calendarMonth.value.getMonth();
  return formatDate(new Date()) === formatDate(new Date(year, month, day));
};

const formatLogTime = (value: string) =>
  new Date(value).toLocaleString("ko-KR", { hour12: false });

const loadClientErrors = async () => {
  logLoading.value = true;
  logError.value = null;
  logNotice.value = null;
  try {
    const res = await fetch(`${API_BASE}/api/client-errors?limit=200`);
    if (!res.ok) {
      logError.value = "로그를 불러오지 못했습니다.";
      return;
    }
    logItems.value = await res.json();
  } catch (error) {
    console.error("loadClientErrors failed", error);
    const message = error instanceof Error ? error.message : String(error);
    alert(`오류 로그 조회 실패: ${message}`);
    logError.value = "네트워크 오류가 발생했습니다.";
    logItems.value = getLocalClientErrors();
    if (logItems.value.length > 0) {
      logNotice.value = "백엔드 연결 실패로 로컬 로그를 표시합니다.";
    }
  } finally {
    logLoading.value = false;
  }
};

const toggleLogs = async () => {
  showLogs.value = !showLogs.value;
  if (showLogs.value && logItems.value.length === 0) {
    await loadClientErrors();
  }
};

onMounted(() => {
  const savedTheme = localStorage.getItem("theme");
  theme.value = savedTheme === "dark" ? "dark" : "light";
  document.documentElement.setAttribute("data-theme", theme.value);

  const onScroll = () => {
    document.documentElement.style.setProperty("--scrollY", `${window.scrollY}px`);
  };
  onScroll();
  window.addEventListener("scroll", onScroll, { passive: true });

  const revealItems = document.querySelectorAll<HTMLElement>("[data-reveal]");
  const observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) entry.target.classList.add("is-visible");
      });
    },
    { threshold: 0.2 }
  );
  revealItems.forEach((item) => observer.observe(item));

  loadTodos();
});
</script>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=Fraunces:wght@500;600;700&family=Sora:wght@300;400;500;600&family=Noto+Sans+KR:wght@300;400;500;600&display=swap");

:global(:root) {
  color-scheme: light;
  --scrollY: 0px;
  --pine: #0f3d2e;
  --berry: #b91c1c;
  --gold: #f59e0b;
  --cream: #fff7e6;
  --ice: #f3f6ff;
  --bg: radial-gradient(circle at top, #fff3db 0%, #fdecea 40%, #e7f1ea 100%);
  --text: #1c1a17;
  --muted: #7c6f63;
  --panel: rgba(255, 255, 255, 0.92);
  --panel-strong: #ffffff;
  --accent: var(--pine);
  --accent-soft: rgba(15, 61, 46, 0.16);
  --shadow: rgba(28, 25, 23, 0.14);
  --danger: #b91c1c;
  --danger-bg: rgba(185, 28, 28, 0.12);
}

:global(html[data-theme="dark"]) {
  color-scheme: dark;
  --pine: #6ee7b7;
  --berry: #f87171;
  --gold: #fbbf24;
  --cream: #0b1110;
  --ice: #0f172a;
  --bg: radial-gradient(circle at top, #10241d 0%, #0b1a15 45%, #070c0f 100%);
  --text: #f8fafc;
  --muted: #cbd5f5;
  --panel: rgba(12, 24, 20, 0.92);
  --panel-strong: rgba(10, 18, 16, 0.98);
  --accent: #e2e8f0;
  --accent-soft: rgba(226, 232, 240, 0.12);
  --shadow: rgba(2, 6, 23, 0.6);
  --danger: #f87171;
  --danger-bg: rgba(248, 113, 113, 0.16);
}

:global(body) {
  margin: 0;
  font-family: "Sora", "Noto Sans KR", "Apple SD Gothic Neo", sans-serif;
  background: var(--bg);
  color: var(--text);
  overflow-x: hidden;
  position: relative;
}

.shell::after {
  content: "";
  position: absolute;
  inset: 120px -40px auto;
  height: 160px;
  background: radial-gradient(circle at 10% 50%, rgba(185, 28, 28, 0.08), transparent 55%),
    radial-gradient(circle at 50% 40%, rgba(245, 158, 11, 0.08), transparent 60%),
    radial-gradient(circle at 90% 60%, rgba(15, 61, 46, 0.08), transparent 55%);
  pointer-events: none;
  z-index: -1;
}

.shell {
  max-width: 1100px;
  margin: 0 auto;
  padding: 40px 24px 100px;
  display: grid;
  gap: 32px;
  position: relative;
  z-index: 1;
}

.shell::before {
  content: "";
  position: absolute;
  inset: -40px -20px;
  background-image: radial-gradient(circle, rgba(255, 255, 255, 0.7) 0 1px, transparent 2px),
    radial-gradient(circle, rgba(185, 28, 28, 0.2) 0 1px, transparent 2px);
  background-size: 120px 120px, 200px 200px;
  opacity: 0.25;
  z-index: -1;
  pointer-events: none;
}

.topbar {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 16px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.holiday-garland {
  justify-self: center;
  align-self: center;
  display: inline-flex;
  gap: 8px;
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.75);
  border: 1px solid rgba(185, 28, 28, 0.15);
  box-shadow: 0 12px 24px rgba(15, 23, 42, 0.08);
}

.holiday-garland::before {
  content: "";
  position: absolute;
  width: 160px;
  height: 12px;
  border-bottom: 2px solid rgba(15, 61, 46, 0.35);
  border-radius: 999px;
  transform: translateY(10px);
  opacity: 0.7;
}

.holiday-garland .light {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  box-shadow: 0 0 8px currentColor;
}

.holiday-garland .red {
  background: #dc2626;
  color: rgba(220, 38, 38, 0.6);
}

.holiday-garland .gold {
  background: #f59e0b;
  color: rgba(245, 158, 11, 0.6);
}

.holiday-garland .green {
  background: #15803d;
  color: rgba(21, 128, 61, 0.6);
}

.season-chip {
  padding: 3px 10px;
  border-radius: 999px;
  background: rgba(185, 28, 28, 0.12);
  color: var(--berry);
  font-size: 11px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}
.brand-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: linear-gradient(140deg, var(--berry), var(--gold));
}

.nav {
  display: inline-flex;
  justify-content: center;
  gap: 12px;
}

.nav-btn {
  border: none;
  background: var(--accent);
  color: var(--panel-strong);
  padding: 8px 16px;
  border-radius: 999px;
  font-weight: 500;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.nav-btn.ghost {
  background: rgba(185, 28, 28, 0.08);
  color: var(--berry);
}

.nav-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 24px var(--shadow);
}

.top-actions {
  display: inline-flex;
  gap: 10px;
}

.cta {
  border: 1px solid rgba(185, 28, 28, 0.24);
  background: var(--panel-strong);
  color: var(--accent);
  padding: 8px 16px;
  border-radius: 10px;
  cursor: pointer;
}

.cta.ghost {
  border-color: transparent;
  background: rgba(15, 61, 46, 0.12);
  color: var(--pine);
}

.hero {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 32px;
  align-items: center;
  position: relative;
}

.hero::before {
  content: "";
  position: absolute;
  left: -8%;
  right: -8%;
  top: -24px;
  height: 36px;
  border-bottom: 4px solid rgba(15, 61, 46, 0.35);
  border-radius: 0 0 55% 55%;
  box-shadow: 0 10px 24px rgba(15, 61, 46, 0.15);
  background-image: radial-gradient(circle, rgba(220, 38, 38, 0.55) 0 4px, transparent 5px),
    radial-gradient(circle, rgba(245, 158, 11, 0.55) 0 4px, transparent 5px),
    radial-gradient(circle, rgba(21, 128, 61, 0.55) 0 4px, transparent 5px);
  background-size: 120px 20px, 120px 20px, 120px 20px;
  background-position: 10px 10px, 50px 14px, 90px 12px;
  pointer-events: none;
}

.hero-text {
  display: grid;
  gap: 16px;
}

.eyebrow {
  text-transform: uppercase;
  letter-spacing: 0.3em;
  font-size: 11px;
  color: var(--muted);
  margin: 0;
}

h1 {
  font-family: "Fraunces", serif;
  font-size: 44px;
  margin: 0;
  line-height: 1.1;
}

h2 {
  margin: 0;
  font-size: 26px;
}

.sub {
  margin: 0;
  color: var(--muted);
  font-size: 16px;
}

.date-select {
  display: grid;
  gap: 6px;
  width: fit-content;
}

.date-select label {
  font-size: 12px;
  color: var(--muted);
}

.date-select input {
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(15, 23, 42, 0.15);
  background: var(--panel-strong);
  color: var(--text);
}

.hero-card {
  position: relative;
  padding: 28px;
  border-radius: 26px;
  background: linear-gradient(140deg, var(--pine), var(--berry));
  color: var(--panel-strong);
  overflow: hidden;
  box-shadow: 0 30px 60px var(--shadow);
  transform: translateY(calc(var(--scrollY) * -0.02));
  transition: transform 0.2s ease;
}

.santa-hat {
  position: absolute;
  top: -14px;
  left: 18px;
  width: 70px;
  height: 50px;
  background: linear-gradient(140deg, #dc2626, #b91c1c);
  border-radius: 0 0 16px 6px;
  transform: rotate(-12deg);
  box-shadow: 0 12px 20px rgba(0, 0, 0, 0.25);
}

.santa-hat::before {
  content: "";
  position: absolute;
  inset: auto 0 -6px;
  height: 12px;
  background: #f9fafb;
  border-radius: 999px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.2);
}

.santa-hat::after {
  content: "";
  position: absolute;
  right: -10px;
  top: 6px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: #f9fafb;
  box-shadow: 0 6px 14px rgba(0, 0, 0, 0.25);
}

.hero-card::after {
  content: "";
  position: absolute;
  inset: 0;
  background-image: radial-gradient(circle at 15% 20%, rgba(255, 255, 255, 0.14) 0 1px, transparent 2px),
    radial-gradient(circle at 70% 30%, rgba(255, 255, 255, 0.12) 0 1px, transparent 2px);
  opacity: 0.5;
  pointer-events: none;
}

.hero-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  margin-bottom: 20px;
}

.chip {
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
}

.stat {
  display: grid;
  gap: 4px;
}

.stat-value {
  font-size: 36px;
  font-weight: 600;
}

.stat-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.progress {
  height: 6px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.15);
  margin: 14px 0 20px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #f97316, var(--gold), #fef3c7);
  transition: width 0.3s ease;
}

.hero-image {
  width: 100%;
  max-width: 330px;
  margin-top: 10px;
  opacity: 0.95;
  transform: translateY(calc(var(--scrollY) * 0.01));
  filter: drop-shadow(0 16px 30px rgba(0, 0, 0, 0.2));
}

:global(html[data-theme="dark"]) .hero-image {
  filter: drop-shadow(0 18px 40px rgba(0, 0, 0, 0.6)) brightness(1.05);
}

.hero-visual {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  opacity: 0.7;
  animation: float 8s ease-in-out infinite;
}

.orb-a {
  width: 160px;
  height: 160px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.55), transparent 70%);
  top: -40px;
  right: -50px;
}

.orb-b {
  width: 220px;
  height: 220px;
  background: radial-gradient(circle, rgba(185, 28, 28, 0.4), transparent 70%);
  bottom: -80px;
  left: -60px;
  animation-delay: 1.5s;
}

.orb-c {
  width: 120px;
  height: 120px;
  background: radial-gradient(circle, rgba(245, 158, 11, 0.5), transparent 70%);
  bottom: 20px;
  right: 40px;
  animation-delay: 3s;
}

.composer {
  display: grid;
  grid-template-columns: 1fr 140px auto;
  gap: 16px;
  align-items: end;
}

.input-stack,
.priority-stack {
  display: grid;
  gap: 8px;
}

.input-label {
  font-size: 12px;
  color: var(--muted);
}

.title-input {
  padding: 14px 16px;
  border-radius: 14px;
  border: 1px solid rgba(15, 23, 42, 0.15);
  font-size: 16px;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
  background: var(--panel-strong);
  color: var(--text);
}

.title-input:focus {
  outline: none;
  border-color: rgba(185, 28, 28, 0.5);
  box-shadow: 0 0 0 4px rgba(185, 28, 28, 0.15);
}

.priority-select {
  padding: 12px 12px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.15);
  background: var(--panel-strong);
  color: var(--text);
  font-size: 14px;
}

.priority-select.small {
  padding: 8px 10px;
  font-size: 12px;
}

.priority-high {
  border-color: rgba(239, 68, 68, 0.4);
  color: #ef4444;
}

.priority-medium {
  border-color: rgba(16, 185, 129, 0.4);
  color: #10b981;
}

.priority-low {
  border-color: rgba(59, 130, 246, 0.4);
  color: #3b82f6;
}

.add-btn {
  padding: 14px 22px;
  border-radius: 14px;
  border: none;
  background: linear-gradient(120deg, var(--pine), #14532d);
  color: var(--panel-strong);
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.add-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 18px 30px var(--shadow);
}

.calendar {
  display: grid;
  gap: 18px;
  background: var(--panel);
  border-radius: 24px;
  padding: 24px;
  box-shadow: 0 28px 60px rgba(15, 23, 42, 0.12);
  border: 1px solid rgba(185, 28, 28, 0.08);
}

.calendar-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.calendar-actions {
  display: inline-flex;
  gap: 10px;
}

.weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  font-size: 12px;
  color: var(--muted);
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}

.calendar-cell {
  border: none;
  border-radius: 14px;
  padding: 12px 0;
  background: var(--panel-strong);
  color: var(--text);
  font-weight: 500;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.calendar-cell.empty {
  background: transparent;
  cursor: default;
}

.calendar-cell.today {
  border: 1px solid rgba(245, 158, 11, 0.6);
}

.calendar-cell.selected {
  background: var(--pine);
  color: var(--panel-strong);
}

.calendar-cell:not(.empty):hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 24px var(--shadow);
}

.list {
  background: var(--panel);
  border-radius: 24px;
  padding: 24px;
  box-shadow: 0 28px 60px rgba(15, 23, 42, 0.12);
  display: grid;
  gap: 16px;
  border: 1px solid rgba(15, 61, 46, 0.08);
}

.error {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-radius: 14px;
  background: var(--danger-bg);
  color: var(--danger);
}

.error-btn {
  border: none;
  background: var(--danger);
  color: #fff;
  padding: 6px 12px;
  border-radius: 10px;
  cursor: pointer;
}

.empty {
  display: flex;
  justify-content: center;
}

.empty-card {
  display: grid;
  gap: 6px;
  padding: 24px 30px;
  border-radius: 18px;
  background: var(--panel-strong);
  box-shadow: 0 16px 30px rgba(15, 23, 42, 0.08);
  text-align: center;
}

.empty-title {
  font-weight: 600;
}

.empty-sub {
  font-size: 14px;
  color: var(--muted);
}

.cards {
  display: grid;
  gap: 12px;
}

.diagnostics {
  display: grid;
  gap: 16px;
}

.diagnostics-head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.diagnostics-actions {
  display: inline-flex;
  gap: 10px;
}

.log-panel {
  display: grid;
  gap: 14px;
}

.log-state {
  padding: 16px;
  border-radius: 16px;
  background: var(--panel-strong);
  color: var(--muted);
  border: 1px solid rgba(17, 24, 39, 0.08);
}

.log-state.error {
  background: var(--danger-bg);
  color: var(--danger);
  border-color: rgba(239, 68, 68, 0.2);
}

.log-state.notice {
  background: rgba(59, 130, 246, 0.12);
  color: #2563eb;
  border-color: rgba(59, 130, 246, 0.2);
}

.log-list {
  display: grid;
  gap: 12px;
}

.log-card {
  display: grid;
  gap: 10px;
  padding: 16px;
  border-radius: 18px;
  background: var(--panel);
  border: 1px solid rgba(17, 24, 39, 0.08);
  box-shadow: 0 16px 30px var(--shadow);
}

.log-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-size: 12px;
  color: var(--muted);
}

.log-time {
  font-variant-numeric: tabular-nums;
}

.log-message {
  font-weight: 600;
}

.log-stack {
  margin: 0;
  padding: 12px;
  border-radius: 12px;
  background: rgba(17, 24, 39, 0.06);
  font-family: "SFMono-Regular", "Menlo", "Consolas", monospace;
  font-size: 12px;
  line-height: 1.4;
  white-space: pre-wrap;
}

.log-details {
  display: grid;
  gap: 4px;
  font-size: 12px;
  color: var(--muted);
  word-break: break-all;
}

.card {
  display: grid;
  grid-template-columns: auto auto 1fr auto auto;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 16px;
  background: var(--panel-strong);
  box-shadow: 0 16px 30px rgba(15, 23, 42, 0.1);
  animation: rise 0.4s ease both;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.drag-handle {
  font-size: 16px;
  color: var(--muted);
  cursor: grab;
}

.card.dragging {
  opacity: 0.6;
  transform: scale(0.98);
}

.card.drag-over {
  box-shadow: 0 20px 40px rgba(15, 23, 42, 0.2);
  transform: translateY(-2px);
}

.skeleton {
  height: 54px;
  background: linear-gradient(90deg, rgba(148, 163, 184, 0.1), rgba(148, 163, 184, 0.3), rgba(148, 163, 184, 0.1));
  background-size: 200% 100%;
  animation: shimmer 1.4s ease infinite;
}

.checkbox {
  position: relative;
  width: 22px;
  height: 22px;
}

.checkbox input {
  opacity: 0;
  width: 0;
  height: 0;
}

.checkbox span {
  display: inline-block;
  width: 22px;
  height: 22px;
  border-radius: 7px;
  border: 2px solid var(--accent);
  transition: background 0.2s ease;
}

.checkbox input:checked + span {
  background: var(--pine);
}

.card-title {
  border: none;
  font-size: 15px;
  padding: 6px 0;
  width: 100%;
  background: transparent;
  color: var(--text);
}

.card-title:focus {
  outline: none;
}

.card-title.done {
  text-decoration: line-through;
  color: #9ca3af;
}

.delete-btn {
  border: none;
  background: rgba(185, 28, 28, 0.12);
  color: var(--berry);
  padding: 6px 12px;
  border-radius: 10px;
  cursor: pointer;
}

.drop-zone {
  text-align: center;
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px dashed rgba(148, 163, 184, 0.4);
  color: var(--muted);
  font-size: 13px;
}

.muted {
  color: var(--muted);
}

.reveal {
  opacity: 0;
  transform: translateY(14px);
  transition: opacity 0.5s ease, transform 0.5s ease;
}

.reveal.is-visible {
  opacity: 1;
  transform: translateY(0);
}

@keyframes rise {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes float {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(10px);
  }
}

@keyframes shimmer {
  0% {
    background-position: 0% 0;
  }
  100% {
    background-position: 200% 0;
  }
}

@media (max-width: 900px) {
  .hero {
    grid-template-columns: 1fr;
  }

  .composer {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .topbar {
    grid-template-columns: 1fr;
    justify-items: start;
  }

  .holiday-garland {
    justify-self: start;
  }

  .nav {
    justify-content: start;
  }

  .add-btn {
    width: 100%;
  }

  .calendar-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .card {
    grid-template-columns: auto auto 1fr;
  }

  .priority-select.small,
  .delete-btn {
    grid-column: 2 / -1;
    justify-self: end;
  }
}

@media (prefers-reduced-motion: reduce) {
  .orb,
  .card,
  .reveal {
    animation: none;
    transition: none;
  }

  .hero-card,
  .hero-image {
    transform: none;
  }
}
</style>
