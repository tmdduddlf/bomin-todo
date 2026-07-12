<script setup lang="ts">
import { useFcareStore } from '../stores/fcareStore'
import type { FocusType, PayType } from '../types/direct'

const store = useFcareStore()

function selectPay(value: PayType) {
  store.setPayType(value)
  store.nextStep()
}

function selectFocus(value: FocusType) {
  store.setFocusType(value)
  void store.startReco()
}
</script>

<template>
  <Teleport to="body">
    <div
      v-if="store.isStepOpen || store.recoLoading"
      class="sheet-dim"
      role="presentation"
      @click.self="store.closeStep"
    >
      <section class="choice-sheet" role="dialog" aria-modal="true" aria-labelledby="step-title">
        <div class="sheet-handle" aria-hidden="true"></div>

        <div v-if="store.recoLoading" class="ai-loading" role="status" aria-live="polite">
          <p class="ai-label"><span></span>{{ store.profileText }}</p>
          <div class="ai-loader" aria-hidden="true"><span></span></div>
          <strong>이렇게 설계하고 있어요...</strong>
          <h2>추천은 심플하게 2개로</h2>
          <p>
            선택하신 보험료 범위 안에서<br />
            쉽게 비교하실 수 있도록<br />
            <b>두가지 설계안</b>으로 정리하고 있어요
          </p>
        </div>

        <template v-else>
          <header class="sheet-head">
            <p class="ai-label"><span></span>{{ store.profileText }}</p>
            <h2 id="step-title">
              <template v-if="store.stepNo === 1">
                매월 보험료는<br />얼마정도 생각하세요?
              </template>
              <template v-else>
                어떤 질환을 집중해서<br />대비해 볼까요?
              </template>
            </h2>
            <button type="button" class="sheet-close" aria-label="닫기" @click="store.closeStep">×</button>
          </header>

          <div v-if="store.stepNo === 1" class="choice-list">
            <button type="button" @click="selectPay('LOW')">
              <strong>10만원 이하</strong>
              <span>주요 보장위주로, 금액도 적당한 선에서 합리적으로 설계할 수 있어요.</span>
            </button>
            <button type="button" @click="selectPay('MID')">
              <strong>10~15만원</strong>
              <em>63% 고객님의 선택</em>
              <span>많이 찾는 보장과 함께, 전반적으로 균형잡힌 보장으로 설계할 수 있어요.</span>
            </button>
            <button type="button" @click="selectPay('HIGH')">
              <strong>15만원 이상</strong>
              <span>가장 핵심 보장은 더 강화하고, 일반 보장항목도 탄탄하게 설계할 수 있어요.</span>
            </button>
          </div>

          <div v-else class="choice-list focus-list">
            <button type="button" @click="selectFocus('CANCER')">
              <strong><b>암</b>에 대한 걱정이 제일 커요</strong>
              <span>암발생률 약45% (2025, 남, 국가통계포털)</span>
            </button>
            <button type="button" @click="selectFocus('BRAIN_HEART')">
              <strong><b>뇌,심장</b> 질환이 가장 걱정돼요</strong>
              <span>심근경색 약55% 증가 (2025, 질병관리청)</span>
            </button>
            <button type="button" @click="selectFocus('CARE')">
              <strong><b>치매</b>와 간병 부담이 걱정돼요</strong>
              <span>치매 진단·치료와 간병 부담을 함께 대비</span>
            </button>
            <button type="button" @click="selectFocus('BALANCED')">
              <strong>골고루 대비하고 싶어요</strong>
              <span>질병, 상해보험 가입집중 (2025, 보험연구원)</span>
            </button>
          </div>

          <button
            v-if="store.stepNo === 2"
            type="button"
            class="sheet-back"
            @click="store.prevStep"
          >
            ‹ 이전
          </button>
        </template>
      </section>
    </div>
  </Teleport>
</template>
