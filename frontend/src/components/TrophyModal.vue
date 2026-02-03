<template>
  <div v-if="visible" class="modal-backdrop" role="dialog" aria-modal="true">
    <div class="modal-card">
      <div class="modal-header">
        <h3>Trophy Room</h3>
        <button class="icon-button" type="button" @click="emit('close')">✕</button>
      </div>
      <div class="modal-body">
        <div v-if="badges.length === 0" class="empty">No badges yet. Keep going!</div>
        <ul v-else class="badge-list">
          <li v-for="badge in badges" :key="badge.id" class="badge-item">
            <span class="badge-icon">🏅</span>
            <div>
              <div class="badge-name">{{ badge.name }}</div>
              <div class="small-text" v-if="badge.isNew">NEW</div>
            </div>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { Badge } from "../stores/quest";

defineProps<{ visible: boolean; badges: Badge[] }>();

const emit = defineEmits<{ (event: "close"): void }>();
</script>

<style scoped>
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(10, 20, 10, 0.45);
  display: grid;
  place-items: center;
  z-index: 50;
}

.modal-card {
  width: min(90vw, 360px);
  background: var(--color-surface);
  border-radius: 24px;
  padding: 20px;
  border: 3px solid var(--color-ink);
  box-shadow: var(--shadow-neo);
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.modal-body {
  display: grid;
  gap: 12px;
}

.badge-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 10px;
}

.badge-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 16px;
  border: 2px solid rgba(16, 34, 22, 0.12);
}

.badge-icon {
  font-size: 20px;
}

.badge-name {
  font-weight: 800;
}

.empty {
  font-weight: 700;
  color: var(--color-muted);
}
</style>
