<template>
  <section class="insta-topbar">
    <div>
      <div class="insta-wordmark">Instagram</div>
      <div class="insta-lab-label">{{ svc.board.shell.pageTitle }}</div>
      <div class="insta-subtitle">{{ svc.board.shell.subtitle }}</div>
    </div>
    <div class="insta-top-actions">
      <button class="insta-icon-button" type="button" aria-label="새 글" @click="svc.tools.openComposer">＋</button>
      <button class="insta-icon-button" type="button" aria-label="연구 포인트">
        {{ svc.view.totalLikes }}
      </button>
    </div>
  </section>
</template>

<script setup lang="ts">
import { instaLabSvc } from "../../services/instaLabService";

const svc = instaLabSvc.getData();
</script>
