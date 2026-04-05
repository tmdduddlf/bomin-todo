<template>
  <div class="app-shell">
    <div class="phone-shell" :class="{ 'is-wide': isWideShell }">
      <RouterView />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useRoute, RouterView } from "vue-router";

const route = useRoute();
const isWideShell = computed(function () {
  return route.meta.shell === "wide";
});
</script>

<style scoped>
.phone-shell.is-wide {
  max-width: 1240px;
  padding-left: 24px;
  padding-right: 24px;
}

@media (max-width: 720px) {
  .phone-shell.is-wide {
    max-width: 420px;
    padding-left: 18px;
    padding-right: 18px;
  }
}
</style>
