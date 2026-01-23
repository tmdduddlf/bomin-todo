<template>
  <section class="panel insurance-demo">
    <h2>보험료 결과 팝업 데모</h2>
    <p class="panel-sub">납입기간 선택(bottom sheet) + mock API</p>

    <PremiumResultPopup
      :premium="premium"
      :selected-label="selectedLabel"
      @open-sheet="openSheet"
    />

    <PaymentPeriodSheet
      :open="sheetOpen"
      :state="sheetState"
      @close="closeSheet"
      @retry="loadPeriods"
      @select="selectPeriod"
    />
  </section>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { API_BASE } from "../../api";
import PaymentPeriodSheet, {
  type PaymentPeriodItem,
  type SheetState,
} from "./PaymentPeriodSheet.vue";
import PremiumResultPopup from "./PremiumResultPopup.vue";

// [PATCH:insurance-premium-period-sheet] demo page for payment period selection flow
const premium = "₩120,000";
const selectedLabel = ref("선택 없음");
const sheetOpen = ref(false);

const sheetState = reactive<SheetState>({
  status: "loading",
  items: [],
  errorMessage: "",
});

const openSheet = () => {
  sheetOpen.value = true;
  void loadPeriods();
};

const closeSheet = () => {
  sheetOpen.value = false;
};

const loadPeriods = async () => {
  sheetState.status = "loading";
  sheetState.items = [];
  sheetState.errorMessage = "";

  try {
    // [PATCH:insurance-premium-period-sheet] safe fetch with fallback
    const res = await fetch(`${API_BASE}/api/mock/payment-periods`);
    if (!res.ok) {
      throw new Error("mock API 응답 오류");
    }
    const data = (await res.json()) as PaymentPeriodItem[];
    if (!Array.isArray(data) || data.length === 0) {
      sheetState.status = "empty";
      return;
    }

    const normalized = data
      .map((item) => ({
        label: String(item.label ?? ""),
        value: String(item.value ?? ""),
      }))
      .filter((item) => item.label && item.value);

    if (normalized.length === 0) {
      sheetState.status = "empty";
      return;
    }

    sheetState.items = normalized;
    sheetState.status = "success";
  } catch (error) {
    sheetState.status = "error";
    sheetState.errorMessage =
      error instanceof Error ? error.message : "알 수 없는 오류";
  }
};

const selectPeriod = (item: PaymentPeriodItem) => {
  selectedLabel.value = item.label;
  closeSheet();
};
</script>
