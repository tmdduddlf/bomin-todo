<template>
  <nav class="insta-bottom-bar" aria-label="인스타 연구실 탐색">
    <button
      v-for="item in store.board.nav"
      :key="item.key"
      class="insta-nav-button"
      :class="{ 'is-active': store.board.shell.activeTab === item.key }"
      type="button"
      :aria-label="item.label"
      @click="store.tools.selectTab(item.key)"
    >
      <span>{{ item.icon }}</span>
      <span>{{ item.label }}</span>
    </button>
  </nav>
</template>

<script setup lang="ts">
import { useInstaLabStore } from "../../stores/instaLab";

const store = useInstaLabStore();
</script>
