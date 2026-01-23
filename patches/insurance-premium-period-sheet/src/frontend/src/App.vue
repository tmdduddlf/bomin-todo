<template>
  <div class="app">
    <header class="topbar">
      <div class="brand" aria-label="Console">
        <span class="brand-wordmark">just do it</span>
      </div>
      <div class="top-actions">
        <div v-if="isManual" class="context-card">
          <span>기준</span>
          <strong>{{ basePriceLabel }}</strong>
        </div>
        <button class="nav-btn" @click="goEntry">서비스 선택</button>
      </div>
    </header>

    <main :class="['layout', { single: !isManual }]">
      <EntryPage v-if="normalizedPath === '/'" @select="onSelect" />
      <ManualOrderView v-else-if="isManual" />
      <TodoView v-else-if="normalizedPath === '/todo'" />
      <InsurancePremiumDemo v-else-if="normalizedPath === demoRoute" />
      <PatchbookList v-else-if="normalizedPath === '/patchbook'" />
      <PatchbookDetail
        v-else-if="normalizedPath.startsWith('/patchbook/')"
        :slug="patchSlug"
      />
      <EntryPage v-else @select="onSelect" />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useManualOrderStore } from "./stores/manualOrder";
import EntryPage from "./components/EntryPage.vue";
import ManualOrderView from "./components/ManualOrderView.vue";
import TodoView from "./components/TodoView.vue";
import InsurancePremiumDemo from "./components/insurance/InsurancePremiumDemo.vue";
import PatchbookList from "./components/patchbook/PatchbookList.vue";
import PatchbookDetail from "./components/patchbook/PatchbookDetail.vue";
import { currentPath, setPath } from "./router";

const manualStore = useManualOrderStore();
// [PATCH:insurance-premium-period-sheet] demo route for new insurance flow
const demoRoute = "/demo/insurance-premium-period";

const normalizedPath = computed(() => {
  if (currentPath.value === "/") return "/";
  return currentPath.value.endsWith("/")
    ? currentPath.value.slice(0, -1)
    : currentPath.value;
});

const basePriceLabel = computed(() =>
  manualStore.form.basePriceType === "current" ? "현재가 기준" : "종가 기준"
);

const goEntry = () => {
  // [PATCH:insurance-premium-period-sheet] navigation fallback to entry
  setPath("/");
};

const onSelect = (view: "manual" | "todo") => {
  setPath(view === "manual" ? "/manual" : "/todo");
};

const isManual = computed(() => normalizedPath.value === "/manual");
const patchSlug = computed(() => normalizedPath.value.replace("/patchbook/", ""));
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

:global(*),
:global(*::before),
:global(*::after) {
  box-sizing: border-box;
}

:global(html),
:global(body),
:global(#app) {
  width: 100%;
  height: 100%;
}

:global(body) {
  margin: 0;
  font-family: "Space Grotesk", "IBM Plex Mono", sans-serif;
  color: var(--ink);
  background: radial-gradient(circle at top, #fff1e1 0%, #f2f5ff 55%, #eaf4f0 100%);
  overflow-x: hidden;
}

.app {
  min-height: 100vh;
  min-height: 100dvh;
  min-height: 100svh;
  min-height: -webkit-fill-available;
  width: 100%;
  max-width: 100vw;
  padding: 32px 48px 80px;
  position: relative;
  overflow-x: hidden;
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
  gap: 16px;
  margin-bottom: 32px;
  padding: 10px 0 14px;
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(18px);
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  justify-content: center;
}

.brand-wordmark {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.38em;
  text-transform: uppercase;
  color: #0f172a;
}

.top-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.nav-btn {
  border: 1px solid rgba(15, 23, 42, 0.15);
  border-radius: 999px;
  padding: 8px 16px;
  font-weight: 600;
  cursor: pointer;
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.96), rgba(30, 41, 59, 0.92));
  color: #f8fafc;
  box-shadow: 0 12px 24px rgba(15, 23, 42, 0.2);
  transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.nav-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 16px 28px rgba(15, 23, 42, 0.24);
  background: linear-gradient(135deg, rgba(15, 23, 42, 1), rgba(51, 65, 85, 0.95));
}

.nav-btn:active {
  transform: translateY(0);
  box-shadow: 0 10px 20px rgba(15, 23, 42, 0.2);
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
  width: 100%;
  min-width: 0;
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
  min-width: 0;
}

.panel.patchbook,
.panel.patchbook-detail {
  background: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(148, 163, 184, 0.2);
  box-shadow: 0 32px 80px rgba(15, 23, 42, 0.12);
  backdrop-filter: blur(18px);
  max-width: 1080px;
  margin: 0 auto;
  padding: 28px 28px 32px;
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

.btn.copied {
  background: #111827;
  color: #fff;
}

.toast-stack {
  position: fixed;
  inset: 0;
  z-index: 80;
  pointer-events: none;
}

.toast {
  position: absolute;
  min-width: 220px;
  max-width: 320px;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(15, 23, 42, 0.12);
  box-shadow: 0 18px 36px rgba(15, 23, 42, 0.18);
  display: grid;
  gap: 4px;
  font-size: 12px;
  animation: toastIn 0.2s ease both;
}

.toast strong {
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.toast.success {
  border-color: rgba(16, 185, 129, 0.35);
  background: linear-gradient(135deg, rgba(209, 250, 229, 0.96), rgba(255, 255, 255, 0.94));
}

.toast.error {
  border-color: rgba(239, 68, 68, 0.35);
  background: linear-gradient(135deg, rgba(254, 226, 226, 0.96), rgba(255, 255, 255, 0.94));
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

.patchbook-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.patchbook-header h2 {
  font-size: 30px;
  letter-spacing: -0.02em;
}

.patchbook-header .panel-sub {
  font-size: 14px;
  color: rgba(15, 23, 42, 0.6);
}

.patchbook-search {
  min-width: 240px;
  border-radius: 999px;
  border: 1px solid rgba(148, 163, 184, 0.35);
  background: rgba(255, 255, 255, 0.9);
  padding: 10px 16px;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
}

.patchbook-list {
  display: grid;
  gap: 18px;
}

.patchbook-card {
  padding: 20px 22px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid rgba(148, 163, 184, 0.25);
  box-shadow: 0 20px 44px rgba(15, 23, 42, 0.1);
  cursor: pointer;
  display: grid;
  gap: 6px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.patchbook-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 26px 56px rgba(15, 23, 42, 0.14);
}

.patchbook-title {
  font-weight: 600;
  font-size: 16px;
}

.patchbook-meta {
  display: flex;
  gap: 12px;
  color: rgba(15, 23, 42, 0.55);
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.1em;
}

.patchbook-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  margin-bottom: 16px;
}

.patchbook-detail-header h2 {
  font-size: 26px;
  letter-spacing: -0.01em;
}

.patchbook-tabs {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 16px;
  width: 100%;
  max-width: 100%;
}

.tab {
  border: 1px solid rgba(148, 163, 184, 0.3);
  padding: 8px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.9);
  cursor: pointer;
  font-weight: 600;
  white-space: nowrap;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  font-size: 11px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  width: 100%;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
}

.tab.active {
  background: #111827;
  color: #fff;
  border-color: #111827;
}

.patchbook-body pre {
  white-space: pre;
  background: rgba(255, 255, 255, 0.92);
  padding: 12px;
  border-radius: 12px;
  border: 1px solid rgba(148, 163, 184, 0.2);
  font-size: 12px;
  line-height: 1.5;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  font-family: "IBM Plex Mono", monospace;
  max-width: 100%;
  display: block;
  width: 100%;
}

.patchbook-body {
  overflow-x: auto;
}

.highlight-intro {
  font-size: 13px;
  color: #475569;
  padding: 12px 14px;
  border-radius: 12px;
  background: rgba(15, 23, 42, 0.04);
}

.highlight-grid {
  display: grid;
  gap: 16px;
}

.highlight-card {
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  border: 1px solid rgba(15, 23, 42, 0.08);
  box-shadow: 0 12px 24px rgba(15, 23, 42, 0.08);
  display: grid;
  gap: 10px;
}

.highlight-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: baseline;
}

.highlight-path {
  font-size: 11px;
  color: var(--muted);
}

.highlight-summary {
  margin: 0;
  color: #334155;
  font-size: 13px;
}

.highlight-code {
  white-space: pre;
  background: rgba(248, 250, 252, 0.95);
  color: #0f172a;
  padding: 12px;
  border-radius: 12px;
  font-size: 12px;
  line-height: 1.5;
  border: 1px solid rgba(148, 163, 184, 0.25);
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  max-width: 100%;
  width: 100%;
}

.highlight-code mark {
  background: rgba(250, 204, 21, 0.5);
  color: #0f172a;
  padding: 0 2px;
  border-radius: 4px;
}

.debug-panel {
  margin-top: 12px;
  padding: 10px 12px;
  border-radius: 12px;
  background: rgba(15, 23, 42, 0.04);
  font-size: 12px;
}

.debug-panel summary {
  cursor: pointer;
  font-weight: 600;
  margin-bottom: 8px;
}

.debug-panel pre {
  white-space: pre-wrap;
  margin: 0;
}

.patchbook-files-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 10px;
}

.patchbook-file {
  margin-bottom: 16px;
}

.patchbook-file-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
  font-size: 12px;
  color: var(--muted);
}

.sheet-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.35);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 50;
}

.sheet {
  width: min(520px, 92vw);
  background: #fff;
  border-radius: 20px 20px 0 0;
  padding: 18px;
  box-shadow: 0 -18px 40px rgba(15, 23, 42, 0.2);
  display: grid;
  gap: 12px;
}

.sheet-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sheet-actions {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.sheet-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 10px;
}

.sheet-item {
  width: 100%;
  border: 1px solid rgba(15, 23, 42, 0.08);
  border-radius: 12px;
  padding: 12px;
  background: #f8fafc;
  text-align: left;
  cursor: pointer;
  font-weight: 600;
}

.result-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.insurance-demo {
  display: grid;
  gap: 16px;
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

@keyframes toastIn {
  from {
    opacity: 0;
    transform: translateY(10px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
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
    padding: calc(20px + env(safe-area-inset-top))
      calc(16px + env(safe-area-inset-right))
      calc(56px + env(safe-area-inset-bottom))
      calc(16px + env(safe-area-inset-left));
  }

  .panel {
    padding: 18px;
  }

  .panel.patchbook,
  .panel.patchbook-detail {
    padding: 22px 18px 24px;
  }

  .patchbook-tabs {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    margin-left: 0;
    margin-right: 0;
    padding-left: 0;
    padding-right: 0;
    gap: 8px;
  }

  .topbar {
    flex-direction: row;
    align-items: center;
    justify-content: flex-end;
  }

  .field-grid {
    grid-template-columns: 1fr;
  }

  .entry-grid {
    grid-template-columns: 1fr;
  }

  .patchbook-detail-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .patchbook-file-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
  }

  .patchbook-body pre,
  .highlight-code {
    font-size: 9px;
    line-height: 1.6;
    padding: 10px;
  }

  .tab {
    padding: 6px 6px;
    font-size: 10px;
    text-align: center;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    min-height: 30px;
    letter-spacing: 0.05em;
  }

  .patchbook-card {
    padding: 14px;
  }

  .toast {
    max-width: calc(100vw - 32px);
  }
}
</style>
