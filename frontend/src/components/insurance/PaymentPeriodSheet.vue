<template>
  <teleport to="body">
    <div
      v-if="open"
      class="sheet-backdrop premium-sheet-backdrop"
      @click.self="emit('close')"
    >
      <div class="sheet premium-sheet" role="dialog" aria-modal="true">
        <div class="sheet-header">
          <div>
            <strong class="sheet-title">납입기간 선택</strong>
            <div class="sheet-sub">원하는 기간을 선택하세요.</div>
          </div>
          <button class="btn ghost" type="button" @click="emit('close')">닫기</button>
        </div>

        <div class="sheet-body">
          <div v-if="state.status === 'loading' || state.status === 'idle'" class="muted">
            불러오는 중...
          </div>
          <div v-else-if="state.status === 'error'" class="alert error">
            <strong>불러오기 실패</strong>
            <div>{{ state.errorMessage }}</div>
            <div class="sheet-actions">
              <button class="btn primary" type="button" @click="emit('retry')">
                재시도
              </button>
              <button class="btn ghost" type="button" @click="emit('close')">닫기</button>
            </div>
          </div>
          <div
            v-else-if="
              state.status === 'empty' ||
              (state.status === 'success' && state.items.length === 0)
            "
            class="empty"
          >
            선택 가능한 항목이 없습니다.
            <div class="sheet-actions">
              <button class="btn ghost" type="button" @click="emit('close')">닫기</button>
            </div>
          </div>
          <ul v-else class="sheet-list">
            <li v-for="item in state.items" :key="item.value">
              <button
                class="sheet-item"
                :class="{ active: item.value === selectedValue }"
                type="button"
                @click="emit('select', item)"
              >
                <span class="sheet-item-label">{{ item.label }}</span>
                <span class="sheet-item-meta">{{ item.value }}년</span>
              </button>
            </li>
          </ul>
        </div>
      </div>
    </div>
  </teleport>
</template>

<script setup lang="ts">
// [PATCH:insurance-premium-period-sheet] bottom sheet UI for payment period selection
import type { PaymentPeriodItem, SheetState } from "../../stores/insurancePremium";

const props = defineProps<{
  open: boolean;
  state: SheetState;
  selectedValue: string;
}>();

const emit = defineEmits<{
  (event: "close"): void;
  (event: "retry"): void;
  (event: "select", item: PaymentPeriodItem): void;
}>();
</script>
