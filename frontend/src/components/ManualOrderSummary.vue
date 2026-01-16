<template>
  <div class="summary">
    <div class="summary-item">
      <span>총투입금</span>
      <strong>{{ formatMoney(summary?.budget) }}</strong>
    </div>
    <div class="summary-item">
      <span>평단이하 매수 금액</span>
      <strong>{{ formatMoney(summary?.amountA) }}</strong>
    </div>
    <div class="summary-item">
      <span>체결 유도용 매수 금액</span>
      <strong>{{ formatMoney(summary?.amountB) }}</strong>
    </div>
  </div>
</template>

<script setup lang="ts">
const props = defineProps<{
  summary?: { budget?: number; amountA?: number; amountB?: number };
  formatMoney: (value?: number) => string;
}>();
</script>
