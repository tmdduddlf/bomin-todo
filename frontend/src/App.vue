<template>
  <div class="app">
    <header class="topbar">
      <div class="brand" aria-label="Console">
        <span class="brand-wordmark">just do it</span>
        <span class="brand-meta">현재 시각(기기) {{ refreshLabel }}</span>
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
      <SocialLoginDemo v-else-if="normalizedPath === socialDemoRoute" />
      <ContinueProxyDemo v-else-if="normalizedPath === llmDemoRoute" />
      <GroqStreamDemo v-else-if="normalizedPath === groqDemoRoute" />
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
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { useManualOrderStore } from "./stores/manualOrder";
import EntryPage from "./components/EntryPage.vue";
import ManualOrderView from "./components/ManualOrderView.vue";
import TodoView from "./components/TodoView.vue";
import InsurancePremiumDemo from "./components/insurance/InsurancePremiumDemo.vue";
import SocialLoginDemo from "./components/auth/SocialLoginDemo.vue";
import ContinueProxyDemo from "./components/llm/ContinueProxyDemo.vue";
import GroqStreamDemo from "./components/llm/GroqStreamDemo.vue";
import PatchbookList from "./components/patchbook/PatchbookList.vue";
import PatchbookDetail from "./components/patchbook/PatchbookDetail.vue";
import { currentPath, setPath } from "./router";

const manualStore = useManualOrderStore();
// [PATCH:insurance-premium-period-sheet] demo route for new insurance flow
const demoRoute = "/demo/insurance-premium-period";
// [PATCH:social-login-oauth] demo route for social login flow
const socialDemoRoute = "/demo/social-login";
// [PATCH:continue-llm-proxy] demo route for Continue streaming proxy
const llmDemoRoute = "/demo/continue-proxy";
// [PATCH:groq-sse-stream] demo route for Groq SSE streaming
const groqDemoRoute = "/demo/groq-stream";

const normalizedPath = computed(() => {
  if (currentPath.value === "/") return "/";
  return currentPath.value.endsWith("/")
    ? currentPath.value.slice(0, -1)
    : currentPath.value;
});

const basePriceLabel = computed(() =>
  manualStore.form.basePriceType === "current" ? "현재가 기준" : "종가 기준"
);

const refreshLabel = ref("");
let refreshTimer: number | undefined;

const updateRefreshLabel = () => {
  const now = new Date();
  refreshLabel.value = now.toLocaleTimeString("ko-KR", {
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
};

onMounted(() => {
  updateRefreshLabel();
  refreshTimer = window.setInterval(updateRefreshLabel, 1000);
  if (import.meta.hot) {
    import.meta.hot.on("vite:beforeUpdate", updateRefreshLabel);
  }
  document.addEventListener("visibilitychange", updateRefreshLabel);
});

onBeforeUnmount(() => {
  if (refreshTimer) {
    window.clearInterval(refreshTimer);
  }
  document.removeEventListener("visibilitychange", updateRefreshLabel);
});

const goEntry = () => {
  // [PATCH:insurance-premium-period-sheet] navigation fallback to entry
  setPath("/");
};

const onSelect = (view: "manual" | "todo" | "admin" | "llm" | "groq") => {
  if (view === "manual") {
    setPath("/manual");
    return;
  }
  if (view === "todo") {
    setPath("/todo");
    return;
  }
  if (view === "llm") {
    setPath(llmDemoRoute);
    return;
  }
  if (view === "groq") {
    setPath(groqDemoRoute);
    return;
  }
  setPath("/patchbook");
};

const isManual = computed(() => normalizedPath.value === "/manual");
const patchSlug = computed(() => normalizedPath.value.replace("/patchbook/", ""));
</script>

<style>
:root {
  --ink: #1d1d1f;
  --muted: #6e6e73;
  --accent: #0071e3;
  --accent-dark: #0056b3;
  --panel: #ffffff;
  --shadow: 0 12px 30px rgba(0, 0, 0, 0.08);
  --border: rgba(0, 0, 0, 0.12);
  --font-sans: -apple-system, BlinkMacSystemFont, "SF Pro Text", "SF Pro Display",
    "Helvetica Neue", Arial, sans-serif;
  --font-mono: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas,
    "Liberation Mono", "Courier New", monospace;
  --nb-ink: #0f0f0f;
  --nb-cream: #fff6d6;
  --nb-panel: #fffdf7;
  --nb-stone: #f5f0df;
  --nb-border: #0f0f0f;
}

*,
*::before,
*::after {
  box-sizing: border-box;
}

html,
body,
#app {
  width: 100%;
  height: 100%;
}

body {
  margin: 0;
  font-family: var(--font-sans);
  color: var(--nb-ink);
  background: var(--nb-cream);
  background-image: repeating-linear-gradient(
      90deg,
      rgba(15, 15, 15, 0.12) 0 2px,
      transparent 2px 28px
    ),
    repeating-linear-gradient(0deg, rgba(15, 15, 15, 0.12) 0 2px, transparent 2px 28px);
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
  border: 4px solid var(--nb-border);
  border-radius: 24px;
  background: var(--nb-panel);
  box-shadow: 0 12px 40px rgba(15, 15, 15, 0.3);
}

.app::before {
  content: "";
  position: absolute;
  inset: 12px;
  border: 6px solid rgba(15, 15, 15, 0.15);
  pointer-events: none;
  z-index: -1;
}

.app::after {
  content: "";
  position: absolute;
  width: 180px;
  height: 180px;
  background: rgba(255, 255, 255, 0.8);
  right: 40px;
  top: 40px;
  border: 4px solid var(--nb-border);
  transform: rotate(-6deg);
  pointer-events: none;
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
  background: rgba(245, 245, 247, 0.92);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid rgba(210, 210, 215, 0.8);
}

.brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  flex: 1;
  justify-content: center;
}

.brand-wordmark {
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.16em;
  text-transform: none;
  color: var(--ink);
}

.brand-meta {
  font-size: 11px;
  letter-spacing: 0.04em;
  text-transform: none;
  color: var(--muted);
}

.top-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.nav-btn {
  border: 1px solid rgba(29, 29, 31, 0.2);
  border-radius: 999px;
  padding: 8px 18px;
  font-weight: 600;
  cursor: pointer;
  background: #ffffff;
  color: var(--ink);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
  transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease,
    border-color 0.2s ease;
}

.nav-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
  background: #f5f5f7;
  border-color: rgba(29, 29, 31, 0.3);
}

.nav-btn:active {
  transform: translateY(0);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.context-card {
  display: inline-flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 16px;
  background: #ffffff;
  border: 1px solid var(--border);
  border-radius: 14px;
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.06);
  font-size: 12px;
  text-transform: none;
  letter-spacing: 0.02em;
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
  border: 1px solid var(--border);
  box-shadow: var(--shadow);
  animation: floatIn 0.6s ease both;
  min-width: 0;
}

.panel.patchbook,
.panel.patchbook-detail {
  background: #ffffff;
  border: 1px solid var(--border);
  box-shadow: 0 18px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: none;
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
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.entry-card {
  border: none;
  text-align: left;
  padding: 22px;
  border-radius: 20px;
  background: #fff;
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  display: grid;
  gap: 10px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
  border: 1px solid var(--border);
  position: relative;
  overflow: hidden;
  appearance: none;
  -webkit-appearance: none;
  font: inherit;
}

.entry-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
  border-color: rgba(0, 0, 0, 0.18);
}

.entry-eyebrow {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.22em;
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
  border-top: 3px solid rgba(29, 29, 31, 0.65);
}

.entry-todo {
  border-top: 3px solid rgba(0, 113, 227, 0.75);
}

.entry-admin {
  border-top: 3px solid rgba(94, 92, 230, 0.75);
}

.entry-admin {
  background: linear-gradient(135deg, rgba(231, 233, 255, 0.92), rgba(255, 255, 255, 0.92));
}

.entry-card::after {
  content: "";
  position: absolute;
  inset: 0;
  background: none;
  opacity: 0;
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
  border-radius: 12px;
  border: 1px solid rgba(210, 210, 215, 0.9);
  font-size: 14px;
  font-family: var(--font-mono);
  background: #ffffff;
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
  border: 1px solid rgba(210, 210, 215, 0.9);
  background: #ffffff;
}

.alert ul {
  margin: 0;
  padding-left: 18px;
}

.alert.error {
  background: rgba(255, 237, 237, 0.95);
  color: #b42318;
  border-color: rgba(248, 205, 201, 0.9);
}

.alert.warn {
  background: rgba(255, 244, 229, 0.95);
  color: #b45309;
  border-color: rgba(252, 223, 170, 0.9);
}

.btn {
  --bs-btn-color: var(--ink);
  --bs-btn-bg: #ffffff;
  --bs-btn-border-color: rgba(210, 210, 215, 0.9);
  --bs-btn-hover-bg: #f5f5f7;
  --bs-btn-hover-border-color: rgba(210, 210, 215, 0.9);
  --bs-btn-active-bg: #eaeaed;
  --bs-btn-active-border-color: rgba(210, 210, 215, 0.9);
  border: 1px solid rgba(210, 210, 215, 0.9);
  border-radius: 12px;
  padding: 10px 16px;
  font-weight: 600;
  cursor: pointer;
  background: #ffffff;
  color: var(--bs-btn-color);
  -webkit-text-fill-color: currentColor;
  background-color: var(--bs-btn-bg);
  border-color: var(--bs-btn-border-color);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
  transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease,
    border-color 0.2s ease;
}

.btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
  color: var(--bs-btn-color) !important;
  -webkit-text-fill-color: currentColor !important;
}

.btn.small {
  padding: 6px 12px;
  font-size: 11px;
  border-radius: 10px;
  letter-spacing: 0.02em;
}

.btn.primary {
  --bs-btn-color: #fff;
  --bs-btn-bg: var(--accent);
  --bs-btn-border-color: var(--accent);
  --bs-btn-hover-bg: #0062c2;
  --bs-btn-hover-border-color: #0062c2;
  --bs-btn-active-bg: #0059b3;
  --bs-btn-active-border-color: #0059b3;
  background: var(--accent);
  color: #fff !important;
  -webkit-text-fill-color: #fff !important;
  border-color: var(--accent) !important;
  background-color: var(--bs-btn-bg) !important;
  border-color: var(--bs-btn-border-color) !important;
  box-shadow: 0 10px 20px rgba(0, 113, 227, 0.3);
}

.btn.ghost {
  background: #f5f5f7;
  color: var(--ink);
  border-color: rgba(210, 210, 215, 0.9);
  box-shadow: none;
}

.btn.copied {
  background: #1d1d1f;
  color: #fff;
  border-color: #1d1d1f;
}

.app-toast-stack {
  position: fixed;
  inset: 0;
  z-index: 80;
  pointer-events: none;
}

.app-toast {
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

.app-toast strong {
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.app-toast.success {
  border-color: rgba(16, 185, 129, 0.35);
  background: linear-gradient(135deg, rgba(209, 250, 229, 0.96), rgba(255, 255, 255, 0.94));
}

.app-toast.error {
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
  border: 1px solid var(--border);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
}

.todo-title {
  border: none;
  background: transparent;
  font-family: var(--font-sans);
}

/* [PATCH:social-login-oauth] social login demo styles */
.social-login {
  display: grid;
  gap: 18px;
}

.social-hero {
  display: grid;
  gap: 6px;
}

.social-status {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.status-card {
  background: #ffffff;
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 14px;
  box-shadow: 0 10px 22px rgba(0, 0, 0, 0.08);
  display: grid;
  gap: 6px;
}

.status-label {
  font-size: 11px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--muted);
}

.status-desc {
  font-size: 12px;
  color: var(--muted);
}

.social-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.social-btn.kakao {
  background: #fee500 !important;
  background-color: #fee500 !important;
  color: #181600 !important;
  -webkit-text-fill-color: #181600 !important;
  border-color: #f1d900 !important;
  box-shadow: 0 10px 20px rgba(254, 229, 0, 0.35);
}

.social-btn.naver {
  background: #03c75a !important;
  background-color: #03c75a !important;
  color: #ffffff !important;
  -webkit-text-fill-color: #ffffff !important;
  border-color: #03b652 !important;
  box-shadow: 0 10px 20px rgba(3, 199, 90, 0.3);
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
  font-size: 28px;
  letter-spacing: -0.01em;
}

.patchbook-header .panel-sub {
  font-size: 14px;
  color: var(--muted);
}

.patchbook-search {
  min-width: 240px;
  border-radius: 999px;
  border: 1px solid rgba(210, 210, 215, 0.9);
  background: #ffffff;
  padding: 10px 16px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
}

.patchbook-list {
  display: grid;
  gap: 18px;
}

.patchbook-card {
  padding: 20px 22px;
  border-radius: 20px;
  background: #ffffff;
  border: 1px solid var(--border);
  box-shadow: 0 14px 32px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  display: grid;
  gap: 6px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.patchbook-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 18px 36px rgba(0, 0, 0, 0.14);
}

.patchbook-title {
  font-weight: 600;
  font-size: 16px;
}

.patchbook-meta {
  display: flex;
  gap: 12px;
  color: var(--muted);
  font-size: 11px;
  text-transform: none;
  letter-spacing: 0.02em;
}

.patchbook-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  margin-bottom: 16px;
}

.patchbook-detail-header .btn.primary {
  background: var(--accent);
  color: #fff;
  border-color: var(--accent);
  box-shadow: 0 10px 20px rgba(0, 113, 227, 0.3);
}

.patchbook-detail-header .demo-btn {
  background: #ffffff !important;
  color: #1d1d1f !important;
  -webkit-text-fill-color: #1d1d1f !important;
  border-color: rgba(0, 0, 0, 0.18) !important;
  background-color: #ffffff !important;
  box-shadow: 0 10px 18px rgba(0, 0, 0, 0.12) !important;
}

.patchbook-detail-header h2 {
  font-size: 26px;
  letter-spacing: -0.01em;
}

.patchbook-tabs {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
  margin-bottom: 16px;
  width: 100%;
  max-width: 100%;
}

.patchbook-tabs.tabs-scroll {
  display: flex;
  flex-wrap: nowrap;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 4px;
}

.patchbook-tabs.tabs-scroll .tab {
  flex: 0 0 auto;
  width: auto;
  min-width: 94px;
}

.patchbook-tabs.tabs-scroll .tab-label {
  white-space: nowrap;
}

.tab {
  border: 1px solid rgba(210, 210, 215, 0.9);
  padding: 8px 10px;
  border-radius: 12px;
  background: #f5f5f7;
  cursor: pointer;
  font-weight: 600;
  text-transform: none;
  letter-spacing: 0.02em;
  font-size: 11px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  width: 100%;
  min-width: 0;
  overflow: hidden;
}

.tab-label {
  display: block;
  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tab.active {
  background: #1d1d1f;
  color: #fff;
  border-color: #1d1d1f;
}

.patchbook-body pre {
  white-space: pre;
  background: #f5f5f7;
  padding: 12px;
  border-radius: 12px;
  border: 1px solid rgba(210, 210, 215, 0.9);
  font-size: 12px;
  line-height: 1.5;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  font-family: var(--font-mono);
  max-width: 100%;
  display: block;
  width: 100%;
}

.patchbook-body {
  overflow-x: auto;
}

.analysis {
  display: grid;
  gap: 16px;
}

.analysis-files {
  display: grid;
  gap: 16px;
}

.analysis-file-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 8px;
}

.analysis-section {
  display: grid;
  gap: 8px;
}

.analysis-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.highlight-intro {
  font-size: 13px;
  color: var(--muted);
  padding: 12px 14px;
  border-radius: 12px;
  background: #f5f5f7;
}

.highlight-grid {
  display: grid;
  gap: 16px;
}

.highlight-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 16px;
  border: 1px solid var(--border);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.08);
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
  color: var(--ink);
  font-size: 13px;
}

.highlight-code {
  white-space: pre;
  background: #f5f5f7;
  color: var(--ink);
  padding: 12px;
  border-radius: 12px;
  font-size: 12px;
  line-height: 1.5;
  border: 1px solid rgba(210, 210, 215, 0.9);
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  max-width: 100%;
  width: 100%;
  font-family: var(--font-mono);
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
  background: #f5f5f7;
  border: 1px solid rgba(210, 210, 215, 0.9);
  font-size: 12px;
}

.debug-panel summary {
  cursor: pointer;
  font-weight: 600;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.debug-panel summary::marker {
  font-size: 0.85em;
}

.debug-panel .debug-copy {
  padding: 4px 10px;
  font-size: 11px;
  text-transform: none;
  letter-spacing: 0.02em;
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

.premium-sheet-backdrop {
  align-items: center;
  padding: 24px;
}

.sheet {
  width: min(560px, 92vw);
  background: #ffffff;
  border-radius: 22px 22px 0 0;
  padding: 20px;
  box-shadow: 0 -22px 48px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 160px;
  color: var(--ink);
}

.premium-sheet {
  border-radius: 22px;
  max-height: min(70vh, 520px);
  overflow: hidden;
}

.sheet-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sheet-title {
  display: block;
  font-size: 16px;
  font-weight: 700;
}

.sheet-sub {
  font-size: 12px;
  color: var(--muted);
  margin-top: 4px;
}

.sheet-body {
  display: grid;
  gap: 12px;
  flex: 1;
  min-height: 0;
  overflow: auto;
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
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  border: 1px solid rgba(210, 210, 215, 0.9);
  border-radius: 12px;
  padding: 12px 14px;
  background: #f9f9fb;
  text-align: left;
  cursor: pointer;
  font-weight: 600;
}

.sheet-item.active {
  border-color: rgba(0, 113, 227, 0.4);
  background: rgba(0, 113, 227, 0.08);
  box-shadow: inset 0 0 0 1px rgba(0, 113, 227, 0.2);
}

.sheet-item-label {
  font-size: 14px;
}

.sheet-item-meta {
  font-size: 12px;
  color: var(--muted);
}

.insurance-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.insurance-layout {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.premium-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.result-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.result-card {
  display: grid;
  gap: 6px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(15, 23, 42, 0.04);
  border: 1px solid rgba(15, 23, 42, 0.08);
}

.result-label {
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: var(--muted);
}

.result-value {
  font-size: 18px;
}

.result-meta {
  font-size: 12px;
  color: var(--muted);
}

.period-form {
  display: grid;
  gap: 16px;
}

.form-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.form-note {
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(0, 113, 227, 0.12);
  color: var(--accent-dark);
  font-size: 12px;
  font-weight: 600;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.field {
  display: grid;
  gap: 6px;
  font-size: 12px;
  color: var(--muted);
}

.field input {
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  font-size: 14px;
  font-family: var(--font-sans);
  background: #fff;
}

.field input:focus {
  outline: none;
  border-color: rgba(0, 113, 227, 0.5);
  box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.15);
}

.field-error {
  color: #c7253e;
  font-size: 12px;
}

.form-grid .btn {
  grid-column: 1 / -1;
}

.form-preview {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(15, 23, 42, 0.03);
  border: 1px dashed rgba(15, 23, 42, 0.18);
}

.preview-label {
  display: block;
  font-size: 12px;
  color: var(--muted);
}

.preview-meta {
  font-size: 12px;
  color: var(--muted);
}

.eyebrow {
  display: inline-flex;
  font-size: 11px;
  letter-spacing: 0.2em;
  text-transform: uppercase;
  color: var(--muted);
  margin-bottom: 6px;
}

.insurance-demo {
  display: grid;
  gap: 16px;
  animation: none;
  transform: none;
}

.llm-demo {
  display: grid;
  gap: 18px;
}

.llm-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.llm-actions {
  display: inline-flex;
  gap: 10px;
  flex-wrap: wrap;
}

.llm-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.llm-grid .field textarea,
.llm-grid .field input,
.llm-grid .field select {
  width: 100%;
  min-height: 42px;
}

.llm-prompt {
  grid-column: 1 / -1;
}

.llm-status {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.status-pill {
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  border: 1px solid transparent;
}

.status-idle {
  background: rgba(15, 23, 42, 0.08);
  color: #1f2937;
}

.status-live {
  background: rgba(16, 185, 129, 0.14);
  color: #047857;
  border-color: rgba(16, 185, 129, 0.3);
}

.status-error {
  background: rgba(239, 68, 68, 0.12);
  color: #b91c1c;
  border-color: rgba(239, 68, 68, 0.3);
}

.llm-hint {
  font-size: 12px;
  color: var(--muted);
}

.llm-debug {
  border: 1px solid rgba(15, 23, 42, 0.12);
  border-radius: 16px;
  padding: 16px;
  background: rgba(248, 250, 252, 0.9);
  display: grid;
  gap: 12px;
}

.llm-debug header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: var(--muted);
}

.llm-debug-grid {
  display: grid;
  gap: 10px;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
}

.llm-debug-grid .label {
  display: block;
  font-size: 11px;
  color: var(--muted);
  margin-bottom: 4px;
}

.llm-output {
  border: 1px solid rgba(15, 23, 42, 0.12);
  border-radius: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.9);
  display: grid;
  gap: 8px;
}

.llm-output header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: var(--muted);
}

.llm-output pre {
  margin: 0;
  white-space: pre-wrap;
  font-family: var(--font-mono);
  font-size: 12px;
  line-height: 1.6;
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

  .entry-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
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

  .social-status {
    grid-template-columns: 1fr;
  }

  .insurance-layout {
    grid-template-columns: 1fr;
  }

  .result-grid {
    grid-template-columns: 1fr;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .insurance-header,
  .premium-header,
  .form-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .llm-grid {
    grid-template-columns: 1fr;
  }

  .llm-header {
    flex-direction: column;
    align-items: flex-start;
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
    width: calc(100% - 16px);
    max-width: calc(100% - 16px);
    margin: 0 auto;
  }

  .patchbook-tabs {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    grid-auto-rows: minmax(32px, auto);
    margin-left: 0;
    margin-right: 0;
    padding-left: 0;
    padding-right: 0;
    gap: 8px;
    overflow: visible;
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
  .highlight-code,
  .analysis pre {
    font-size: 9px;
    line-height: 1.6;
    padding: 10px;
  }

  .tab {
    padding: 6px 6px;
    font-size: 10px;
    text-align: center;
    min-width: 0;
    min-height: 30px;
    letter-spacing: 0.01em;
    text-transform: none;
    overflow: visible;
    width: auto;
    max-width: none;
    flex: initial;
  }

  .tab-label {
    white-space: normal;
    word-break: break-word;
    text-overflow: clip;
    line-height: 1.2;
    overflow: visible;
  }

  .analysis-file-list {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .patchbook-card {
    padding: 14px;
  }

  .app-toast {
    max-width: calc(100vw - 32px);
  }
}
</style>
