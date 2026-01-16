<template>
  <section class="panel entry">
    <h2>시작 화면</h2>
    <p class="panel-sub">원하는 기능을 선택하세요.</p>
    <div class="entry-actions">
      <button class="btn primary" @click="$emit('select', 'manual')">무한매수 보조</button>
      <button class="btn ghost" @click="$emit('select', 'todo')">투두</button>
    </div>
  </section>
</template>

<script setup lang="ts">
const emit = defineEmits<{
  (event: "select", value: "manual" | "todo"): void;
}>();
</script>
