<script setup lang="ts">
import { onMounted } from 'vue'
import FcareStepModal from './FcareStepModal.vue'
import FcareRecommendationModal from './FcareRecommendationModal.vue'
import { useFcareStore } from '../stores/fcareStore'

const store = useFcareStore()

onMounted(initPage)

function initPage() {
  if (!store.product) {
    void store.initialize()
  }
}

function submit() {
  void store.calculate()
}
</script>

<template>
  <main class="product-shell">
    <div class="mobile-product">
      <header class="product-header" aria-label="상품 상세 헤더">
        <div class="status-line">
          <span>SKT 3:50</span>
          <span>5G ▮▮ <b>83</b></span>
        </div>
        <div class="nav-line">
          <button type="button" class="back-icon" aria-label="이전 화면">‹</button>
          <strong>삼성 팩 건강보험</strong>
          <button type="button" class="consult-button">상담</button>
        </div>
      </header>

      <section class="product-scroll" aria-label="팩건강보험 상품 상세페이지">
        <img src="/fcare-product-body.png" alt="삼성 팩 건강보험 상품 상세 본문" />
      </section>

      <form class="quote-cta" aria-label="보험료 확인 입력 영역" @submit.prevent="submit">
        <p class="discount-copy">
          <img src="/fcare-discount-icon.png" alt="" />
          오프라인 상품 대비 <strong>저렴한 보험료</strong>로 가입해 보세요!
        </p>

        <div class="quick-input-row">
          <label class="birth-line">
            <span class="sr-only">생년월일</span>
            <input
              :value="store.birth"
              inputmode="numeric"
              maxlength="8"
              aria-label="생년월일 8자리"
              placeholder="생년월일 입력"
              @input="store.setBirth(($event.target as HTMLInputElement).value)"
            />
          </label>

          <div class="gender-buttons" role="group" aria-label="성별 선택">
            <button
              type="button"
              :class="{ selected: store.gender === '1' }"
              @click="store.setGender('1')"
            >
              남
            </button>
            <button
              type="button"
              :class="{ selected: store.gender === '2' }"
              @click="store.setGender('2')"
            >
              여
            </button>
          </div>
        </div>

        <p v-if="store.errorMessage" class="error-message">{{ store.errorMessage }}</p>

        <div class="quote-actions">
          <button type="button" class="ask-button">부담없이 물어보기</button>
          <button type="submit" class="quote-button" :disabled="store.loading">
            보험료 확인하기
          </button>
        </div>

        <p class="withdraw-copy">가입 후 30일까지 청약 철회 할 수 있어요</p>
      </form>
    </div>

    <FcareStepModal />

    <FcareRecommendationModal
      :open="store.isRecoOpen"
      :plans="store.plans"
      @back="store.backToFocus"
      @close="store.closeReco"
      @select="store.selectPlan"
    />
  </main>
</template>
