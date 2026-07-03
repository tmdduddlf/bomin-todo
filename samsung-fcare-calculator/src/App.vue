<script setup lang="ts">
import ProductPage from './components/ProductPage.vue'
import ResultPage from './components/ResultPage.vue'
import { useFcareStore } from './stores/fcareStore'

const store = useFcareStore()
</script>

<template>
  <ProductPage v-if="store.currentView === 'product'" />
  <ResultPage v-else />
</template>
