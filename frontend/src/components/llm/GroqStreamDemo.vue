<template>
  <section class="panel groq-stream">
    <div class="wrap">
      <h2>Groq Streaming Test</h2>

      <textarea v-model="s.prompt" rows="4" placeholder="Prompt"></textarea>

      <div class="btns">
        <button :disabled="s.state === 'streaming'" @click="s.start()">Start</button>
        <button :disabled="s.state !== 'streaming'" @click="s.stop()">Stop</button>
        <span class="state">state: {{ s.state }}</span>
      </div>

      <div class="usage">
        <span>usage: prompt {{ s.usagePromptTokens ?? "-" }}</span>
        <span>completion {{ s.usageCompletionTokens ?? "-" }}</span>
        <span>total usage {{ s.usageTotalTokens ?? "-" }}</span>
      </div>

      <pre class="out">{{ s.output }}</pre>

      <p v-if="s.state === 'error'" class="err">
        {{ s.error }}
      </p>
    </div>
  </section>
</template>

<script setup lang="ts">
import { useGroqStreamStore } from "../../stores/groqStream";

const s = useGroqStreamStore();
</script>

<style scoped>
.wrap {
  max-width: 860px;
  margin: 24px auto;
  padding: 16px;
}

textarea {
  width: 100%;
  padding: 10px;
  font-size: 14px;
  font-family: var(--font-sans);
}

.btns {
  display: flex;
  gap: 8px;
  align-items: center;
  margin: 12px 0;
}

.state {
  margin-left: auto;
  opacity: 0.7;
  font-size: 12px;
}

.usage {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 8px;
}

.out {
  white-space: pre-wrap;
  background: #111;
  color: #eee;
  padding: 12px;
  min-height: 160px;
  border-radius: 8px;
  font-family: var(--font-mono);
}

.err {
  color: #c00;
}

button {
  padding: 8px 12px;
}
</style>
