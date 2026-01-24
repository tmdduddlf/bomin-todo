<template>
  <section class="panel groq-stream">
    <div class="wrap">
      <header class="page-head">
        <div>
          <p class="eyebrow">Groq Demo</p>
          <h2>Streaming Playground</h2>
          <p class="sub">
            Bento-grid layout inspired by modern Groq-style chat demos. The chat stays central while
            options and presets remain one click away.
          </p>
        </div>
        <div class="state-pill" :class="`is-${s.state}`">{{ s.state }}</div>
      </header>

      <div class="bento-grid">
        <section class="card chat-card span-8 row-span-3" aria-label="Chat">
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
              <button type="button" :disabled="s.state === 'streaming'" @click="s.start()">Start</button>
              <button type="button" :disabled="s.state !== 'streaming'" @click="s.stop()">Stop</button>
              <span class="hint">Enter to start · Shift/Ctrl+Enter for newline</span>
            </div>
            <p v-if="s.state === 'error'" class="err" role="alert">
              {{ s.error }}
            </p>
          </div>
        </section>

        <section class="card presets-card span-4" aria-label="Preset prompts">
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

        <section class="card options-card span-4" aria-label="Model and options">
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

        <section class="card metrics-card span-4" aria-label="Metrics">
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

        <section class="card recent-card span-8" aria-label="Recent prompts">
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
.groq-stream {
  --space-1: 4px;
  --space-2: 8px;
  --space-3: 12px;
  --space-4: 16px;
  --space-5: 24px;
  --space-6: 32px;
  --radius-sm: 12px;
  --radius-md: 16px;
  --radius-lg: 22px;
  --border: rgba(18, 22, 33, 0.12);
  --shadow-sm: 0 6px 18px rgba(17, 21, 28, 0.08);
  --shadow-md: 0 16px 28px rgba(17, 21, 28, 0.12);
  --text-strong: #111827;
  --text-muted: #4b5563;
  --text-subtle: #6b7280;
  --surface: #ffffff;
  --surface-soft: #f6f7fb;
  --surface-ink: #12141a;
  --surface-ink-muted: #e5e7eb;
  --accent: #111827;
  --accent-soft: #eef0f4;
  --focus: #1d4ed8;
  --font-display: "Fraunces", "Iowan Old Style", "Palatino", serif;
  --font-body: "Manrope", "Noto Sans", "Apple SD Gothic Neo", "Malgun Gothic", sans-serif;
  background: radial-gradient(circle at top left, #f9fafb 0%, #f2f4f8 45%, #eef1f5 100%);
  color: var(--text-strong);
}

.wrap {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-6) var(--space-5) 80px;
  font-family: var(--font-body);
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: var(--space-4);
  margin-bottom: var(--space-5);
}

.eyebrow {
  margin: 0 0 var(--space-2);
  text-transform: uppercase;
  letter-spacing: 0.18em;
  font-size: 11px;
  color: var(--text-subtle);
}

.page-head h2 {
  margin: 0;
  font-family: var(--font-display);
  font-size: clamp(28px, 3vw, 40px);
  letter-spacing: 0.02em;
}

.sub {
  margin: var(--space-2) 0 0;
  max-width: 64ch;
  color: var(--text-muted);
  line-height: 1.6;
}

.state-pill {
  padding: 6px 12px;
  border-radius: 999px;
  background: var(--surface);
  border: 1px solid var(--border);
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

.state-pill.is-streaming {
  background: #111827;
  color: #fff;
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
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  padding: var(--space-4);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
  transition: border 160ms ease, box-shadow 160ms ease, transform 160ms ease;
}

.card:hover {
  box-shadow: var(--shadow-md);
  border-color: rgba(17, 24, 39, 0.18);
}

.card:focus-within {
  box-shadow: var(--shadow-md);
  border-color: rgba(29, 78, 216, 0.4);
}

.card-head {
  display: flex;
  justify-content: space-between;
  gap: var(--space-3);
  align-items: center;
}

.card-head h3 {
  margin: 0;
  font-size: 18px;
}

.card-sub {
  margin: var(--space-1) 0 0;
  color: var(--text-subtle);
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
  border-radius: 999px;
  background: var(--accent-soft);
  color: var(--accent);
  font-size: 12px;
  font-weight: 600;
}

.state-text {
  font-size: 12px;
  color: var(--text-subtle);
}

.chat-card {
  min-height: 520px;
}

.chat-body {
  flex: 1;
  background: var(--surface-soft);
  border-radius: var(--radius-md);
  padding: var(--space-4);
  overflow: auto;
  position: relative;
}

.out {
  margin: 0;
  white-space: pre-wrap;
  font-family: var(--font-mono);
  color: #111827;
  font-size: 14px;
  line-height: 1.6;
}

.empty {
  margin: var(--space-2) 0 0;
  color: var(--text-subtle);
  font-size: 13px;
}

.chat-input {
  border-top: 1px solid var(--border);
  padding-top: var(--space-3);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.field-label {
  text-transform: uppercase;
  letter-spacing: 0.12em;
  font-size: 11px;
  color: var(--text-subtle);
}

textarea {
  width: 100%;
  padding: var(--space-3);
  border-radius: var(--radius-md);
  border: 1px solid var(--border);
  background: #fff;
  font-family: var(--font-body);
  font-size: 14px;
  line-height: 1.6;
  resize: vertical;
}

textarea:focus {
  outline: none;
  border-color: rgba(29, 78, 216, 0.5);
  box-shadow: 0 0 0 3px rgba(29, 78, 216, 0.18);
}

.input-actions {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  flex-wrap: wrap;
}

button {
  padding: 8px 14px;
  border-radius: 10px;
  border: 1px solid var(--border);
  background: var(--accent);
  color: #fff;
  font-weight: 600;
  font-size: 13px;
  transition: transform 120ms ease, box-shadow 120ms ease, background 120ms ease;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

button:not(:disabled):hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 14px rgba(17, 24, 39, 0.12);
}

button:focus-visible,
select:focus-visible,
input:focus-visible,
textarea:focus-visible {
  outline: 2px solid var(--focus);
  outline-offset: 2px;
}

.hint {
  color: var(--text-subtle);
  font-size: 12px;
}

.err {
  margin: 0;
  color: #b42318;
  font-size: 13px;
}

.chip-grid {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-2);
}

.chip {
  background: #fff;
  border: 1px solid var(--border);
  color: var(--text-strong);
  padding: 6px 10px;
  border-radius: 999px;
  font-size: 12px;
}

.chip:hover {
  background: var(--accent-soft);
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
  border: 1px solid var(--border);
  background: #fff;
  font-family: var(--font-body);
  font-size: 13px;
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
  background: var(--surface-soft);
  border-radius: var(--radius-sm);
  padding: var(--space-3);
  display: grid;
  gap: var(--space-1);
}

.metric-label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: var(--text-subtle);
}

.metric-value {
  font-size: 14px;
  font-weight: 600;
}

.recent-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.recent-item {
  text-align: left;
  background: #fff;
  border: 1px solid var(--border);
  color: var(--text-strong);
  padding: 10px 12px;
  border-radius: var(--radius-md);
  font-size: 13px;
}

.recent-item:hover {
  background: var(--accent-soft);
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
    flex-direction: column;
    align-items: flex-start;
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
    background: var(--surface);
    padding-bottom: var(--space-3);
  }

  .wrap {
    padding-bottom: 120px;
  }
}
</style>
