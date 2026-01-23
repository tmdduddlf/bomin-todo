<template>
  <section class="panel entry">
    <h2>시작 화면</h2>
    <p class="panel-sub">원하는 기능을 선택하세요.</p>
    <div class="entry-grid">
      <button class="entry-card entry-manual" @click="$emit('select', 'manual')">
        <span class="entry-eyebrow">Orders</span>
        <strong>무한매수</strong>
        <span class="entry-desc">주문 입력 도우미</span>
      </button>
      <button class="entry-card entry-todo" @click="$emit('select', 'todo')">
        <span class="entry-eyebrow">Tasks</span>
        <strong>투두</strong>
        <span class="entry-desc">오늘 할 일</span>
      </button>
    </div>
  </section>
</template>

<script setup lang="ts">
// [PATCH:insurance-premium-period-sheet] entry selection for multi-service navigation
const emit = defineEmits<{
  (event: "select", value: "manual" | "todo"): void;
}>();
</script>
