<template>
  <section class="panel premium-result">
    <h2>보험료 계산 결과</h2>
    <p class="panel-sub">계산 결과 팝업 (기존 로직 대체 없음)</p>

    <div class="result-grid">
      <div>
        <span>월 보험료</span>
        <strong>{{ premium }}</strong>
      </div>
      <div>
        <span>납입기간</span>
        <strong>{{ selectedLabel }}</strong>
      </div>
    </div>

    <button class="btn primary" @click="emit('open-sheet')">납입기간 선택</button>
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
