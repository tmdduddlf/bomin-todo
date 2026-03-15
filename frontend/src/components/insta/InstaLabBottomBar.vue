<template>
  <nav class="insta-bottom-bar" aria-label="인스타 연구실 탐색">
    <button
      v-for="item in svc.board.nav"
      :key="item.key"
      class="insta-nav-button"
      :class="{ 'is-active': svc.board.shell.activeTab === item.key }"
      type="button"
      :aria-label="item.label"
      @click="svc.tools.selectTab(item.key)"
    >
      <span>{{ item.icon }}</span>
      <span>{{ item.label }}</span>
    </button>
  </nav>
</template>

<script setup lang="ts">
import { instaLabSvc } from "../../services/instaLabService";

const svc = instaLabSvc.getData();
</script>
