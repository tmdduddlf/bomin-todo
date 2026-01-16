<template>
  <div class="manual-order-view">
    <ManualOrderForm
      :form="store.form"
      :ratio-sum="ratioSum"
      :errors="errors"
      :warnings="warnings"
      @update="onUpdate"
    />

    <section class="panel output">
      <h2>오늘 할 일</h2>
      <p class="panel-sub">주문명/가격/수량/주문유형/유효기간을 그대로 입력하세요.</p>

      <ManualOrderSummary :summary="derived" :format-money="formatMoney" />

      <div v-if="orders.length === 0" class="empty">
        입력값을 채우면 오늘의 주문 리스트가 생성됩니다.
      </div>
      <ManualOrderList
        v-else
        :orders="displayOrders"
        :format-money="formatMoney"
        :format-qty="formatQty"
      />

      <div class="checklist">
        <h3>체결 확인</h3>
        <ol>
          <li>영웅문S에 위 주문값을 그대로 입력합니다.</li>
          <li>체결/미체결 내역에서 주문값이 일치하는지 확인합니다.</li>
        </ol>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useManualOrderStore } from "../stores/manualOrder";
import ManualOrderForm from "./ManualOrderForm.vue";
import ManualOrderSummary from "./ManualOrderSummary.vue";
import ManualOrderList, { type DisplayOrder } from "./ManualOrderList.vue";

const store = useManualOrderStore();

const calculation = computed(() => store.calculation);
const errors = computed(() => calculation.value.errors);
const warnings = computed(() => calculation.value.warnings);
const orders = computed(() => calculation.value.orders);
const derived = computed(() => calculation.value.derived);

const ratioSum = computed(() => {
  const sum = Number(store.form.ratioA) + Number(store.form.ratioB);
  return Number.isFinite(sum) ? sum : 0;
});

const orderTypeLabel = (value: string) => (value === "LOC" ? "LOC" : "지정가");
const validityLabel = (value: string) => (value === "DAY" ? "당일" : value);

const displayOrders = computed<DisplayOrder[]>(() =>
  orders.value.map((order) => ({
    ...order,
    orderTypeLabel: orderTypeLabel(order.orderType),
    validityLabel: validityLabel(order.validity),
  }))
);

const onUpdate = (payload: { field: keyof typeof store.form; value: unknown }) => {
  store.updateField(payload.field, payload.value as never);
};

const formatMoney = (value?: number) =>
  value === undefined || Number.isNaN(value)
    ? "-"
    : value.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });

const formatQty = (value?: number) =>
  value === undefined || Number.isNaN(value)
    ? "-"
    : value.toLocaleString(undefined, { maximumFractionDigits: 4 });
</script>
