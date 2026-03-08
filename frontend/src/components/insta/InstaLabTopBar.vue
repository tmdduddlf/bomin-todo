<template>
  <section class="insta-topbar">
    <div>
      <div class="insta-wordmark">Instagram</div>
      <div class="insta-lab-label">{{ store.board.shell.pageTitle }}</div>
      <div class="insta-subtitle">{{ store.board.shell.subtitle }}</div>
    </div>
    <div class="insta-top-actions">
      <button class="insta-icon-button" type="button" aria-label="새 글" @click="store.tools.openComposer">＋</button>
      <button class="insta-icon-button" type="button" aria-label="연구 포인트">
        {{ store.view.totalLikes }}
      </button>
    </div>
  </section>
</template>

<script setup lang="ts">
import { useInstaLabStore } from "../../stores/instaLab";

const store = useInstaLabStore();
</script>
