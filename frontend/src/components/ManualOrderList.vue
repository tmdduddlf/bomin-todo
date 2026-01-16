<template>
  <div class="order-list">
    <article v-for="order in orders" :key="order.id" class="order-card">
      <div class="order-head">
        <strong>{{ order.name }}</strong>
        <div class="tag-row">
          <span class="tag">{{ order.orderTypeLabel }}</span>
          <span class="tag ghost">{{ order.validityLabel }}</span>
        </div>
      </div>
      <div class="order-grid">
        <div>
          <span>가격</span>
          <strong>{{ formatMoney(order.price) }}</strong>
        </div>
        <div>
          <span>수량</span>
          <strong>{{ formatQty(order.qty) }}</strong>
        </div>
        <div>
          <span>금액</span>
          <strong>{{ formatMoney(order.amount) }}</strong>
        </div>
      </div>
    </article>
  </div>
</template>

<script setup lang="ts">
export type DisplayOrder = {
  id: string;
  name: string;
  price: number;
  qty: number;
  amount: number;
  orderTypeLabel: string;
  validityLabel: string;
};

const props = defineProps<{
  orders: DisplayOrder[];
  formatMoney: (value?: number) => string;
  formatQty: (value?: number) => string;
}>();
</script>
