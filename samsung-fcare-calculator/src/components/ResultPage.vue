<script setup lang="ts">
import { computed } from 'vue'
import _ from 'lodash'
import { useFcareStore } from '../stores/fcareStore'

const store = useFcareStore()

const planRows = computed(getPlanRows)
const activePlan = computed(getActivePlan)

function getPlanRows() {
  const rows = []

  for (const item of store.planTabList) {
    rows.push({
      code: item.code,
      name: item.packageName,
      premium: formatWon(item.premium),
      planSeq: item.planSeq
    })
  }

  return rows
}

function getActivePlan() {
  return _.get(store.planTabList, store.tabIndex)
}

function formatWon(value: unknown) {
  const numeric = Number(String(value ?? '').replace(/,/g, ''))
  if (!Number.isFinite(numeric) || numeric <= 0) return '-'
  return `${numeric.toLocaleString('ko-KR')}원`
}
</script>

<template>
  <main class="result-shell">
    <section class="result-hero">
      <button type="button" class="ghost-action" @click="store.resetToProduct">상품 페이지</button>
      <p>보험 계산 결과</p>
      <h1>
        {{ store.insuranceAge }}세
        {{ store.gender === '1' ? '남성' : '여성' }}
      </h1>
      <div class="premium-box">
        <span>{{ activePlan?.packageName ?? '대표' }} 월 보험료</span>
        <strong>{{ formatWon(store.mainPrice) }}</strong>
      </div>
    </section>

    <section class="result-grid">
      <article class="result-card">
        <h2>플랜 탭</h2>
        <div class="plan-tabs">
          <button
            v-for="tab in store.planTabList"
            :key="tab.code"
            type="button"
            :class="{ selected: store.tabIndex === tab.index }"
            @click="store.setActivePlanTab(tab.index)"
          >
            <span>{{ tab.packageName }}</span>
            <strong>{{ formatWon(tab.premium) }}</strong>
          </button>
        </div>

        <h2 class="sub-heading">플랜 요약</h2>
        <div class="plan-list">
          <div v-for="row in planRows" :key="row.code" class="plan-row">
            <span>{{ row.name }} · {{ row.planSeq }}</span>
            <strong>{{ row.premium }}</strong>
          </div>
        </div>
      </article>

      <article class="result-card debug-card">
        <h2>tabCustomInfo</h2>
        <pre>{{ JSON.stringify(store.tabCustomInfo, null, 2) }}</pre>
      </article>

      <article v-if="store.selectedPlan" class="result-card selected-card">
        <h2>선택 추천 설계</h2>
        <div class="selected-summary">
          <strong>{{ store.selectedPlan.label }}</strong>
          <span>특약 {{ store.selectedPlan.treatyCount }}개</span>
          <span>single 재계산 결과</span>
        </div>
      </article>

      <article class="result-card debug-card">
        <h2>운영 API 입력</h2>
        <pre>{{ JSON.stringify(store.calcInput, null, 2) }}</pre>
      </article>
    </section>
  </main>
</template>
