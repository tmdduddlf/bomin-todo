<template>
  <section class="panel premium-result">
    <header class="premium-header">
      <div>
        <span class="eyebrow">결과 요약</span>
        <h3>보험료 계산 결과</h3>
        <p class="panel-sub">기존 계산 흐름은 그대로 유지됩니다.</p>
      </div>
      <button class="btn ghost" type="button" @click="emit('open-sheet')">
        납입기간 선택
      </button>
    </header>

    <div class="result-grid">
      <div class="result-card">
        <span class="result-label">월 보험료</span>
        <strong class="result-value">{{ premium }}</strong>
        <span class="result-meta">계산된 결과 값</span>
      </div>
      <div class="result-card">
        <span class="result-label">납입기간</span>
        <strong class="result-value">{{ selectedLabel }}</strong>
        <span class="result-meta">원하는 기간을 선택하세요</span>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
// [PATCH:insurance-premium-period-sheet] result popup wrapper with period selection entry
const props = defineProps<{
  premium: string;
  selectedLabel: string;
}>();

const emit = defineEmits<{
  (event: "open-sheet"): void;
}>();
</script>
