<script setup lang="ts">
import { onMounted } from 'vue'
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
    <section class="hero-panel" aria-labelledby="product-title">
      <div class="hero-copy">
        <p class="eyebrow">삼성생명 다이렉트 상품 Lab</p>
        <h1 id="product-title">삼성 팩 건강보험</h1>
        <p class="hero-text">필요한 것만 골라 담는 건강 종합팩. 운영 번들 흐름을 로컬 실험용으로 분리했습니다.</p>
      </div>
      <div class="hero-badge">
        <span>운영 API</span>
        <strong>/pd/pn/productCalc</strong>
        <a class="guide-link" href="/fcare-recommendation-guide.html" target="_blank">
          추천 로직 가이드
        </a>
        <a class="guide-link" href="/fcare-recommendation-porting.html" target="_blank">
          모바일 이식 노트
        </a>
        <a class="guide-link" href="/fcare-tab-info-custom-masterclass.html" target="_blank">
          tabInfoCustom 일타강의
        </a>
      </div>
    </section>

    <section class="content-grid">
      <article class="feature-board">
        <h2>상품 페이지 핵심 구간</h2>
        <div class="feature-list">
          <div>
            <span>01</span>
            <strong>생년월일/성별 입력</strong>
            <p>원본 `BirthInputModal` 역할을 단일 폼으로 분리했습니다.</p>
          </div>
          <div>
            <span>02</span>
            <strong>보험나이 기준 상품코드 결정</strong>
            <p>보험나이 41세 미만은 106, 이상은 109로 계산합니다.</p>
          </div>
          <div>
            <span>03</span>
            <strong>추천 설계 3건 API 계산</strong>
            <p>`저렴`, `보통`, `비쌈` 입력을 만들고 `productCalc`를 병렬 호출합니다.</p>
          </div>
        </div>
      </article>

      <form class="calculator-card" @submit.prevent="submit">
        <div class="form-head">
          <p>보험료 확인하기</p>
          <h2>{{ store.productName }}</h2>
        </div>

        <label class="field">
          <span>생년월일</span>
          <input
            :value="store.birth"
            inputmode="numeric"
            maxlength="8"
            placeholder="예) 19860101"
            @input="store.setBirth(($event.target as HTMLInputElement).value)"
          />
        </label>

        <fieldset class="gender-field">
          <legend>성별</legend>
          <label :class="{ selected: store.gender === '1' }">
            <input
              type="radio"
              name="gender"
              value="1"
              :checked="store.gender === '1'"
              @change="store.setGender('1')"
            />
            남
          </label>
          <label :class="{ selected: store.gender === '2' }">
            <input
              type="radio"
              name="gender"
              value="2"
              :checked="store.gender === '2'"
              @change="store.setGender('2')"
            />
            여
          </label>
        </fieldset>

        <div class="meta-line">
          <span>보험나이</span>
          <strong>{{ store.insuranceAge ?? '-' }}세</strong>
        </div>

        <p v-if="store.errorMessage" class="error-message">{{ store.errorMessage }}</p>

        <button class="primary-action" type="submit" :disabled="store.loading">
          {{ store.loading ? '추천안 계산 중' : '보험료 확인하기' }}
        </button>
      </form>
    </section>

    <FcareRecommendationModal
      :open="store.isRecoOpen"
      :plans="store.plans"
      @close="store.closeReco"
      @select="store.selectPlan"
    />

    <div v-if="store.loading" class="calc-loading" role="status" aria-live="polite">
      <div class="calc-loading-box">
        <p>운영 API로 추천 설계를 계산 중입니다</p>
        <strong>저렴 · 보통 · 비쌈</strong>
        <div class="loading-bar" aria-hidden="true">
          <span></span>
        </div>
      </div>
    </div>
  </main>
</template>
