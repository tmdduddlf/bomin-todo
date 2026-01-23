<template>
  <section class="panel insurance-demo">
    <header class="insurance-header">
      <div>
        <span class="eyebrow">보험료 결과</span>
        <h2>납입기간 설정</h2>
        <p class="panel-sub">납입기간 선택과 추가를 한 화면에서 관리합니다.</p>
      </div>
      <button class="btn ghost" type="button" @click="openSheet">
        기간 목록 보기
      </button>
    </header>

    <div class="insurance-layout">
      <PremiumResultPopup
        :premium="premium"
        :selected-label="selectedLabel"
        @open-sheet="openSheet"
      />

      <PaymentPeriodForm
        :form="form"
        :errors="formErrors"
        :note="formNote"
        @update="updateForm"
        @submit="submitForm"
      />
    </div>

    <PaymentPeriodSheet
      :open="sheetOpen"
      :state="sheetState"
      :selected-value="selected?.value ?? ''"
      @close="closeSheet"
      @retry="retryLoad"
      @select="selectPeriod"
    />
  </section>
</template>

<script setup lang="ts">
import { storeToRefs } from "pinia";
import { watch } from "vue";
import PaymentPeriodSheet from "./PaymentPeriodSheet.vue";
import PaymentPeriodForm from "./PaymentPeriodForm.vue";
import PremiumResultPopup from "./PremiumResultPopup.vue";
import {
  type PaymentPeriodItem,
  useInsurancePremiumStore,
} from "../../stores/insurancePremium";

// [PATCH:insurance-premium-period-sheet] demo page for payment period selection flow
const store = useInsurancePremiumStore();
const {
  premium,
  selected,
  selectedLabel,
  sheetOpen,
  sheet: sheetState,
  form,
  formErrors,
  formNote,
} = storeToRefs(store);

const openSheet = () => {
  store.openSheet();
};

const closeSheet = () => {
  store.closeSheet();
};

const retryLoad = () => {
  void store.loadPeriods(true);
};

const selectPeriod = (item: PaymentPeriodItem) => {
  store.selectPeriod(item);
};

const updateForm = (field: "label" | "value", value: string) => {
  store.updateForm(field, value);
};

const submitForm = () => {
  store.addCustomPeriod();
};

watch(sheetOpen, (open) => {
  if (open) {
    void store.loadPeriods();
  }
});
</script>
