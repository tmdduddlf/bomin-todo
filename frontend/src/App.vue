<template>
  <div class="app">
    <header class="topbar">
      <div class="brand">
        <div class="brand-mark"></div>
        <div>
          <p class="brand-title">Bomin Console</p>
          <p class="brand-sub">투두와 무한매수 보조 화면</p>
        </div>
      </div>
      <div class="top-actions">
        <div v-if="currentView === 'manual'" class="context-card">
          <span>기준</span>
          <strong>{{ basePriceLabel }}</strong>
        </div>
        <button class="nav-btn" @click="goEntry">서비스 선택</button>
      </div>
    </header>

    <main :class="['layout', { single: currentView !== 'manual' }]">
      <EntryPage v-if="currentView === 'entry'" @select="onSelect" />
      <ManualOrderView v-else-if="currentView === 'manual'" />
      <TodoView v-else />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { useManualOrderStore } from "./stores/manualOrder";
import EntryPage from "./components/EntryPage.vue";
import ManualOrderView from "./components/ManualOrderView.vue";
import TodoView from "./components/TodoView.vue";

const currentView = ref<"entry" | "manual" | "todo">("entry");
const manualStore = useManualOrderStore();

const basePriceLabel = computed(() =>
  manualStore.form.basePriceType === "current" ? "현재가 기준" : "종가 기준"
);

const goEntry = () => {
  currentView.value = "entry";
};

const onSelect = (view: "manual" | "todo") => {
  currentView.value = view;
};
</script>

<style>
@import url("https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@400;600;700&family=IBM+Plex+Mono:wght@400;600&display=swap");

:global(:root) {
  --ink: #1e1e24;
  --muted: #5f6b7a;
  --accent: #ff6b3d;
  --accent-dark: #1f2937;
  --panel: rgba(255, 255, 255, 0.92);
  --shadow: 0 20px 45px rgba(15, 23, 42, 0.12);
}

:global(body) {
  margin: 0;
  font-family: "Space Grotesk", "IBM Plex Mono", sans-serif;
  color: var(--ink);
  background: radial-gradient(circle at top, #fff1e1 0%, #f2f5ff 55%, #eaf4f0 100%);
}

.app {
  min-height: 100vh;
  padding: 32px 48px 80px;
  position: relative;
  overflow: hidden;
}

.app::before {
  content: "";
  position: absolute;
  inset: -40px;
  background: radial-gradient(circle at 20% 20%, rgba(255, 118, 76, 0.12), transparent 45%),
    radial-gradient(circle at 80% 0%, rgba(91, 192, 190, 0.12), transparent 45%),
    radial-gradient(circle at 90% 90%, rgba(250, 204, 21, 0.12), transparent 40%);
  z-index: -1;
}

.app::after {
  content: "";
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(30, 30, 36, 0.08) 1px, transparent 1px);
  background-size: 120px 120px;
  opacity: 0.3;
  z-index: -2;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 32px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand-mark {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: conic-gradient(from 200deg, #ff6b3d, #fcd34d, #86efac, #60a5fa, #ff6b3d);
  box-shadow: 0 18px 30px rgba(31, 41, 55, 0.18);
}

.brand-title {
  margin: 0;
  font-weight: 700;
  font-size: 22px;
}

.brand-sub {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--muted);
}

.top-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
}

.nav-btn {
  border: none;
  border-radius: 999px;
  padding: 10px 16px;
  font-weight: 600;
  cursor: pointer;
  background: #111827;
  color: #fff;
}

.context-card {
  display: inline-flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 16px;
  background: var(--panel);
  border-radius: 14px;
  box-shadow: var(--shadow);
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

.context-card strong {
  font-size: 13px;
  text-transform: none;
  letter-spacing: 0;
}

.layout {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(0, 0.9fr);
  gap: 24px;
}

.layout.single {
  grid-template-columns: 1fr;
}

.panel {
  background: var(--panel);
  border-radius: 20px;
  padding: 24px;
  box-shadow: var(--shadow);
  animation: floatIn 0.6s ease both;
}

.panel h2 {
  margin: 0 0 8px;
  font-size: 20px;
}

.panel-sub {
  margin: 0 0 18px;
  color: var(--muted);
  font-size: 14px;
}

.entry {
  display: grid;
  gap: 16px;
  align-items: start;
}

.entry-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.entry-card {
  border: none;
  text-align: left;
  padding: 22px;
  border-radius: 20px;
  background: #fff;
  box-shadow: 0 20px 40px rgba(15, 23, 42, 0.12);
  cursor: pointer;
  display: grid;
  gap: 10px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
  border: 1px solid rgba(15, 23, 42, 0.08);
  position: relative;
  overflow: hidden;
  appearance: none;
  -webkit-appearance: none;
  font: inherit;
}

.entry-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 28px 55px rgba(15, 23, 42, 0.16);
  border-color: rgba(15, 23, 42, 0.18);
}

.entry-eyebrow {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.28em;
  color: var(--muted);
}

.entry-card strong {
  font-size: 20px;
}

.entry-desc {
  color: var(--muted);
  font-size: 13px;
}

.entry-manual {
  background: linear-gradient(135deg, rgba(255, 232, 210, 0.9), rgba(255, 255, 255, 0.92));
}

.entry-todo {
  background: linear-gradient(135deg, rgba(214, 242, 255, 0.9), rgba(255, 255, 255, 0.92));
}

.entry-card::after {
  content: "";
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at top right, rgba(255, 255, 255, 0.6), transparent 55%);
  opacity: 0.6;
  pointer-events: none;
}

.field-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: #475569;
}

.field input,
.field select,
.todo-new,
.todo-title,
.todo-priority,
.todo-date input {
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid #e2e8f0;
  font-size: 14px;
  font-family: "IBM Plex Mono", monospace;
  background: #fff;
}

.field small {
  color: #94a3b8;
  font-size: 11px;
}

.block {
  margin-top: 18px;
  padding: 16px;
  border-radius: 14px;
  background: rgba(248, 250, 252, 0.9);
  border: 1px solid rgba(148, 163, 184, 0.2);
}

.block-title {
  font-weight: 600;
  margin-bottom: 10px;
  font-size: 13px;
}

.radio-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 12px;
}

.radio {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #334155;
}

.alerts {
  margin-top: 16px;
  display: grid;
  gap: 10px;
}

.alert {
  padding: 12px 14px;
  border-radius: 12px;
  font-size: 13px;
  display: grid;
  gap: 6px;
}

.alert ul {
  margin: 0;
  padding-left: 18px;
}

.alert.error {
  background: rgba(254, 226, 226, 0.9);
  color: #b91c1c;
}

.alert.warn {
  background: rgba(254, 249, 195, 0.9);
  color: #92400e;
}

.btn {
  border: none;
  border-radius: 10px;
  padding: 10px 16px;
  font-weight: 600;
  cursor: pointer;
}

.btn.primary {
  background: #111827;
  color: #fff;
}

.btn.ghost {
  background: #f3f4f6;
  color: #111827;
}

.summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.summary-item {
  background: #f8fafc;
  border-radius: 12px;
  padding: 12px;
  display: grid;
  gap: 6px;
}

.summary-item span {
  font-size: 12px;
  color: var(--muted);
}

.summary-item strong {
  font-size: 16px;
}

.order-list {
  display: grid;
  gap: 14px;
}

.order-card {
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 12px 30px rgba(15, 23, 42, 0.08);
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.tag-row {
  display: inline-flex;
  gap: 6px;
}

.tag {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 11px;
  background: rgba(15, 23, 42, 0.08);
  text-transform: uppercase;
}

.tag.ghost {
  background: rgba(15, 23, 42, 0.04);
}

.order-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-top: 12px;
  font-size: 13px;
}

.order-grid span {
  color: var(--muted);
  font-size: 12px;
}

.empty {
  padding: 16px;
  border-radius: 12px;
  background: rgba(148, 163, 184, 0.12);
  color: #64748b;
  font-size: 13px;
}

.checklist {
  margin-top: 20px;
  padding: 16px;
  border-radius: 14px;
  background: rgba(15, 23, 42, 0.05);
}

.checklist h3 {
  margin: 0 0 8px;
  font-size: 14px;
}

.checklist ol {
  margin: 0;
  padding-left: 18px;
  color: #475569;
  font-size: 13px;
}

.manual-order-view {
  display: contents;
}

.todo-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.todo-date {
  display: grid;
  gap: 6px;
  font-size: 12px;
  color: var(--muted);
}

.todo-inputs {
  display: grid;
  grid-template-columns: 1fr 140px auto;
  gap: 12px;
  margin-bottom: 16px;
}

.todo-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 12px;
}

.todo-item {
  display: grid;
  grid-template-columns: auto 1fr auto auto;
  gap: 12px;
  align-items: center;
  background: #fff;
  border-radius: 12px;
  padding: 12px;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
}

.todo-title {
  border: none;
  background: transparent;
}

.muted {
  color: var(--muted);
  font-size: 13px;
}

@keyframes floatIn {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 960px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .summary {
    grid-template-columns: 1fr;
  }

  .order-grid {
    grid-template-columns: 1fr;
  }

  .todo-inputs {
    grid-template-columns: 1fr;
  }

  .todo-item {
    grid-template-columns: auto 1fr;
  }
}

@media (max-width: 720px) {
  .app {
    padding: 24px 18px 60px;
  }

  .topbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .field-grid {
    grid-template-columns: 1fr;
  }

  .entry-grid {
    grid-template-columns: 1fr;
  }
}
</style>
