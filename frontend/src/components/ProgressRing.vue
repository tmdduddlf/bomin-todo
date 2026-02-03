<template>
  <div class="progress-ring" role="img" :aria-label="label">
    <svg class="progress-ring__svg" viewBox="0 0 120 120">
      <circle class="progress-ring__bg" cx="60" cy="60" :r="radius" />
      <circle
        class="progress-ring__fg"
        cx="60"
        cy="60"
        :r="radius"
        :stroke-dasharray="circumference"
        :stroke-dashoffset="offset"
      />
    </svg>
    <div class="progress-ring__content">
      <slot />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";

const props = defineProps<{ remainingSec: number; totalSec: number }>();

const radius = 46;
const circumference = 2 * Math.PI * radius;

const progress = computed(() => {
  if (props.totalSec <= 0) return 0;
  return Math.min(1, Math.max(0, props.remainingSec / props.totalSec));
});

const offset = computed(() => circumference * (1 - progress.value));

const label = computed(
  () => `Time remaining ${props.remainingSec} seconds out of ${props.totalSec}`
);
</script>

<style scoped>
.progress-ring {
  position: relative;
  width: 260px;
  height: 260px;
  display: grid;
  place-items: center;
}

.progress-ring__svg {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.progress-ring__bg {
  fill: none;
  stroke: rgba(16, 34, 22, 0.12);
  stroke-width: 12;
}

.progress-ring__fg {
  fill: none;
  stroke: var(--color-primary);
  stroke-linecap: round;
  stroke-width: 12;
  transition: stroke-dashoffset 0.3s ease;
  filter: drop-shadow(0 6px 12px rgba(31, 231, 107, 0.35));
}

.progress-ring__content {
  position: absolute;
  display: grid;
  place-items: center;
}
</style>
