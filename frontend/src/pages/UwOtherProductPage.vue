<template>
  <section class="page uw-transfer-page">
    <header class="card neo-card">
      <div class="pill">OTHER PRODUCT CALC</div>
      <h1>{{ pageTitle }}</h1>
      <p class="small-text">{{ pageDescription }}</p>
      <div class="actions">
        <button class="button-ghost" type="button" @click="goUwSim">UW 랩으로</button>
        <button class="button-ghost" type="button" @click="goDashboard">대시보드</button>
      </div>
    </header>

    <section class="card neo-card" v-if="transfer.result">
      <h2>고객 안내</h2>
      <div class="alert" :class="transfer.result.reducedAmount > 0 ? 'warn' : ''">
        <strong>{{ transfer.result.reducedAmount > 0 ? '보험료 인하 안내' : '안내' }}</strong>
        <div>{{ transfer.result.customerGuideMessage }}</div>
      </div>

      <div class="premium-grid">
        <article class="premium-item">
          <span class="small-text">이전 보험료</span>
          <strong>{{ formatWon(transfer.result.beforePremium) }}</strong>
        </article>
        <article class="premium-item after">
          <span class="small-text">변경 후 보험료</span>
          <strong>{{ formatWon(transfer.result.afterPremium) }}</strong>
        </article>
        <article class="premium-item reduce">
          <span class="small-text">절감액</span>
          <strong>{{ formatWon(transfer.result.reducedAmount) }}</strong>
        </article>
      </div>

      <div class="detail-box">
        <div><strong>최소금액 조정 특약:</strong> {{ transfer.result.reducedTreatyCodes.join(', ') || '-' }}</div>
        <div><strong>제거된 특약:</strong> {{ transfer.result.removedTreatyCodes.join(', ') || '-' }}</div>
        <div><strong>최종 전산심사:</strong> {{ transfer.result.finalCode }} / {{ transfer.result.finalMessage }}</div>
        <div><strong>타상품코드:</strong> {{ transfer.result.nextProductCode }}</div>
        <div><strong>재기호출 횟수:</strong> {{ transfer.result.iterationCount }}</div>
      </div>

      <details>
        <summary>최초 전산심사 메시지 리스트</summary>
        <ul>
          <li v-for="(msg, idx) in transfer.result.firstMessages" :key="idx">{{ msg }}</li>
        </ul>
      </details>

      <details>
        <summary>전환 입력 데이터</summary>
        <pre>{{ JSON.stringify(transfer.result.transferredInput, null, 2) }}</pre>
      </details>

      <details>
        <summary>반복 처리 로그</summary>
        <pre>{{ JSON.stringify(transfer.result.iterations, null, 2) }}</pre>
      </details>
    </section>

    <section class="card neo-card" v-else>
      <div class="muted">전환 결과가 없습니다. UW 랩에서 먼저 실행해주세요.</div>
      <button class="button-primary" type="button" @click="goUwSim">UW 랩으로 이동</button>
    </section>
  </section>
</template>

<script setup lang="ts">
import { useRouter } from "vue-router";
import { computed } from "vue";
import { useUwTransferStore } from "../stores/uwTransfer";

const router = useRouter();
const transfer = useUwTransferStore();
const processName = computed(() => transfer.result?.processName || "타상품 전환");
const pageTitle = computed(() => `${processName.value} 계산기`);
const pageDescription = computed(
  () => `전산심사 메시지 기준 특약 정리 후 ${processName.value} 자동 계산 결과입니다.`,
);

const formatWon = (value: number) => `${value.toLocaleString("ko-KR")}원`;

const goUwSim = () => {
  router.push("/uw-sim");
};

const goDashboard = () => {
  router.push("/");
};
</script>

<style scoped>
.uw-transfer-page {
  padding-bottom: 80px;
}

h1 {
  margin: 0;
}

.actions {
  margin-top: 10px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.premium-grid {
  margin-top: 12px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.premium-item {
  border: 2px solid rgba(16, 34, 22, 0.2);
  border-radius: 12px;
  padding: 10px;
  background: #fff;
}

.premium-item.after {
  background: #e9fff0;
}

.premium-item.reduce {
  background: #fff7db;
}

.detail-box {
  margin-top: 12px;
  display: grid;
  gap: 6px;
  font-size: 14px;
}

pre {
  margin: 8px 0 0;
  padding: 10px;
  border-radius: 10px;
  background: #f6f8f6;
  border: 1px solid rgba(16, 34, 22, 0.2);
  overflow: auto;
}
</style>
