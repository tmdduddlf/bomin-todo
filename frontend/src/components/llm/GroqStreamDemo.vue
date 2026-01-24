<template>
  <section class="panel groq-stream">
    <div class="wrap">
      <header class="page-head">
        <div class="head-main">
          <div class="title-row">
            <span class="tag">Live</span>
            <span class="tag alt">SSE</span>
          </div>
          <p class="eyebrow">Groq Stream Lab</p>
          <h2>Neo-Brutal Streaming Console</h2>
          <p class="sub">
            Chunky cards, loud borders, and high-contrast controls built for fast streaming without
            losing clarity.
          </p>
        </div>
        <div class="state-box" aria-live="polite">
          <span class="state-label">Status</span>
          <div class="state-pill" :class="`is-${s.state}`">{{ s.state }}</div>
        </div>
      </header>

      <div class="bento-grid">
        <section class="card chat-card tone-cream span-8 row-span-3" aria-label="Chat">
          <div class="card-head">
            <div>
              <h3>Conversation</h3>
              <p class="card-sub">Streaming output with a steady input lane.</p>
            </div>
            <div class="head-meta">
              <span class="badge" aria-label="Selected model">{{ s.model }}</span>
              <span class="state-text">state: {{ s.state }}</span>
            </div>
          </div>

          <div class="chat-body" :aria-busy="s.state === 'streaming'">
            <pre class="out" aria-live="polite">{{ s.output }}</pre>
            <p v-if="!s.output" class="empty">Streaming output appears here.</p>
          </div>

          <div class="chat-input">
            <label class="field-label" for="groq-prompt">Message</label>
            <textarea
              id="groq-prompt"
              v-model="s.prompt"
              rows="3"
              placeholder="Type a prompt. Enter to start."
              @keydown="onPromptKeydown"
              aria-label="Prompt input"
            ></textarea>
            <div class="input-actions">
              <button
                type="button"
                class="btn primary"
                :disabled="s.state === 'streaming'"
                @click="s.start()"
              >
                Start
              </button>
              <button
                type="button"
                class="btn secondary"
                :disabled="s.state !== 'streaming'"
                @click="s.stop()"
              >
                Stop
              </button>
              <span class="hint">Enter to start · Shift/Ctrl+Enter for newline</span>
            </div>
            <p v-if="s.state === 'error'" class="err" role="alert">
              {{ s.error }}
            </p>
          </div>
        </section>

        <section class="card presets-card tone-yellow span-4" aria-label="Preset prompts">
          <div class="card-head">
            <div>
              <h3>Preset prompts</h3>
              <p class="card-sub">Quick starters for common tasks.</p>
            </div>
          </div>
          <div class="chip-grid">
            <button
              v-for="preset in presets"
              :key="preset.label"
              type="button"
              class="chip"
              :aria-label="`Apply preset: ${preset.label}`"
              @click="applyPreset(preset.text)"
            >
              {{ preset.label }}
            </button>
          </div>
        </section>

        <section class="card options-card tone-paper span-4" aria-label="Model and options">
          <div class="card-head">
            <div>
              <h3>Model &amp; options</h3>
              <p class="card-sub">Tune quality and length without losing flow.</p>
            </div>
          </div>
          <div class="form-grid">
            <div class="form-group">
              <label class="field-label" for="groq-model">Model</label>
              <select id="groq-model" v-model="s.model" aria-label="Model selection">
                <option v-for="model in modelOptions" :key="model" :value="model">{{ model }}</option>
              </select>
            </div>

            <div class="form-group">
              <label class="field-label" for="groq-temperature">Temperature</label>
              <div class="range-row">
                <input
                  id="groq-temperature"
                  v-model.number="s.temperature"
                  type="range"
                  min="0"
                  max="1.5"
                  step="0.1"
                  aria-label="Temperature"
                />
                <input
                  v-model.number="s.temperature"
                  type="number"
                  min="0"
                  max="1.5"
                  step="0.1"
                  aria-label="Temperature value"
                />
              </div>
            </div>

            <div class="form-group">
              <label class="field-label" for="groq-max-tokens">Max tokens</label>
              <input
                id="groq-max-tokens"
                v-model.number="s.maxTokens"
                type="number"
                min="16"
                max="8192"
                step="16"
                aria-label="Max tokens"
              />
            </div>
          </div>
        </section>

        <section class="card metrics-card tone-mint span-4" aria-label="Metrics">
          <div class="card-head">
            <div>
              <h3>Metrics</h3>
              <p class="card-sub">Usage and session health.</p>
            </div>
          </div>
          <div class="metric-grid">
            <div class="metric">
              <span class="metric-label">Requests</span>
              <span class="metric-value">{{ s.requestCount }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">Last latency</span>
              <span class="metric-value">{{ formatMs(s.lastDurationMs) }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">Prompt tokens</span>
              <span class="metric-value">{{ s.usagePromptTokens ?? "-" }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">Completion tokens</span>
              <span class="metric-value">{{ s.usageCompletionTokens ?? "-" }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">Total tokens</span>
              <span class="metric-value">{{ s.usageTotalTokens ?? "-" }}</span>
            </div>
            <div class="metric">
              <span class="metric-label">State</span>
              <span class="metric-value">{{ s.state }}</span>
            </div>
          </div>
        </section>

        <section class="card recent-card tone-blue span-8" aria-label="Recent prompts">
          <div class="card-head">
            <div>
              <h3>Recent prompts</h3>
              <p class="card-sub">Tap to reuse your last messages.</p>
            </div>
          </div>
          <div class="recent-list">
            <button
              v-for="item in s.recentPrompts"
              :key="item"
              type="button"
              class="recent-item"
              :aria-label="`Use recent prompt: ${item}`"
              @click="applyPreset(item)"
            >
              {{ item }}
            </button>
            <p v-if="s.recentPrompts.length === 0" class="empty">No history yet.</p>
          </div>
        </section>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { useGroqStreamStore } from "../../stores/groqStream";

const s = useGroqStreamStore();

const presets = [
  { label: "Summarize", text: "Summarize the prompt in 3 concise bullets." },
  { label: "Brainstorm", text: "Give 5 creative ideas with short explanations." },
  { label: "Rewrite", text: "Rewrite this to be clearer and more friendly." },
  { label: "Action plan", text: "Turn this into a step-by-step plan." },
  { label: "Extract", text: "Extract key entities and outputs as JSON." },
  { label: "Translate", text: "Translate this into natural Korean." },
];

const modelOptions = ["qwen/qwen3-32b", "openai/gpt-oss-120b", "llama-3.1-8b-instant"];

function applyPreset(text: string) {
  s.prompt = text;
}

function formatMs(value: number | null) {
  if (value == null) return "-";
  return `${Math.round(value)} ms`;
}

function onPromptKeydown(event: KeyboardEvent) {
  if (event.isComposing) return;
  if (event.key !== "Enter") return;
  if (event.shiftKey || event.ctrlKey) return;
  event.preventDefault();
  if (s.state !== "streaming") s.start();
}
</script>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;600&family=Saira+Condensed:wght@700&family=Space+Grotesk:wght@400;600;700&display=swap");

.groq-stream {
  --space-1: 6px;
  --space-2: 10px;
  --space-3: 14px;
  --space-4: 20px;
  --space-5: 28px;
  --space-6: 36px;
  --radius-sm: 4px;
  --radius-md: 8px;
  --radius-lg: 14px;
  --ink: #0f0f0f;
  --cream: #fff6d6;
  --paper: #fffdf7;
  --yellow: #ffe44d;
  --orange: #ff5a1f;
  --blue: #2a4bff;
  --mint: #25d7a0;
  --pink: #ffb8da;
  --shadow-sm: 5px 5px 0 var(--ink);
  --shadow-md: 9px 9px 0 var(--ink);
  --shadow-lg: 14px 14px 0 var(--ink);
  --text-strong: #0f0f0f;
  --text-muted: #2a2a2a;
  --text-subtle: #3f3f3f;
  --focus: #0f0f0f;
  --font-display: "Saira Condensed", "Space Grotesk", "Arial Black", sans-serif;
  --font-body: "Space Grotesk", "Noto Sans KR", "Helvetica", sans-serif;
  --font-mono: "JetBrains Mono", "SFMono-Regular", "Menlo", monospace;
  position: relative;
  background: var(--cream);
  background-image: repeating-linear-gradient(
      90deg,
      rgba(15, 15, 15, 0.14) 0 2px,
      transparent 2px 24px
    ),
    repeating-linear-gradient(0deg, rgba(15, 15, 15, 0.14) 0 2px, transparent 2px 24px);
  color: var(--text-strong);
  overflow: hidden;
}

.groq-stream::before,
.groq-stream::after {
  content: "";
  position: absolute;
  pointer-events: none;
  z-index: 0;
}

.groq-stream::before {
  inset: -40px;
  background: radial-gradient(circle at 20% 20%, rgba(42, 75, 255, 0.12), transparent 55%),
    radial-gradient(circle at 80% 10%, rgba(255, 90, 31, 0.12), transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(37, 215, 160, 0.12), transparent 55%);
}

.groq-stream::after {
  width: 220px;
  height: 220px;
  border: 4px solid var(--ink);
  background: rgba(255, 184, 218, 0.4);
  top: 32px;
  right: -60px;
  transform: rotate(7deg);
  box-shadow: var(--shadow-lg);
}

.wrap {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-6) var(--space-5) 90px;
  font-family: var(--font-body);
  position: relative;
  z-index: 1;
}

.page-head {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: var(--space-4);
  margin-bottom: var(--space-5);
  border: 4px solid var(--ink);
  padding: var(--space-4);
  background: var(--yellow);
  box-shadow: var(--shadow-lg);
  position: relative;
}

.title-row {
  display: flex;
  gap: var(--space-2);
  align-items: center;
  margin-bottom: var(--space-2);
}

.tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  border: 3px solid var(--ink);
  background: var(--pink);
  font-size: 11px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.16em;
  box-shadow: var(--shadow-sm);
  transform: rotate(-2deg);
}

.tag.alt {
  background: var(--mint);
  transform: rotate(2deg);
}

.eyebrow {
  margin: 0 0 var(--space-2);
  text-transform: uppercase;
  letter-spacing: 0.26em;
  font-size: 12px;
  color: var(--text-muted);
}

.page-head h2 {
  margin: 0;
  font-family: var(--font-display);
  font-size: clamp(32px, 3.8vw, 48px);
  letter-spacing: 0.02em;
  text-transform: uppercase;
}

.sub {
  margin: var(--space-2) 0 0;
  max-width: 64ch;
  color: var(--text-muted);
  line-height: 1.7;
}

.state-box {
  display: grid;
  gap: var(--space-2);
  align-content: center;
  justify-items: end;
  text-align: right;
  background: var(--paper);
  border: 3px solid var(--ink);
  padding: 12px 14px;
  box-shadow: var(--shadow-sm);
}

.state-label {
  text-transform: uppercase;
  letter-spacing: 0.2em;
  font-size: 11px;
  font-weight: 700;
}

.state-pill {
  padding: 10px 16px;
  border-radius: var(--radius-sm);
  background: var(--paper);
  border: 3px solid var(--ink);
  font-size: 12px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  box-shadow: var(--shadow-sm);
}

.state-pill.is-streaming {
  background: var(--orange);
  color: #0f0f0f;
}

.bento-grid {
  display: grid;
  grid-template-columns: repeat(12, minmax(0, 1fr));
  gap: var(--space-4);
  grid-auto-rows: minmax(120px, auto);
}

.span-8 {
  grid-column: span 8;
}

.span-4 {
  grid-column: span 4;
}

.row-span-3 {
  grid-row: span 3;
}

.card {
  background: var(--card-bg, var(--paper));
  border: 4px solid var(--ink);
  border-radius: var(--radius-lg);
  padding: calc(var(--space-4) + 8px) var(--space-4) var(--space-4);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
  transition: transform 140ms ease, box-shadow 140ms ease;
  position: relative;
}

.card::before {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  height: 10px;
  background: var(--card-accent, var(--orange));
  border-bottom: 4px solid var(--ink);
  border-top-left-radius: calc(var(--radius-lg) - 2px);
  border-top-right-radius: calc(var(--radius-lg) - 2px);
}

.card:hover {
  transform: translate(-2px, -2px);
  box-shadow: var(--shadow-md);
}

.card:focus-within {
  box-shadow: var(--shadow-md);
  outline: 3px solid var(--ink);
  outline-offset: 4px;
}

.card-head {
  display: flex;
  justify-content: space-between;
  gap: var(--space-3);
  align-items: center;
}

.card-head h3 {
  margin: 0;
  font-size: 20px;
  text-transform: uppercase;
  font-family: var(--font-display);
  letter-spacing: 0.04em;
}

.card-sub {
  margin: var(--space-1) 0 0;
  color: var(--text-muted);
  font-size: 13px;
}

.head-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: var(--space-2);
}

.badge {
  padding: 6px 10px;
  border-radius: var(--radius-sm);
  background: var(--pink);
  color: var(--text-strong);
  border: 2px solid var(--ink);
  font-size: 12px;
  font-weight: 800;
}

.state-text {
  font-size: 12px;
  color: var(--text-muted);
}

.chat-card {
  min-height: 520px;
}

.chat-body {
  flex: 1;
  background: #ffffff;
  border-radius: var(--radius-md);
  border: 4px solid var(--ink);
  padding: var(--space-4);
  overflow: auto;
  position: relative;
  box-shadow: inset 0 0 0 2px rgba(15, 15, 15, 0.1);
}

.out {
  margin: 0;
  white-space: pre-wrap;
  font-family: var(--font-mono);
  color: var(--text-strong);
  font-size: 14px;
  line-height: 1.7;
}

.empty {
  margin: var(--space-2) 0 0;
  color: var(--text-subtle);
  font-size: 13px;
}

.chat-input {
  border-top: 4px solid var(--ink);
  padding-top: var(--space-3);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.field-label {
  text-transform: uppercase;
  letter-spacing: 0.14em;
  font-size: 12px;
  color: var(--text-muted);
  font-weight: 700;
}

textarea {
  width: 100%;
  padding: var(--space-3);
  border-radius: var(--radius-md);
  border: 3px solid var(--ink);
  background: #ffffff;
  font-family: var(--font-body);
  font-size: 14px;
  line-height: 1.6;
  resize: vertical;
  box-shadow: var(--shadow-sm);
}

textarea:focus {
  outline: none;
  border-color: var(--ink);
  box-shadow: 6px 6px 0 var(--blue);
}

.input-actions {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  flex-wrap: wrap;
}

.btn {
  padding: 10px 16px;
  border-radius: var(--radius-sm);
  border: 3px solid var(--ink);
  background: var(--orange);
  color: #0f0f0f;
  font-weight: 800;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  box-shadow: var(--shadow-sm);
  transition: transform 120ms ease, box-shadow 120ms ease, background 120ms ease;
}

.btn.secondary {
  background: var(--blue);
  color: #ffffff;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn:not(:disabled):hover {
  transform: translate(-1px, -1px);
  box-shadow: var(--shadow-md);
}

button:focus-visible,
select:focus-visible,
input:focus-visible,
textarea:focus-visible {
  outline: 3px solid var(--focus);
  outline-offset: 3px;
}

.hint {
  color: var(--text-muted);
  font-size: 12px;
}

.err {
  margin: 0;
  color: #0f0f0f;
  font-size: 13px;
  background: #ffd4c2;
  border: 2px solid var(--ink);
  padding: 6px 8px;
  border-radius: var(--radius-sm);
}

.chip-grid {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-2);
}

.chip {
  background: #ffffff;
  border: 2px solid var(--ink);
  color: var(--text-strong);
  padding: 6px 10px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 700;
  box-shadow: 3px 3px 0 var(--ink);
}

.chip:hover {
  background: rgba(255, 255, 255, 0.8);
  transform: translate(-1px, -1px);
}

.form-grid {
  display: grid;
  gap: var(--space-3);
}

.form-group {
  display: grid;
  gap: var(--space-2);
}

select,
input[type="number"],
input[type="range"] {
  width: 100%;
}

select,
input[type="number"] {
  padding: 8px 10px;
  border-radius: var(--radius-sm);
  border: 3px solid var(--ink);
  background: #ffffff;
  font-family: var(--font-body);
  font-size: 13px;
  box-shadow: var(--shadow-sm);
}

.range-row {
  display: grid;
  grid-template-columns: 1fr 70px;
  gap: var(--space-2);
  align-items: center;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-3);
}

.metric {
  background: #ffffff;
  border-radius: var(--radius-sm);
  border: 2px solid var(--ink);
  padding: var(--space-3);
  display: grid;
  gap: var(--space-1);
  box-shadow: 3px 3px 0 var(--ink);
}

.metric-label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.14em;
  color: var(--text-muted);
  font-weight: 700;
}

.metric-value {
  font-size: 14px;
  font-weight: 800;
}

.recent-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.recent-item {
  text-align: left;
  background: #ffffff;
  border: 2px solid var(--ink);
  color: var(--text-strong);
  padding: 10px 12px;
  border-radius: var(--radius-md);
  font-size: 13px;
  box-shadow: 4px 4px 0 var(--ink);
}

.recent-item:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: translate(-1px, -1px);
}

.tone-yellow {
  --card-bg: var(--yellow);
  --card-accent: var(--orange);
}

.tone-paper {
  --card-bg: var(--paper);
  --card-accent: var(--blue);
}

.tone-cream {
  --card-bg: #ffffff;
  --card-accent: var(--pink);
}

.tone-mint {
  --card-bg: rgba(37, 215, 160, 0.2);
  --card-accent: var(--mint);
}

.tone-blue {
  --card-bg: rgba(42, 75, 255, 0.16);
  --card-accent: var(--blue);
}

@media (max-width: 1024px) {
  .bento-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .span-8 {
    grid-column: span 2;
  }

  .span-4 {
    grid-column: span 1;
  }

  .row-span-3 {
    grid-row: span 2;
  }
}

@media (max-width: 680px) {
  .page-head {
    grid-template-columns: 1fr;
  }

  .bento-grid {
    grid-template-columns: 1fr;
  }

  .span-8,
  .span-4 {
    grid-column: span 1;
  }

  .row-span-3 {
    grid-row: span 1;
  }

  .chat-card {
    min-height: calc(100vh - 160px);
  }

  .chat-body {
    max-height: calc(100vh - 260px);
  }

  .chat-input {
    position: sticky;
    bottom: 0;
    background: var(--paper);
    padding-bottom: var(--space-3);
  }

  .wrap {
    padding-bottom: 120px;
  }
}
</style>
