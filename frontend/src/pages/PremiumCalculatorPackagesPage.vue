<template>
  <section class="page premium-packages-page">
    <header class="premium-shell-header">
      <div>
        <div class="eyebrow">CC / SF PREMIUM</div>
        <h1>보험료 계산 결과</h1>
        <p>추천 패키지는 CC, 직접 수정 결과는 SF로 분리해서 관리합니다.</p>
      </div>
      <button class="button-ghost" type="button" @click="goDashboard">대시보드</button>
    </header>

    <section v-if="svc.board.ui.errorMessage" class="premium-alert">
      <strong>안내</strong>
      <span>{{ svc.board.ui.errorMessage }}</span>
    </section>

    <section v-if="svc.board.ui.loading" class="premium-loading">
      보험료와 특약 구성을 불러오는 중입니다.
    </section>

    <template v-else>
      <section class="premium-hero">
        <div class="premium-hero-copy">
          <span class="premium-hero-label">{{ _.get(svc.board.current.tabCustomInfo, "summary.planName", "보험료 계산") }}</span>
          <strong class="premium-hero-amount">
            {{ Number(_.get(svc.board.current.tabCustomInfo, "summary.monthlyPremium", 0)).toLocaleString("ko-KR") }}원
          </strong>
          <span class="premium-hero-sub">
            총 가입금액 {{ Number(_.get(svc.board.current.tabCustomInfo, "summary.totalJoinAmount", 0)).toLocaleString("ko-KR") }}만원
          </span>
        </div>
        <div class="premium-hero-aside">
          <span>할인 반영 {{ Number(_.get(svc.board.current.tabCustomInfo, "summary.discountedPremium", 0)).toLocaleString("ko-KR") }}원</span>
          <span>{{ _.get(svc.board.current.tabCustomInfo, "summary.assistText", "") }}</span>
        </div>
      </section>

      <section class="package-tabs">
        <button
          type="button"
          class="package-tab"
          :class="{ 'is-active': svc.board.ui.activeTab === 'cc' }"
          @click="svc.tools.selectPackageTab('cc')"
        >
          추천 패키지탭
        </button>
        <button
          type="button"
          class="package-tab"
          :class="{ 'is-active': svc.board.ui.activeTab === 'sf' }"
          @click="svc.tools.selectPackageTab('sf')"
        >
          셀프 패키지탭
        </button>
      </section>

      <section v-if="svc.view.isCcTab" class="cc-card-grid">
        <button
          v-for="ccCard in svc.view.packageCards"
          :key="ccCard.ccIndex"
          type="button"
          class="cc-card"
          :class="{ 'is-selected': svc.board.ui.selectedCcIndex === ccCard.ccIndex }"
          @click="svc.tools.selectCcPlan(ccCard.ccIndex)"
        >
          <span class="cc-card-badge">{{ ccCard.badge }}</span>
          <strong class="cc-card-code">{{ ccCard.badge }}</strong>
          <span class="cc-card-name">{{ ccCard.planName }}</span>
          <span class="cc-card-premium">{{ ccCard.monthlyPremium.toLocaleString("ko-KR") }}원</span>
          <span class="cc-card-amount">{{ ccCard.totalJoinAmount.toLocaleString("ko-KR") }}만원</span>
        </button>
      </section>

      <PremiumCcsfTreatySectionList :tab-custom-info="svc.board.current.tabCustomInfo" />

      <section class="premium-footer-note">
        <strong>현재 상태</strong>
        <span>
          {{ svc.board.ui.activeTab === "cc" ? "CC 추천 패키지를 보고 있습니다." : "SF 직접 수정 결과를 보고 있습니다." }}
        </span>
      </section>
    </template>
  </section>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import _ from "lodash";
import PremiumCcsfTreatySectionList from "../components/insurance/PremiumCcsfTreatySectionList.vue";
import { premiumCcsfSvc } from "../services/premiumCcsfService";

const router = useRouter();
const route = useRoute();
const svc = premiumCcsfSvc.getData();

onMounted(() => {
  void svc.tools.boot(route.query);
});

const goDashboard = () => {
  router.push("/");
};
</script>

<style scoped>
.premium-packages-page {
  padding-bottom: 80px;
  display: grid;
  gap: 18px;
}

.premium-shell-header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  padding: 22px;
  border-radius: 32px;
  background:
    radial-gradient(circle at top left, rgba(255, 214, 125, 0.7), transparent 35%),
    linear-gradient(135deg, #fff9e5, #ffffff 58%, #e4f0df);
  border: 3px solid #102216;
  box-shadow: 10px 10px 0 rgba(16, 34, 22, 0.18);
}

.premium-shell-header h1 {
  margin: 4px 0 8px;
  font-size: 34px;
  line-height: 1;
}

.premium-shell-header p {
  margin: 0;
  max-width: 520px;
  color: var(--color-muted);
}

.eyebrow {
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.14em;
}

.premium-alert,
.premium-loading,
.premium-footer-note {
  padding: 18px 20px;
  border-radius: 24px;
  border: 3px solid #102216;
  background: #fff;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.12);
  display: grid;
  gap: 6px;
}

.premium-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(240px, 0.9fr);
  gap: 16px;
  padding: 22px;
  border-radius: 32px;
  border: 3px solid #102216;
  background: linear-gradient(135deg, #102216, #1f4029);
  color: #fffef6;
  box-shadow: 10px 10px 0 rgba(16, 34, 22, 0.22);
}

.premium-hero-copy {
  display: grid;
  gap: 8px;
}

.premium-hero-label {
  font-size: 13px;
  font-weight: 800;
  color: #f5ddb4;
}

.premium-hero-amount {
  font-size: 40px;
  line-height: 1;
}

.premium-hero-sub,
.premium-hero-aside span {
  font-size: 13px;
  color: #ece6d6;
}

.premium-hero-aside {
  display: grid;
  gap: 10px;
  align-content: end;
  padding: 18px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.08);
}

.package-tabs {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.package-tab {
  border: 3px solid #102216;
  border-radius: 20px;
  padding: 14px 18px;
  background: #fff;
  font-size: 16px;
  font-weight: 900;
  cursor: pointer;
  transition: transform 0.15s ease;
}

.package-tab.is-active {
  background: #102216;
  color: #fffef6;
}

.package-tab:hover {
  transform: translateY(-1px);
}

.cc-card-grid {
  display: grid;
  grid-auto-flow: column;
  grid-auto-columns: minmax(128px, 148px);
  gap: 12px;
  overflow-x: auto;
  padding: 4px 2px 10px;
  scroll-snap-type: x proximity;
  -webkit-overflow-scrolling: touch;
}

.cc-card-grid::-webkit-scrollbar {
  height: 8px;
}

.cc-card-grid::-webkit-scrollbar-thumb {
  background: rgba(16, 34, 22, 0.28);
  border-radius: 999px;
}

.cc-card {
  display: grid;
  grid-template-rows: auto 1fr auto auto;
  gap: 6px;
  min-height: 148px;
  aspect-ratio: 1 / 1;
  padding: 16px 14px;
  text-align: left;
  border: 3px solid #102216;
  border-radius: 26px;
  background: #fffef6;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.14);
  cursor: pointer;
  scroll-snap-align: start;
}

.cc-card.is-selected {
  background: linear-gradient(135deg, #ffefb8, #ffffff);
  transform: translate(-2px, -2px);
}

.cc-card-badge {
  font-size: 10px;
  font-weight: 900;
  letter-spacing: 0.08em;
  color: var(--color-muted);
}

.cc-card-code {
  font-size: 28px;
  line-height: 1;
}

.cc-card-name {
  font-size: 12px;
  color: var(--color-muted);
  align-self: end;
}

.cc-card-premium {
  font-size: 14px;
  font-weight: 900;
}

.cc-card-amount {
  font-size: 11px;
  color: var(--color-muted);
}

@media (max-width: 900px) {
  .premium-shell-header,
  .premium-hero {
    grid-template-columns: 1fr;
  }
}
</style>
