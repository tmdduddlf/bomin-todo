<script setup lang="ts">
import type { FcareRecommendation } from '../types/direct'

defineProps<{
  open: boolean
  plans: FcareRecommendation[]
}>()

const emit = defineEmits<{
  close: []
  select: [recommendation: FcareRecommendation]
}>()

function formatWon(value: number | null) {
  return value ? `${value.toLocaleString('ko-KR')}원` : '계산 결과 없음'
}
</script>

<template>
  <Teleport to="body">
    <div v-if="open" class="recommendation-dim" role="presentation" @click.self="emit('close')">
      <section class="recommendation-modal" role="dialog" aria-modal="true" aria-labelledby="recommend-title">
        <div class="recommend-head">
          <p>셀프 설계 추천</p>
          <h2 id="recommend-title">보험료별 추천 설계</h2>
          <button type="button" class="icon-close" aria-label="닫기" @click="emit('close')">×</button>
        </div>

        <div class="recommend-list">
          <button
            v-for="item in plans"
            :key="item.tier"
            type="button"
            class="recommend-card"
            :class="{ disabled: item.results.length === 0 }"
            :disabled="item.results.length === 0"
            @click="emit('select', item)"
          >
            <span class="recommend-label">{{ item.label }}</span>
            <strong>{{ formatWon(item.premium) }}</strong>
            <span>{{ item.summary }}</span>
            <small>
              {{ item.pricingMessage }} · {{ item.ageBand }} · 설계강도
              {{ Math.round(item.amountFactor * 100) }}
            </small>
          </button>
        </div>
      </section>
    </div>
  </Teleport>
</template>
