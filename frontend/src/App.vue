<template>
  <div class="app">
    <header class="topbar">
      <div class="brand">
        <div class="brand-mark"></div>
        <div>
          <p class="brand-title">오늘 할 일</p>
          <p class="brand-sub">영웅문S 주문 입력을 헷갈리지 않게 정리합니다.</p>
        </div>
      </div>
      <div class="context-card">
        <span>기준</span>
        <strong>{{ basePriceLabel }}</strong>
      </div>
    </header>

    <main class="layout">
      <section class="panel inputs">
        <h2>입력</h2>
        <p class="panel-sub">영웅문에서 확인한 값을 입력하세요.</p>

        <div class="field-grid">
          <label class="field">
            <span>종목</span>
            <input v-model="form.symbol" placeholder="TQQQ" />
          </label>
          <label class="field">
            <span>평단</span>
            <input v-model.number="form.avgPrice" type="number" min="0" step="0.01" />
          </label>
          <label class="field">
            <span>기준가</span>
            <input v-model.number="form.basePrice" type="number" min="0" step="0.01" />
          </label>
          <label class="field">
            <span>기준가 선택</span>
            <select v-model="form.basePriceType">
              <option value="current">현재가</option>
              <option value="close">종가</option>
            </select>
          </label>
        </div>

        <div class="block">
          <div class="block-title">투입금 방식</div>
          <div class="radio-row">
            <label class="radio">
              <input type="radio" value="total" v-model="form.budgetMode" />
              <span>총투입금</span>
            </label>
            <label class="radio">
              <input type="radio" value="perBuy" v-model="form.budgetMode" />
              <span>1회차 매수금 × 분할횟수</span>
            </label>
          </div>
          <div class="field-grid">
            <label v-if="form.budgetMode === 'total'" class="field">
              <span>총투입금</span>
              <input v-model.number="form.totalAmount" type="number" min="0" step="0.01" />
            </label>
            <label v-else class="field">
              <span>1회차 매수금</span>
              <input v-model.number="form.perBuyAmount" type="number" min="0" step="0.01" />
            </label>
            <label v-if="form.budgetMode === 'perBuy'" class="field">
              <span>분할횟수</span>
              <input v-model.number="form.splitCount" type="number" min="1" step="1" />
            </label>
          </div>
        </div>

        <div class="field-grid">
          <label class="field">
            <span>매수 분할비율 A</span>
            <input v-model.number="form.ratioA" type="number" min="0" step="0.01" />
            <small>합계 1.0</small>
          </label>
          <label class="field">
            <span>매수 분할비율 B</span>
            <input v-model.number="form.ratioB" type="number" min="0" step="0.01" />
            <small>현재 합계 {{ ratioSum.toFixed(2) }}</small>
          </label>
        </div>

        <div class="field-grid">
          <label class="field">
            <span>하방%</span>
            <input v-model.number="form.downsidePct" type="number" min="0" step="0.01" />
            <small>0.10 = 10%</small>
          </label>
          <label class="field">
            <span>상단 가산율</span>
            <input v-model.number="form.addPct" type="number" min="0" step="0.01" />
            <small>0.10 = 10%</small>
          </label>
          <label class="field">
            <span>익절률</span>
            <input v-model.number="form.profitPct" type="number" min="0" step="0.01" />
            <small>0.10 = 10%</small>
          </label>
          <label class="field">
            <span>주문유형</span>
            <select v-model="form.orderType">
              <option value="LIMIT">지정가</option>
              <option value="LOC">LOC 표기</option>
            </select>
          </label>
        </div>

        <div class="field-grid">
          <label class="field">
            <span>유효기간</span>
            <select v-model="form.validity">
              <option value="DAY">당일</option>
            </select>
          </label>
          <label class="field">
            <span>수량 라운딩</span>
            <select v-model="form.rounding">
              <option value="floor">정수 내림</option>
              <option value="fractional">소수점 허용</option>
            </select>
          </label>
        </div>

        <div class="block">
          <div class="block-title">익절 매도 수량</div>
          <div class="radio-row">
            <label class="radio">
              <input type="radio" value="calculated" v-model="form.sellQtyMode" />
              <span>계산 수량 사용</span>
            </label>
            <label class="radio">
              <input type="radio" value="holding" v-model="form.sellQtyMode" />
              <span>보유수량 직접 입력</span>
            </label>
          </div>
          <div v-if="form.sellQtyMode === 'holding'" class="field-grid">
            <label class="field">
              <span>보유수량</span>
              <input v-model.number="form.holdingQty" type="number" min="0" step="1" />
            </label>
          </div>
        </div>

        <div class="alerts">
          <div v-if="errors.length" class="alert error">
            <strong>입력 오류</strong>
            <ul>
              <li v-for="error in errors" :key="error.code">{{ error.message }}</li>
            </ul>
          </div>
          <div v-if="warnings.length" class="alert warn">
            <strong>주의</strong>
            <ul>
              <li v-for="warning in warnings" :key="warning.message">{{ warning.message }}</li>
            </ul>
          </div>
        </div>
      </section>

      <section class="panel output">
        <h2>오늘 할 일</h2>
        <p class="panel-sub">주문명/가격/수량/주문유형/유효기간을 그대로 입력하세요.</p>

        <div class="summary">
          <div class="summary-item">
            <span>총투입금</span>
            <strong>{{ formatMoney(derived.budget) }}</strong>
          </div>
          <div class="summary-item">
            <span>평단이하 매수 금액</span>
            <strong>{{ formatMoney(derived.amountA) }}</strong>
          </div>
          <div class="summary-item">
            <span>체결 유도용 매수 금액</span>
            <strong>{{ formatMoney(derived.amountB) }}</strong>
          </div>
        </div>

        <div v-if="orders.length === 0" class="empty">
          입력값을 채우면 오늘의 주문 리스트가 생성됩니다.
        </div>
        <div v-else class="order-list">
          <article v-for="order in displayOrders" :key="order.id" class="order-card">
            <div class="order-head">
              <strong>{{ order.name }}</strong>
              <div class="tag-row">
                <span class="tag">{{ order.orderTypeLabel }}</span>
                <span class="tag ghost">{{ order.validityLabel }}</span>
              </div>
            </div>
            <div class="order-grid">
              <div>
                <span>가격</span>
                <strong>{{ formatMoney(order.price) }}</strong>
              </div>
              <div>
                <span>수량</span>
                <strong>{{ formatQty(order.qty) }}</strong>
              </div>
              <div>
                <span>금액</span>
                <strong>{{ formatMoney(order.amount) }}</strong>
              </div>
            </div>
          </article>
        </div>

        <div class="checklist">
          <h3>체결 확인</h3>
          <ol>
            <li>영웅문S에 위 주문값을 그대로 입력합니다.</li>
            <li>체결/미체결 내역에서 주문값이 일치하는지 확인합니다.</li>
          </ol>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive } from "vue";
import { calculateOrders } from "./orderCalculator.js";

const form = reactive({
  symbol: "TQQQ",
  avgPrice: 40,
  basePrice: 38,
  basePriceType: "current",
  budgetMode: "total",
  totalAmount: 1000,
  perBuyAmount: 100,
  splitCount: 10,
  ratioA: 0.5,
  ratioB: 0.5,
  downsidePct: 0,
  addPct: 0.1,
  profitPct: 0.1,
  orderType: "LIMIT",
  validity: "DAY",
  rounding: "floor",
  sellQtyMode: "calculated",
  holdingQty: 0,
});

const calculation = computed(() =>
  calculateOrders({
    symbol: form.symbol,
    avgPrice: form.avgPrice,
    basePrice: form.basePrice,
    basePriceType: form.basePriceType,
    totalAmount: form.budgetMode === "total" ? form.totalAmount : undefined,
    perBuyAmount: form.budgetMode === "perBuy" ? form.perBuyAmount : undefined,
    splitCount: form.budgetMode === "perBuy" ? form.splitCount : undefined,
    ratioA: form.ratioA,
    ratioB: form.ratioB,
    downsidePct: form.downsidePct,
    addPct: form.addPct,
    profitPct: form.profitPct,
    orderType: form.orderType,
    validity: form.validity,
    rounding: form.rounding,
    sellQtyMode: form.sellQtyMode,
    holdingQty: form.sellQtyMode === "holding" ? form.holdingQty : undefined,
  })
);

const errors = computed(() => calculation.value.errors);
const warnings = computed(() => calculation.value.warnings);
const orders = computed(() => calculation.value.orders);
const derived = computed(() => calculation.value.derived);

const ratioSum = computed(() => {
  const sum = Number(form.ratioA) + Number(form.ratioB);
  return Number.isFinite(sum) ? sum : 0;
});

const basePriceLabel = computed(() =>
  form.basePriceType === "current" ? "현재가 기준" : "종가 기준"
);

const orderTypeLabel = (value: string) => (value === "LOC" ? "LOC" : "지정가");
const validityLabel = (value: string) => (value === "DAY" ? "당일" : value);

const displayOrders = computed(() =>
  orders.value.map((order) => ({
    ...order,
    orderTypeLabel: orderTypeLabel(order.orderType),
    validityLabel: validityLabel(order.validity),
  }))
);

const formatMoney = (value?: number) =>
  value === undefined || Number.isNaN(value)
    ? "-"
    : value.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });

const formatQty = (value?: number) =>
  value === undefined || Number.isNaN(value)
    ? "-"
    : value.toLocaleString(undefined, { maximumFractionDigits: 4 });
</script>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@400;600;700&family=IBM+Plex+Mono:wght@400;600&display=swap");

:global(:root) {
  --ink: #1e1e24;
  --muted: #5f6b7a;
  --accent: #ff6b3d;
  --accent-dark: #1f2937;
  --panel: rgba(255, 255, 255, 0.92);
  --shadow: 0 20px 45px rgba(15, 23, 42, 0.12);
}

:global(body) {
  margin: 0;
  font-family: "Space Grotesk", "IBM Plex Mono", sans-serif;
  color: var(--ink);
  background: radial-gradient(circle at top, #fff1e1 0%, #f2f5ff 55%, #eaf4f0 100%);
}

.app {
  min-height: 100vh;
  padding: 32px 48px 80px;
  position: relative;
  overflow: hidden;
}

.app::before {
  content: "";
  position: absolute;
  inset: -40px;
  background: radial-gradient(circle at 20% 20%, rgba(255, 118, 76, 0.12), transparent 45%),
    radial-gradient(circle at 80% 0%, rgba(91, 192, 190, 0.12), transparent 45%),
    radial-gradient(circle at 90% 90%, rgba(250, 204, 21, 0.12), transparent 40%);
  z-index: -1;
}

.app::after {
  content: "";
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(30, 30, 36, 0.08) 1px, transparent 1px);
  background-size: 120px 120px;
  opacity: 0.3;
  z-index: -2;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 32px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand-mark {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: conic-gradient(from 200deg, #ff6b3d, #fcd34d, #86efac, #60a5fa, #ff6b3d);
  box-shadow: 0 18px 30px rgba(31, 41, 55, 0.18);
}

.brand-title {
  margin: 0;
  font-weight: 700;
  font-size: 22px;
}

.brand-sub {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--muted);
}

.context-card {
  display: inline-flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 16px;
  background: var(--panel);
  border-radius: 14px;
  box-shadow: var(--shadow);
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

.context-card strong {
  font-size: 13px;
  text-transform: none;
  letter-spacing: 0;
}

.layout {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(0, 0.9fr);
  gap: 24px;
}

.panel {
  background: var(--panel);
  border-radius: 20px;
  padding: 24px;
  box-shadow: var(--shadow);
  animation: floatIn 0.6s ease both;
}

.panel:nth-child(2) {
  animation-delay: 0.08s;
}

.panel h2 {
  margin: 0 0 8px;
  font-size: 20px;
}

.panel-sub {
  margin: 0 0 18px;
  color: var(--muted);
  font-size: 14px;
}

.field-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: #475569;
}

.field input,
.field select {
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid #e2e8f0;
  font-size: 14px;
  font-family: "IBM Plex Mono", monospace;
  background: #fff;
}

.field small {
  color: #94a3b8;
  font-size: 11px;
}

.block {
  margin-top: 18px;
  padding: 16px;
  border-radius: 14px;
  background: rgba(248, 250, 252, 0.9);
  border: 1px solid rgba(148, 163, 184, 0.2);
}

.block-title {
  font-weight: 600;
  margin-bottom: 10px;
  font-size: 13px;
}

.radio-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 12px;
}

.radio {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #334155;
}

.alerts {
  margin-top: 16px;
  display: grid;
  gap: 10px;
}

.alert {
  padding: 12px 14px;
  border-radius: 12px;
  font-size: 13px;
  display: grid;
  gap: 6px;
}

.alert ul {
  margin: 0;
  padding-left: 18px;
}

.alert.error {
  background: rgba(254, 226, 226, 0.9);
  color: #b91c1c;
}

.alert.warn {
  background: rgba(254, 249, 195, 0.9);
  color: #92400e;
}

.summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.summary-item {
  background: #f8fafc;
  border-radius: 12px;
  padding: 12px;
  display: grid;
  gap: 6px;
}

.summary-item span {
  font-size: 12px;
  color: var(--muted);
}

.summary-item strong {
  font-size: 16px;
}

.order-list {
  display: grid;
  gap: 14px;
}

.order-card {
  background: #fff;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 12px 30px rgba(15, 23, 42, 0.08);
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.tag-row {
  display: inline-flex;
  gap: 6px;
}

.tag {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 11px;
  background: rgba(15, 23, 42, 0.08);
  text-transform: uppercase;
}

.tag.ghost {
  background: rgba(15, 23, 42, 0.04);
}

.order-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-top: 12px;
  font-size: 13px;
}

.order-grid span {
  color: var(--muted);
  font-size: 12px;
}

.empty {
  padding: 16px;
  border-radius: 12px;
  background: rgba(148, 163, 184, 0.12);
  color: #64748b;
  font-size: 13px;
}

.checklist {
  margin-top: 20px;
  padding: 16px;
  border-radius: 14px;
  background: rgba(15, 23, 42, 0.05);
}

.checklist h3 {
  margin: 0 0 8px;
  font-size: 14px;
}

.checklist ol {
  margin: 0;
  padding-left: 18px;
  color: #475569;
  font-size: 13px;
}

@keyframes floatIn {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 960px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .summary {
    grid-template-columns: 1fr;
  }

  .order-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .app {
    padding: 24px 18px 60px;
  }

  .topbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .field-grid {
    grid-template-columns: 1fr;
  }
}
</style>
