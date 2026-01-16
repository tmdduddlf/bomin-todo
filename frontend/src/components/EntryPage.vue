<template>
  <section class="panel entry">
    <h2>시작 화면</h2>
    <p class="panel-sub">원하는 기능을 선택하세요.</p>
    <div class="entry-grid">
      <button class="entry-card entry-manual" @click="$emit('select', 'manual')">
        <span class="entry-eyebrow">Manual</span>
        <strong>무한매수 보조</strong>
        <span class="entry-desc">평단/가산율 기반 주문을 즉시 생성</span>
      </button>
      <button class="entry-card entry-todo" @click="$emit('select', 'todo')">
        <span class="entry-eyebrow">Todo</span>
        <strong>투두</strong>
        <span class="entry-desc">날짜별 체크리스트를 집중 관리</span>
      </button>
    </div>
  </section>
</template>

<script setup lang="ts">
const emit = defineEmits<{
  (event: "select", value: "manual" | "todo"): void;
}>();
</script>
