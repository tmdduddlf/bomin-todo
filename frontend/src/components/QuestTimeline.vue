<template>
  <div class="timeline">
    <div class="timeline-line" aria-hidden="true"></div>
    <div
      v-for="page in pages"
      :key="page.id"
      class="timeline-item"
      :class="`status-${page.status}`"
    >
      <div class="timeline-node">
        <span v-if="page.status === 'done'">✅</span>
        <span v-else-if="page.status === 'current'">⏱️</span>
        <span v-else>🔒</span>
      </div>
      <div class="timeline-content">
        <div class="timeline-title">
          <span>{{ page.title }}</span>
          <span v-if="page.status === 'current'" class="current-pill">CURRENT</span>
        </div>
        <p class="timeline-subtitle">{{ page.subtitle }}</p>
        <button
          v-if="page.status === 'current'"
          class="timer-link"
          type="button"
          @click="emit('openTimer')"
        >
          Open Timer →
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { QuestPage } from "../stores/quest";

defineProps<{ pages: QuestPage[] }>();

const emit = defineEmits<{ (event: "openTimer"): void }>();
</script>

<style scoped>
.timeline {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-left: 14px;
}

.timeline-line {
  position: absolute;
  top: 10px;
  bottom: 10px;
  left: 22px;
  width: 6px;
  background: rgba(16, 34, 22, 0.08);
  border-radius: 999px;
}

.timeline-item {
  display: grid;
  grid-template-columns: 48px 1fr;
  gap: 12px;
  align-items: start;
}

.timeline-node {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-size: 20px;
  border: 3px solid var(--color-ink);
  box-shadow: 4px 4px 0 rgba(16, 34, 22, 0.6);
  background: var(--color-surface);
  z-index: 1;
}

.timeline-content {
  padding: 10px 0;
}

.timeline-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 800;
}

.timeline-subtitle {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--color-muted);
}

.current-pill {
  font-size: 10px;
  font-weight: 800;
  background: var(--color-accent);
  padding: 4px 8px;
  border-radius: 999px;
}

.timer-link {
  margin-top: 8px;
  background: none;
  border: none;
  font-weight: 800;
  color: var(--color-ink);
  cursor: pointer;
}

.status-done .timeline-node {
  background: var(--color-primary);
}

.status-done .timeline-content {
  opacity: 0.6;
  text-decoration: line-through;
}

.status-current .timeline-node {
  background: #fff2c2;
}

.status-locked .timeline-node {
  background: #f0f0f0;
  border-color: rgba(16, 34, 22, 0.3);
  box-shadow: none;
}
</style>
