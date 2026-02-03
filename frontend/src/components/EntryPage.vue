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
      <button class="entry-card entry-admin" @click="$emit('select', 'admin')">
        <span class="entry-eyebrow">Sentences</span>
        <strong>문장 실천 관리</strong>
        <span class="entry-desc">문장 입력 · 달력 기록 · 3컷 이미지</span>
      </button>
      <button class="entry-card entry-llm" @click="$emit('select', 'llm')">
        <span class="entry-eyebrow">LLM</span>
        <strong>Continue 프록시</strong>
        <span class="entry-desc">스트리밍 데모</span>
      </button>
      <button class="entry-card entry-llm" @click="$emit('select', 'groq')">
        <span class="entry-eyebrow">LLM</span>
        <strong>Groq SSE</strong>
        <span class="entry-desc">Groq 스트리밍 테스트</span>
      </button>
      <button class="entry-card entry-gallery" @click="$emit('select', 'gallery')">
        <span class="entry-eyebrow">Gallery</span>
        <strong>메탈카드봇 전시관</strong>
        <span class="entry-desc">카드봇 캐릭터 큐레이션</span>
      </button>
      <button class="entry-card entry-upload" @click="$emit('select', 'uploads')">
        <span class="entry-eyebrow">Uploads</span>
        <strong>이미지 업로드</strong>
        <span class="entry-desc">Downloads/temp 경로 저장</span>
      </button>
    </div>
  </section>
</template>

<script setup lang="ts">
// [PATCH:insurance-premium-period-sheet] entry selection for multi-service navigation
const emit = defineEmits<{
  (
    event: "select",
    value: "manual" | "todo" | "admin" | "llm" | "groq" | "gallery" | "uploads"
  ): void;
}>();
</script>
