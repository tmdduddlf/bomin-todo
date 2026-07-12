<script setup lang="ts">
import { ref } from 'vue'
import _ from 'lodash'
import type { FcareRecommendation } from '../types/direct'

const props = defineProps<{
  open: boolean
  plans: FcareRecommendation[]
}>()

const emit = defineEmits<{
  back: []
  close: []
  select: [recommendation: FcareRecommendation]
}>()

const detailPlan = ref<FcareRecommendation | null>(null)
const showConfirm = ref(false)
const showCompare = ref(false)

function formatWon(value: number | null) {
  if (_.isNil(value)) return '계산 결과 없음'
  return `${value.toLocaleString('ko-KR')}원`
}

function formatAmount(value: number) {
  if (value >= 100000000) return `${value / 100000000}억원`
  if (value >= 10000) return `${value / 10000}만원`
  return `${value.toLocaleString('ko-KR')}원`
}

function isStrongPlan(plan: FcareRecommendation) {
  const name = plan.planName
  return name.includes('강화') || name.includes('든든') || name.includes('프리미엄')
}

function getPlanTone(plan: FcareRecommendation) {
  return isStrongPlan(plan) ? '든든형' : '실속형'
}

function getPlanCopy(plan: FcareRecommendation) {
  if (isStrongPlan(plan)) return ['핵심 진단 특약 집중 보장', '치료 특약 강화']
  return ['주요 진단비 보장', '합리적인 보험료']
}

function listBenefit(plan: FcareRecommendation | null) {
  if (_.isNil(plan)) return []

  const treatyList = _.get(plan, 'treatyList', [])
  const overviewList = _.get(plan, 'input.treatyOverviewDtoList', []) as Record<string, unknown>[]
  const list: Record<string, string>[] = []

  for (const treaty of treatyList) {
    let name = treaty.treatyCode

    for (const overview of overviewList) {
      const code = String(_.get(overview, 'trtyCd', ''))
      if (code !== treaty.treatyCode) continue

      name = String(_.get(overview, 'trtySimpNm', treaty.treatyCode))
      break
    }

    list.push({
      name,
      amount: formatAmount(treaty.joinAmount)
    })

    if (list.length === 6) break
  }

  return list
}

function openDetail(plan: FcareRecommendation) {
  detailPlan.value = plan
}

function closeDetail() {
  detailPlan.value = null
  showConfirm.value = false
}

function openConfirm() {
  showConfirm.value = true
}

function selectDetail() {
  const plan = detailPlan.value
  if (_.isNil(plan)) return

  emit('select', plan)
  closeDetail()
}

function selectDirect() {
  let plan = props.plans[0]

  for (const item of props.plans) {
    if (item.planNo === 2) {
      plan = item
      break
    }
  }

  if (_.isNil(plan)) return
  emit('select', plan)
}

function closeAll() {
  detailPlan.value = null
  showConfirm.value = false
  showCompare.value = false
  emit('close')
}
</script>

<template>
  <Teleport to="body">
    <div v-if="open" class="sheet-dim result-dim" role="presentation">
      <section class="choice-sheet result-sheet" role="dialog" aria-modal="true" aria-labelledby="recommend-title">
        <div class="sheet-handle" aria-hidden="true"></div>
        <header class="sheet-head result-head">
          <p class="ai-label"><span></span>AI 추천 설계안</p>
          <h2 id="recommend-title">고객님 상황에 맞게<br />두가지 제안드릴게요</h2>
          <button type="button" class="sheet-close" aria-label="닫기" @click="closeAll">×</button>
        </header>

        <div class="result-plan-list">
          <button
            v-for="item in plans"
            :key="item.planNo"
            type="button"
            class="result-plan-card"
            :class="`plan-${item.planNo}`"
            :disabled="item.results.length === 0"
            @click="openDetail(item)"
          >
            <span>추천 {{ item.planNo }}</span>
            <strong>{{ item.planName }}</strong>
            <ul>
              <li v-for="copy in getPlanCopy(item)" :key="copy">✓ {{ copy }}</li>
            </ul>
            <p>월 <b>{{ formatWon(item.premium) }}</b></p>
            <em v-if="item.planNo === 2">62% 고객님 선택</em>
          </button>
        </div>

        <button type="button" class="compare-button" @click="showCompare = true">
          추천 설계 비교해보기
        </button>

        <footer class="result-foot">
          <button type="button" @click="emit('back')">‹ 이전</button>
          <button type="button" @click="selectDirect">직접 설계할게요</button>
        </footer>
      </section>

      <section v-if="detailPlan" class="detail-modal" role="dialog" aria-modal="true">
        <button type="button" class="sheet-close" aria-label="상세설계 닫기" @click="closeDetail">×</button>

        <article class="detail-plan-card" :class="`plan-${detailPlan.planNo}`">
          <span>추천 {{ detailPlan.planNo }}</span>
          <strong>{{ detailPlan.planName }}</strong>
          <ul>
            <li v-for="copy in getPlanCopy(detailPlan)" :key="copy">✓ {{ copy }}</li>
          </ul>
          <p>월 <b>{{ formatWon(detailPlan.premium) }}</b></p>
        </article>

        <ol class="detail-points">
          <li><b>핵심 보장</b>은 더 든든하게</li>
          <li>선택하신 보험료 범위 안에서 <b>부담없이</b></li>
          <li>{{ getPlanTone(detailPlan) }} 기준으로 <b>쉽게 비교</b></li>
        </ol>

        <p class="plan-term">보험기간 100세, 납입기간 20년</p>
        <h3>주요 보장 안내</h3>
        <ul class="benefit-list">
          <li v-for="item in listBenefit(detailPlan)" :key="item.name">
            <span>• {{ item.name }}</span>
            <strong>{{ item.amount }}</strong>
          </li>
        </ul>

        <div class="detail-actions">
          <button type="button" @click="closeDetail">확인</button>
          <button type="button" @click="openConfirm">상세설계 확인하기</button>
        </div>
      </section>

      <div v-if="showConfirm" class="notice-overlay" role="dialog" aria-modal="true">
        <section>
          <strong>알려드려요</strong>
          <p>
            선택하신 보장조건으로<br />
            셀프로 설계할 수 있도록 연결해드릴게요.<br />
            자세한 보장내용을 확인해보세요.
          </p>
          <div>
            <button type="button" @click="showConfirm = false">취소</button>
            <button type="button" @click="selectDetail">셀프 설계하기</button>
          </div>
        </section>
      </div>

      <div v-if="showCompare" class="notice-overlay" role="dialog" aria-modal="true">
        <section>
          <strong>추천한 설계를 비교해보세요</strong>
          <p>두 설계의 보장 구성과 특징을<br />한눈에 확인할 수 있어요.</p>
          <button type="button" class="notice-confirm" @click="showCompare = false">확인</button>
        </section>
      </div>
    </div>
  </Teleport>
</template>
