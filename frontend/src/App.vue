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
      <SentencePracticeManagerView v-else-if="normalizedPath === '/admin/sentences'" />
      <SentencePracticeDetailView
        v-else-if="sentenceDetailId !== null"
        :sentence-id="sentenceDetailId"
        back-path="/admin/sentences"
      />
      <SentencePhraseListView v-else-if="normalizedPath === '/phrases'" />
      <SentencePracticeDetailView
        v-else-if="phraseDetailId !== null"
        :sentence-id="phraseDetailId"
        back-path="/phrases"
      />
      <TempImageUploadView v-else-if="normalizedPath === uploadRoute" />
      <PatchbookList v-else-if="normalizedPath === '/patchbook'" />
      <PatchbookDetail
        v-else-if="normalizedPath.startsWith('/patchbook/')"
        :slug="patchSlug"
      />
      <ExhibitionGalleryPage v-else-if="normalizedPath === exhibitionRoute" />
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
import SentencePracticeManagerView from "./components/sentences/SentencePracticeManagerView.vue";
import SentencePracticeDetailView from "./components/sentences/SentencePracticeDetailView.vue";
import SentencePhraseListView from "./components/sentences/SentencePhraseListView.vue";
import TempImageUploadView from "./components/uploads/TempImageUploadView.vue";
import PatchbookList from "./components/patchbook/PatchbookList.vue";
import PatchbookDetail from "./components/patchbook/PatchbookDetail.vue";
import ExhibitionGalleryPage from "./components/exhibition/ExhibitionGalleryPage.vue";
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
const exhibitionRoute = "/gallery";
const uploadRoute = "/uploads/temp-images";
const sentenceDetailPrefix = "/admin/sentences/";
const phraseDetailPrefix = "/phrases/";

const normalizedPath = computed(() => {
  if (currentPath.value === "/") return "/";
  return currentPath.value.endsWith("/")
    ? currentPath.value.slice(0, -1)
    : currentPath.value;
});

const sentenceDetailId = computed(() => {
  if (!normalizedPath.value.startsWith(sentenceDetailPrefix)) return null;
  const raw = normalizedPath.value.slice(sentenceDetailPrefix.length);
  const id = Number(raw);
  if (!Number.isFinite(id)) return null;
  return id;
});

const phraseDetailId = computed(() => {
  if (!normalizedPath.value.startsWith(phraseDetailPrefix)) return null;
  const raw = normalizedPath.value.slice(phraseDetailPrefix.length);
  const id = Number(raw);
  if (!Number.isFinite(id)) return null;
  return id;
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

const onSelect = (
  view: "manual" | "todo" | "admin" | "llm" | "groq" | "gallery" | "uploads"
) => {
  if (view === "manual") {
    setPath("/manual");
    return;
  }
  if (view === "todo") {
    setPath("/todo");
    return;
  }
  if (view === "admin") {
    setPath("/admin/sentences");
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
  if (view === "gallery") {
    setPath(exhibitionRoute);
    return;
  }
  if (view === "uploads") {
    setPath(uploadRoute);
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
  --nb-btn-bg: #f77f00;
  --nb-btn-accent: #2a4bff;
  --nb-card-shadow: 0 12px 20px rgba(15, 15, 15, 0.35);
  --nb-grid-line: rgba(15, 15, 15, 0.12);
  --nb-border-thick: 4px solid var(--nb-border);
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
  padding: 10px 0 16px;
  position: sticky;
  top: 0;
  z-index: 20;
  background: var(--nb-panel);
  border: var(--nb-border-thick);
  box-shadow: var(--nb-card-shadow);
  border-radius: 18px;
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
  letter-spacing: 0.26em;
  text-transform: uppercase;
  color: var(--nb-ink);
}

.brand-meta {
  font-size: 11px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--muted);
}

.top-actions {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.nav-btn {
  border: var(--nb-border-thick);
  border-radius: 16px;
  padding: 10px 20px;
  font-weight: 700;
  cursor: pointer;
  background: var(--nb-btn-bg);
  color: #0f0f0f;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  box-shadow: var(--nb-card-shadow);
  transition: transform 0.1s ease, box-shadow 0.1s ease, filter 0.1s ease;
}

.nav-btn:hover {
  transform: translate(-2px, -2px);
  box-shadow: 0 16px 32px rgba(15, 15, 15, 0.35);
  filter: brightness(1.05);
}

.nav-btn:focus-visible {
  outline: 3px solid var(--nb-border);
  outline-offset: 4px;
}

.nav-btn:active {
  transform: translate(0, 0);
  box-shadow: 0 10px 24px rgba(15, 15, 15, 0.45);
}

.context-card {
  display: inline-flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 18px;
  background: var(--nb-panel);
  border: var(--nb-border-thick);
  border-radius: 16px;
  box-shadow: 0 12px 30px rgba(15, 15, 15, 0.2);
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.12em;
}

.context-card strong {
  font-size: 13px;
  letter-spacing: 0.04em;
}

.layout {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(0, 0.9fr);
  gap: 32px;
  width: 100%;
  min-width: 0;
}

.layout.single {
  grid-template-columns: 1fr;
}

.panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  padding: 28px;
  border: var(--nb-border-thick);
  box-shadow: var(--nb-card-shadow);
  animation: floatIn 0.6s ease both;
  min-width: 0;
  position: relative;
  overflow: hidden;
}

.panel::before {
  content: "";
  position: absolute;
  inset: 12px;
  border: 3px solid rgba(15, 15, 15, 0.3);
  pointer-events: none;
  border-radius: 14px;
}

.panel.patchbook,
.panel.patchbook-detail {
  background: #ffffff;
  border: var(--nb-border-thick);
  box-shadow: 0 18px 40px rgba(15, 15, 15, 0.28);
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
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 12px 28px rgba(15, 15, 15, 0.2);
  cursor: pointer;
  display: grid;
  gap: 10px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
  border: var(--nb-border-thick);
  position: relative;
  overflow: hidden;
  appearance: none;
  -webkit-appearance: none;
  font: inherit;
}

.entry-card:hover {
  transform: translate(-2px, -2px);
  box-shadow: 0 20px 38px rgba(15, 15, 15, 0.3);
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

.entry-gallery {
  border-top: 3px solid rgba(14, 165, 233, 0.75);
  background: linear-gradient(135deg, rgba(14, 165, 233, 0.12), rgba(255, 255, 255, 0.9));
}

.entry-upload {
  border-top: 3px solid rgba(34, 197, 94, 0.75);
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.12), rgba(255, 255, 255, 0.9));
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
.todo-date input,
.sentence-input {
  padding: 12px 14px;
  border-radius: 10px;
  border: var(--nb-border-thick);
  font-size: 14px;
  font-family: var(--font-mono);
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
  background: rgba(255, 255, 255, 0.88);
  border: var(--nb-border-thick);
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
  border: var(--nb-border-thick);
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
  border: var(--nb-border-thick);
  border-radius: 16px;
  padding: 12px 18px;
  font-weight: 800;
  cursor: pointer;
  background: var(--nb-btn-bg);
  color: #0f0f0f;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  box-shadow: var(--nb-card-shadow);
  transition: transform 0.1s ease, box-shadow 0.1s ease, filter 0.1s ease;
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
  border-color: var(--nb-btn-bg);
  background: var(--nb-btn-bg);
  color: #0f0f0f;
  box-shadow: var(--nb-card-shadow);
}

.btn.ghost {
  background: #fff;
  color: var(--nb-ink);
  border-color: var(--nb-border-thick);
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

.patchbook-admin-nav {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 12px;
}

.sentence-practice-actions .patchbook-admin-nav {
  margin-top: 0;
}

.patchbook-admin-nav .btn.is-active {
  background: #0f0f0f;
  color: #fff;
  border-color: #0f0f0f;
  box-shadow: none;
}

.sentence-practice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.sentence-hero {
  padding: 16px 18px;
  border: var(--nb-border-thick);
  border-radius: 16px;
  background: linear-gradient(135deg, #fff7e2, #fffdf7);
  box-shadow: var(--nb-card-shadow);
}

.sentence-hero-title {
  display: grid;
  gap: 4px;
}

.sentence-hero-title h2 {
  margin: 0;
  font-size: 20px;
  text-wrap: balance;
}

.sentence-hero-actions,
.sentence-list-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sentence-hero-kicker {
  font-size: 11px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: var(--muted);
}

.sentence-hero-sub {
  font-size: 12px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--muted);
}

.sentence-theme {
  background: #0f1d15;
  border: 1px solid #1f3a2b;
  color: #e6f4ec;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.35);
}

.sentence-theme::before {
  border-color: rgba(255, 255, 255, 0.06);
}

.sentence-theme .sentence-practice-header {
  margin-bottom: 24px;
}

.sentence-theme .sentence-hero {
  background: linear-gradient(180deg, #13261b, #0f1d15);
  border: 1px solid #21402f;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.03);
}

.sentence-theme .sentence-hero-title h2 {
  color: #f4fffa;
}

.sentence-theme .sentence-hero-kicker,
.sentence-theme .sentence-hero-sub,
.sentence-theme .sentence-item-sub,
.sentence-theme .sentence-card-label,
.sentence-theme .sentence-detail-meta,
.sentence-theme .sentence-section-meta,
.sentence-theme .sentence-upload-hint {
  color: #9bb7a6;
}

.sentence-theme .sentence-column-left {
  background: #11261a;
  border: 1px solid #1f3a2b;
  border-radius: 16px;
  padding: 16px;
}

.sentence-theme .sentence-composer,
.sentence-theme .sentence-search,
.sentence-theme .sentence-section,
.sentence-theme .sentence-editor,
.sentence-theme .sentence-detail-card {
  background: #13261b;
  border-color: #21402f;
  box-shadow: none;
}

.sentence-theme .sentence-search-input,
.sentence-theme .sentence-composer-input,
.sentence-theme .sentence-input {
  background: #0c1912;
  border-color: #21402f;
  color: #e6f4ec;
}

.sentence-theme .sentence-search-input::placeholder,
.sentence-theme .sentence-composer-input::placeholder,
.sentence-theme .sentence-input::placeholder {
  color: #7e9d8a;
}

.sentence-theme .sentence-item {
  background: #12261a;
  border-color: #21402f;
  box-shadow: none;
}

.sentence-theme .sentence-item:hover {
  background: #163020;
  box-shadow: 0 12px 22px rgba(0, 0, 0, 0.28);
}

.sentence-theme .sentence-item.is-open {
  border-color: #24d269;
  box-shadow: 0 12px 24px rgba(5, 88, 40, 0.4);
}

.sentence-theme .sentence-item.is-highlight {
  background: #1a3524;
  box-shadow: 0 0 0 2px rgba(36, 210, 105, 0.28);
}

.sentence-theme .sentence-card-text {
  color: #f0fff8;
}

.sentence-theme .sentence-card-media {
  background: #0c1912;
}

.sentence-theme .sentence-card-placeholder {
  color: #7e9d8a;
}

.sentence-theme .sentence-card-menu {
  border-color: rgba(255, 255, 255, 0.12);
  background: rgba(12, 25, 18, 0.85);
  color: #dff9ec;
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.28);
}

.sentence-theme .sentence-card-menu.is-active {
  background: #24d269;
  color: #0c1912;
  border-color: #24d269;
}

.sentence-theme .phrase-card-button {
  background: transparent;
}

.sentence-theme .phrase-card-button:hover {
  background: rgba(36, 210, 105, 0.08);
}

.sentence-theme .phrase-card-button:active {
  background: rgba(36, 210, 105, 0.16);
}

.sentence-theme .btn {
  background: #24d269;
  border-color: #24d269;
  color: #0b140e;
  box-shadow: none;
}

.sentence-theme .btn:focus-visible {
  outline: 2px solid rgba(36, 210, 105, 0.6);
  outline-offset: 2px;
}

.sentence-theme .btn.ghost {
  background: #11261a;
  color: #dff9ec;
  border-color: #21402f;
}

.sentence-theme .btn.primary {
  background: #24d269;
  border-color: #24d269;
  color: #0b140e;
}

.sentence-theme .app-toast {
  border-color: rgba(255, 255, 255, 0.08);
  background: #11261a;
  color: #e6f4ec;
}

.sentence-shell {
  display: grid;
  grid-template-columns: 260px minmax(0, 1fr);
  gap: 24px;
  align-items: start;
}

.upload-page .sentence-shell {
  grid-template-columns: 260px minmax(0, 1fr);
}

.sentence-sidebar {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 16px;
  border-radius: 16px;
  background: #11261a;
  border: 1px solid #1f3a2b;
  min-height: 70vh;
}

.upload-sidebar-info {
  display: grid;
  gap: 10px;
  padding: 12px;
  border-radius: 12px;
  background: rgba(15, 35, 25, 0.55);
  border: 1px solid #21402f;
  color: #e8f6ee;
}

.upload-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
}

.upload-sidebar-actions {
  display: grid;
  gap: 10px;
}

.sentence-sidebar-header {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #f1fff8;
}

.sentence-sidebar-header strong {
  font-size: 15px;
}

.sentence-sidebar-header span {
  display: block;
  font-size: 11px;
  color: #9bb7a6;
}

.sentence-sidebar-icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: #24d269;
  color: #0b140e;
  display: grid;
  place-items: center;
  font-weight: 700;
}

.sentence-sidebar-list {
  margin: 0;
  padding: 0;
}

.sentence-sidebar .sentence-card-media {
  display: none;
}

.sentence-sidebar .sentence-card-caption {
  padding: 8px 12px 10px;
}

.sentence-sidebar .sentence-card-actions {
  padding: 0 12px 12px;
  justify-content: flex-start;
  gap: 8px;
}

.sentence-sidebar .sentence-item {
  padding: 0;
}

.sentence-sidebar .sentence-item.is-active {
  border-color: #24d269;
  background: #193423;
}

.sentence-sidebar-action {
  margin-top: auto;
}

.sentence-main {
  display: grid;
  gap: 18px;
}

.sentence-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  background: #11261a;
  border: 1px solid #21402f;
  padding: 12px 16px;
  border-radius: 14px;
}

.upload-main .sentence-topbar {
  align-items: flex-start;
}

.sentence-breadcrumb {
  font-size: 13px;
  color: #b4cbbd;
}

.sentence-topbar-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.sentence-section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.upload-card {
  display: grid;
  gap: 12px;
}

.upload-body {
  display: grid;
  gap: 16px;
}

.upload-dropzone {
  border: 2px dashed rgba(36, 210, 105, 0.35);
  border-radius: 18px;
  padding: 22px;
  background: rgba(17, 38, 26, 0.08);
  display: grid;
  gap: 16px;
  justify-items: center;
  text-align: center;
  position: relative;
}

.upload-dropzone.is-dragging {
  background: rgba(36, 210, 105, 0.15);
  border-color: rgba(36, 210, 105, 0.6);
}

.upload-dropzone-content {
  display: grid;
  gap: 8px;
}

.upload-dropzone-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  border: 2px solid rgba(36, 210, 105, 0.6);
  display: grid;
  place-items: center;
  font-weight: 700;
  color: #0c1a11;
  background: #24d269;
  margin: 0 auto;
}

.upload-dropzone-title {
  font-weight: 700;
  font-size: 15px;
}

.upload-file-button {
  position: relative;
}

.upload-empty {
  padding: 8px 0;
}

.upload-issues {
  border-radius: 12px;
  border: 1px solid rgba(255, 136, 0, 0.4);
  background: rgba(255, 136, 0, 0.08);
  padding: 12px 14px;
  display: grid;
  gap: 8px;
  font-size: 12px;
}

.upload-issues-title {
  font-weight: 700;
  font-size: 12px;
}

.upload-issues ul {
  margin: 0;
  padding-left: 18px;
}

.upload-file-list {
  display: grid;
  gap: 12px;
}

.upload-file-card {
  display: grid;
  grid-template-columns: 64px 1fr auto;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 14px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  background: #fff;
  box-shadow: 0 8px 16px rgba(15, 23, 42, 0.08);
}

.upload-file-card:focus-visible {
  outline: 2px solid rgba(36, 210, 105, 0.5);
  outline-offset: 2px;
}

.upload-file-thumb {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  overflow: hidden;
  background: rgba(15, 23, 42, 0.08);
  display: grid;
  place-items: center;
}

.upload-file-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-file-info {
  display: grid;
  gap: 4px;
  min-width: 0;
}

.upload-file-info strong {
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.upload-result-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.upload-result-list {
  display: grid;
  gap: 10px;
  list-style: none;
  padding: 0;
  margin: 0;
}

.upload-result-list li {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid rgba(15, 23, 42, 0.12);
  background: #fff;
}

.upload-result-path {
  font-family: var(--font-mono);
  font-size: 12px;
  color: #0b140e;
  word-break: break-all;
}

.upload-temp-path {
  display: grid;
  gap: 6px;
  padding: 12px;
  border-radius: 12px;
  border: 1px solid rgba(36, 210, 105, 0.3);
  background: rgba(36, 210, 105, 0.08);
}

.upload-temp-label {
  font-size: 11px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #1e4730;
  font-weight: 700;
}

.sentence-section-head h3 {
  margin: 0;
  font-size: 16px;
  color: #f4fffa;
}

.sentence-preview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.sentence-preview-card {
  position: relative;
  background: #0c1912;
  border: 1px solid #21402f;
  border-radius: 16px;
  overflow: hidden;
  min-height: 160px;
  display: grid;
  place-items: center;
}

.sentence-preview-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.sentence-preview-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  width: 24px;
  height: 24px;
  border-radius: 6px;
  background: rgba(12, 25, 18, 0.8);
  color: #e6f4ec;
  display: grid;
  place-items: center;
  font-size: 12px;
}

.sentence-preview-empty {
  color: #7e9d8a;
  font-size: 12px;
}

.sentence-current-card {
  padding: 20px;
  border-radius: 16px;
  background: #0f1d15;
  border: 1px solid #21402f;
}

.sentence-current-text {
  font-size: 26px;
  font-weight: 700;
  color: #f5fff9;
  line-height: 1.3;
  margin: 0;
}

.sentence-current-meta {
  margin-top: 10px;
  color: #9bb7a6;
  font-size: 12px;
}

.sentence-sidebar-nav {
  display: grid;
  gap: 6px;
}

.sentence-sidebar-nav button {
  background: transparent;
  border: 1px solid transparent;
  color: #b4cbbd;
  text-align: left;
  padding: 8px 10px;
  border-radius: 10px;
  cursor: pointer;
  font: inherit;
}

.sentence-sidebar-nav button:focus-visible {
  outline: 2px solid rgba(36, 210, 105, 0.5);
  outline-offset: 2px;
}

.sentence-sidebar-nav button:hover {
  background: rgba(36, 210, 105, 0.08);
  color: #e6f4ec;
  border-color: #21402f;
}

@media (max-width: 980px) {
  .sentence-shell {
    grid-template-columns: 1fr;
  }

  .sentence-sidebar {
    order: 2;
  }

  .sentence-topbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .sentence-preview-grid {
    grid-template-columns: 1fr;
  }
}

.sentence-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 380px);
  gap: 24px;
}

.sentence-layout-list {
  grid-template-columns: minmax(0, 1fr);
}

.sentence-column {
  display: grid;
  gap: 16px;
  min-width: 0;
}

.sentence-column-right {
  min-width: 0;
}

.sentence-detail-card {
  border: 1px solid var(--border);
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 12px 24px rgba(15, 23, 42, 0.08);
  padding: 18px;
  display: grid;
  gap: 0;
  position: sticky;
  top: 16px;
}

.sentence-detail-page .sentence-detail-card {
  position: static;
}

.sentence-detail-hero {
  align-items: flex-end;
  justify-content: space-between;
}

.sentence-detail-kicker {
  font-size: 12px;
  color: var(--muted);
  margin: 6px 0 0;
}

.sentence-detail-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sentence-detail-empty-actions {
  margin-top: 12px;
}

.sentence-detail-stack {
  display: grid;
  gap: 24px;
}

.sentence-detail-section {
  margin-top: 4px;
}

.sentence-detail-empty {
  display: grid;
  gap: 8px;
  color: var(--muted);
}

.sentence-detail-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.sentence-detail-title {
  font-size: 16px;
  font-weight: 700;
}

.sentence-detail-meta {
  font-size: 12px;
  color: var(--muted);
}

.sentence-detail-media {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 16px;
  overflow: hidden;
  background: #f4f5f7;
  display: grid;
  place-items: center;
}

.sentence-detail-media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.sentence-detail-caption {
  display: grid;
  gap: 8px;
}

.sentence-composer {
  border: 1px solid var(--border);
  border-radius: 18px;
  padding: 14px 16px;
  background: #fff;
  box-shadow: 0 10px 22px rgba(15, 23, 42, 0.08);
  display: grid;
  gap: 10px;
}

.sentence-composer-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
}

.sentence-composer-label {
  font-weight: 700;
  font-size: 15px;
}

.sentence-composer-hint {
  font-size: 12px;
  color: var(--muted);
}

.sentence-composer-row {
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 12px;
  align-items: center;
}

.sentence-composer-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #111;
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 18px;
}

.sentence-composer-input {
  border: 2px solid #111;
  border-radius: 12px;
  padding: 10px 12px;
  font-size: 14px;
  background: #fff;
}

.sentence-composer-input:focus-visible {
  outline: none;
  box-shadow: 6px 6px 0 rgba(42, 75, 255, 0.2);
}

.sentence-composer-action {
  height: 100%;
}

.sentence-search {
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
  border-bottom: 1px solid #111;
  padding-bottom: 6px;
}

.sentence-search-icon {
  width: 16px;
  height: 16px;
  color: var(--muted);
}

.sentence-search-input {
  flex: 1;
  min-width: 0;
  border: none;
  border-radius: 0;
  padding: 6px 2px;
  font-size: 14px;
  background: transparent;
}

.sentence-search-input:focus-visible {
  outline: none;
  border-color: var(--nb-btn-accent);
}

.sentence-search-clear {
  white-space: nowrap;
}

.sentence-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 10px;
}

.sentence-item {
  cursor: pointer;
  background: #fff;
  border-radius: 14px;
  padding: 0;
  border: 1px solid var(--border);
  box-shadow: 0 12px 24px rgba(15, 23, 42, 0.08);
  display: grid;
  gap: 0;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
  scroll-margin-top: 110px;
}

.sentence-item.is-highlight {
  box-shadow: 0 0 0 2px rgba(45, 108, 223, 0.2), 0 14px 26px rgba(15, 23, 42, 0.12);
  background: #f6f8ff;
}

.sentence-item:focus-visible {
  outline: 2px solid rgba(45, 108, 223, 0.35);
  outline-offset: 2px;
}

.sentence-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
}

.sentence-item.is-open {
  border-color: var(--nb-btn-accent);
  box-shadow: 0 12px 24px rgba(42, 75, 255, 0.18);
}

.sentence-section {
  border: 1px solid var(--border);
  border-radius: 14px;
  background: #fff;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.08);
  overflow: hidden;
}

.sentence-section-toggle {
  width: 100%;
  border: none;
  background: #f8f5f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  cursor: pointer;
  text-align: left;
}

.sentence-section-toggle:focus-visible {
  outline: 2px solid rgba(36, 210, 105, 0.45);
  outline-offset: 2px;
}

.sentence-section-title {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.sentence-section-label {
  font-weight: 700;
  font-size: 14px;
}

.sentence-section-meta {
  font-size: 12px;
  color: var(--muted);
}

.sentence-section-chevron {
  width: 16px;
  height: 16px;
  transition: transform 0.2s ease;
}

.sentence-section-chevron.is-open {
  transform: rotate(180deg);
}

.sentence-section-body {
  padding: 16px;
  display: grid;
  gap: 16px;
}

.sentence-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  min-width: 0;
  padding: 12px 14px;
}

.sentence-item-toggle {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 10px;
  background: transparent;
  border: none;
  padding: 0;
  margin: 0;
  text-align: left;
  cursor: pointer;
  color: inherit;
  font: inherit;
  min-width: 0;
  touch-action: manipulation;
}

.sentence-item-toggle:active {
  transform: translateY(1px);
}

.sentence-item-toggle:focus-visible {
  outline: 2px solid rgba(36, 210, 105, 0.45);
  outline-offset: 4px;
  border-radius: 12px;
}

.sentence-item-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: #f0f2f8;
  border: 1px solid #d6dbe5;
  color: #111;
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 13px;
  flex: 0 0 auto;
}

.sentence-item-title {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
  min-width: 0;
}

.sentence-item-chevron {
  width: 16px;
  height: 16px;
  margin-left: auto;
  transition: transform 0.2s ease;
}

.sentence-item-chevron.is-open {
  transform: rotate(180deg);
}

.sentence-item-text {
  font-weight: 700;
  font-size: 13px;
  flex: 1;
  min-width: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sentence-item-sub {
  font-size: 11px;
  color: var(--muted);
}

.sentence-item.is-open .sentence-item-text {
  white-space: normal;
  overflow: visible;
}

.sentence-item-meta {
  font-size: 11px;
  color: var(--muted);
}

.sentence-item-body {
  display: none;
}

.sentence-card-media {
  width: 100%;
  aspect-ratio: 1 / 1;
  background: #f4f5f7;
  display: grid;
  place-items: center;
  cursor: pointer;
  overflow: hidden;
  border-radius: 14px 14px 0 0;
  position: relative;
}

.sentence-card-media img {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: contain;
  object-position: center;
  background: #f4f5f7;
}

.sentence-card-menu {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px solid rgba(15, 23, 42, 0.15);
  background: rgba(255, 255, 255, 0.92);
  color: #111;
  font-size: 18px;
  line-height: 1;
  display: grid;
  place-items: center;
  box-shadow: 0 6px 12px rgba(15, 23, 42, 0.12);
  cursor: pointer;
  z-index: 2;
  touch-action: manipulation;
}

.sentence-card-menu.is-active {
  background: #111;
  color: #fff;
}

.sentence-card-menu:active {
  transform: scale(0.96);
}

.sentence-card-menu:focus-visible {
  outline: none;
  box-shadow: 0 0 0 3px rgba(42, 75, 255, 0.2);
}

.sentence-card-placeholder {
  display: grid;
  place-items: center;
  gap: 8px;
  color: var(--muted);
}

.sentence-card-placeholder-icon {
  font-size: 20px;
}

.sentence-card-placeholder-text {
  font-size: 12px;
}

.sentence-card-caption {
  display: grid;
  gap: 6px;
  padding: 12px 14px 4px;
}

.phrase-card-button {
  display: grid;
  gap: 6px;
  padding: 18px 18px 16px;
  border: none;
  background: transparent;
  text-align: left;
  cursor: pointer;
  width: 100%;
  color: inherit;
  font: inherit;
  border-radius: 14px;
  touch-action: manipulation;
}

.phrase-card-button:hover {
  background: rgba(15, 23, 42, 0.04);
}

.phrase-card-button:active {
  background: rgba(15, 23, 42, 0.08);
}

.phrase-card-button:focus-visible {
  outline: 2px solid rgba(45, 108, 223, 0.35);
  outline-offset: 2px;
}

.sentence-card-label {
  font-size: 11px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--muted);
}

.sentence-card-text {
  font-size: 14px;
  line-height: 1.5;
  color: #111;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.sentence-card-text.is-open {
  -webkit-line-clamp: initial;
  overflow: visible;
}

.sentence-card-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 14px 12px;
  justify-content: flex-end;
}

.sentence-editor {
  display: grid;
  gap: 12px;
  padding: 18px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 14px;
  border: var(--nb-border-thick);
}

.sentence-label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: var(--muted);
}

.sentence-editor-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.practice-calendar {
  display: grid;
  gap: 16px;
  padding: 18px;
  border-radius: 14px;
  border: var(--nb-border-thick);
  background: rgba(255, 255, 255, 0.92);
}

.calendar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.calendar-title {
  font-weight: 700;
}

.calendar-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 12px;
}

.calendar-weekday {
  font-size: 11px;
  text-transform: uppercase;
  color: var(--muted);
  text-align: center;
}

.calendar-cell {
  border: 1px solid rgba(15, 15, 15, 0.15);
  background: #fff;
  border-radius: 10px;
  min-height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-family: var(--font-sans);
  font-size: 13px;
}

.calendar-cell.is-muted {
  opacity: 0.4;
  cursor: default;
}

.calendar-cell.is-done {
  background: rgba(247, 127, 0, 0.2);
  border-color: rgba(247, 127, 0, 0.65);
  font-weight: 700;
}

.calendar-cell.is-today {
  outline: 2px solid var(--nb-btn-accent);
}

.sentence-images {
  display: grid;
  gap: 18px;
}

.sentence-images-header h3 {
  margin: 0;
  font-size: 16px;
}

.sentence-images-sub {
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--muted);
}

.sentence-image-upload {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.sentence-file-input {
  display: none;
}

.sentence-upload-hint {
  font-size: 11px;
  color: var(--muted);
}

.sentence-image-empty {
  font-size: 12px;
  color: var(--muted);
  padding: 8px 0;
}

.sentence-image-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 20px;
}

.sentence-image-grid.single {
  grid-template-columns: minmax(0, 1fr);
}

.sentence-image-card {
  display: grid;
  gap: 12px;
  background: #fff;
  border-radius: 18px;
  padding: 16px;
  border: 4px solid #0f172a;
  box-shadow: 10px 10px 0 rgba(15, 23, 42, 0.22);
  position: relative;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.sentence-image-card:hover {
  transform: translateY(-4px);
  box-shadow: 14px 14px 0 rgba(15, 23, 42, 0.28);
}

.sentence-image-preview {
  width: 100%;
  aspect-ratio: 4 / 3;
  border-radius: 14px;
  overflow: hidden;
  border: 1px dashed rgba(15, 15, 15, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(15, 15, 15, 0.03);
  position: relative;
}

.sentence-image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.sentence-image-placeholder {
  font-size: 12px;
  color: var(--muted);
}

.sentence-image-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  background: #0f172a;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  padding: 4px 8px;
  border-radius: 999px;
  letter-spacing: 0.02em;
  box-shadow: 2px 2px 0 rgba(0, 0, 0, 0.25);
}

.sentence-image-remove {
  position: absolute;
  bottom: 10px;
  right: 10px;
  border-radius: 999px;
  border: 2px solid #0f172a;
  background: #fff;
  color: #0f172a;
  font-size: 11px;
  font-weight: 700;
  padding: 6px 10px;
  box-shadow: 3px 3px 0 rgba(15, 23, 42, 0.2);
  cursor: pointer;
  transition: transform 0.12s ease, box-shadow 0.12s ease;
}

.sentence-image-remove:hover {
  transform: translateY(-1px);
  box-shadow: 4px 4px 0 rgba(15, 23, 42, 0.25);
}

.sentence-image-open {
  position: absolute;
  bottom: 10px;
  left: 10px;
  border-radius: 999px;
  border: 2px solid #0f172a;
  background: rgba(255, 255, 255, 0.92);
  color: #0f172a;
  font-size: 11px;
  font-weight: 700;
  padding: 6px 10px;
  box-shadow: 3px 3px 0 rgba(15, 23, 42, 0.2);
  cursor: pointer;
  transition: transform 0.12s ease, box-shadow 0.12s ease;
}

.sentence-image-open:hover {
  transform: translateY(-1px);
  box-shadow: 4px 4px 0 rgba(15, 23, 42, 0.25);
}

.sentence-image-remove:focus-visible,
.sentence-image-open:focus-visible,
.sentence-image-modal-close:focus-visible {
  outline: 2px solid rgba(36, 210, 105, 0.6);
  outline-offset: 2px;
}

.sentence-image-modal {
  position: fixed;
  inset: 0;
  z-index: 2000;
  display: grid;
  place-items: center;
  padding: 24px;
}

.sentence-image-modal-backdrop {
  position: absolute;
  inset: 0;
  background: rgba(15, 23, 42, 0.6);
  backdrop-filter: blur(6px);
}

.sentence-image-modal-panel {
  position: relative;
  width: min(820px, 94vw);
  background: #fff;
  border-radius: 22px;
  border: 4px solid #0f172a;
  box-shadow: 18px 18px 0 rgba(15, 23, 42, 0.25);
  display: grid;
  gap: 12px;
  padding: 16px;
  z-index: 1;
}

.sentence-image-modal-header {
  display: grid;
  grid-template-columns: 1fr auto auto;
  align-items: center;
  gap: 12px;
}

.sentence-image-modal-title {
  font-weight: 700;
  font-size: 14px;
}

.sentence-image-modal-count {
  font-size: 12px;
  color: var(--muted);
}

.sentence-image-modal-close {
  border-radius: 999px;
  border: 2px solid #0f172a;
  background: #fff;
  color: #0f172a;
  font-size: 11px;
  font-weight: 700;
  padding: 6px 12px;
  box-shadow: 3px 3px 0 rgba(15, 23, 42, 0.2);
  cursor: pointer;
}

.sentence-image-modal-body {
  border-radius: 16px;
  overflow: hidden;
  background: rgba(15, 15, 15, 0.06);
  border: 1px dashed rgba(15, 15, 15, 0.25);
  display: grid;
  place-items: center;
  min-height: min(60vh, 520px);
}

.sentence-image-modal-body img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.sentence-image-modal-actions {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

@media (max-width: 1024px) {
  .sentence-layout {
    grid-template-columns: 1fr;
  }

  .sentence-detail-card {
    position: static;
  }
}

@media (max-width: 720px) {
  .sentence-practice-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .sentence-composer-row {
    grid-template-columns: 1fr;
  }

  .sentence-composer-action {
    width: 100%;
  }

  .sentence-composer-avatar {
    display: none;
  }

  .sentence-search {
    flex-direction: column;
    align-items: stretch;
  }

  .sentence-search-clear {
    width: 100%;
  }

  .sentence-section-body {
    padding: 12px;
  }

  .sentence-item-header {
    flex-direction: column;
    align-items: stretch;
  }

  .sentence-item-header .btn {
    align-self: flex-end;
  }

  .calendar-grid {
    gap: 8px;
  }

  .calendar-cell {
    min-height: 44px;
    font-size: 11px;
  }

  .sentence-image-grid {
    grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
    gap: 14px;
  }

  .upload-file-card {
    grid-template-columns: 1fr;
    align-items: stretch;
  }

  .upload-file-thumb {
    width: 100%;
    height: 140px;
  }

  .upload-result-list li {
    flex-direction: column;
    align-items: flex-start;
  }

  .sentence-image-modal-panel {
    width: 100%;
    padding: 12px;
    box-shadow: 10px 10px 0 rgba(15, 23, 42, 0.22);
  }

  .sentence-image-modal-header {
    grid-template-columns: 1fr auto;
  }

  .sentence-image-modal-count {
    order: 3;
    grid-column: 1 / -1;
  }
}

@media (prefers-reduced-motion: reduce) {
  .sentence-item,
  .sentence-item:hover,
  .sentence-section-chevron {
    transition: none;
    transform: none;
  }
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
