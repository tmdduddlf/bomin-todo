<template>
  <div v-if="open" class="sheet-backdrop" @click.self="emit('close')">
    <div class="sheet">
      <div class="sheet-header">
        <strong>납입기간 선택</strong>
        <button class="btn ghost" @click="emit('close')">닫기</button>
      </div>

      <div v-if="state.status === 'loading'" class="muted">불러오는 중...</div>
      <div v-else-if="state.status === 'error'" class="alert error">
        <strong>불러오기 실패</strong>
        <div>{{ state.errorMessage }}</div>
        <div class="sheet-actions">
          <button class="btn primary" @click="emit('retry')">재시도</button>
          <button class="btn ghost" @click="emit('close')">닫기</button>
        </div>
      </div>
      <div v-else-if="state.status === 'empty'" class="empty">
        선택 가능한 항목이 없습니다.
        <div class="sheet-actions">
          <button class="btn ghost" @click="emit('close')">닫기</button>
        </div>
      </div>
      <ul v-else class="sheet-list">
        <li v-for="item in state.items" :key="item.value">
          <button class="sheet-item" @click="emit('select', item)">
            <span>{{ item.label }}</span>
          </button>
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
// [PATCH:insurance-premium-period-sheet] bottom sheet UI for payment period selection
export type PaymentPeriodItem = { label: string; value: string };
export type SheetState = {
  status: "loading" | "success" | "empty" | "error";
  items: PaymentPeriodItem[];
  errorMessage: string;
};

const props = defineProps<{
  open: boolean;
  state: SheetState;
}>();

const emit = defineEmits<{
  (event: "close"): void;
  (event: "retry"): void;
  (event: "select", item: PaymentPeriodItem): void;
}>();
</script>
