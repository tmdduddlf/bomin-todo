<template>
  <section class="page uw-page">
    <header class="topbar card neo-card">
      <div>
        <div class="pill">UW SIM LAB</div>
        <h1>전산심사 E2E 테스트</h1>
        <p class="small-text">정상 5건 + 예외 5건 목데이터로 프론트→백엔드 루프를 검증합니다.</p>
      </div>
      <div class="top-actions">
        <button class="button-ghost" type="button" @click="goDashboard">대시보드</button>
        <button class="button-ghost" type="button" @click="reloadCases">케이스 새로고침</button>
      </div>
    </header>

    <section class="card neo-card control-card">
      <div class="control-line">
        <button class="button-primary run-all" type="button" :disabled="running" @click="runAll">
          {{ running ? "실행 중..." : "전체 10건 실행" }}
        </button>
        <button class="button-ghost transfer-btn" type="button" :disabled="running" @click="runTransfer">
          타상품페이지 전환 테스트
        </button>
        <button class="button-ghost transfer-btn" type="button" :disabled="running" @click="runBurden">
          부담보 프로세스 테스트
        </button>
      </div>
      <div class="summary-grid" v-if="summary">
        <article class="summary-item">
          <span class="label">TOTAL</span>
          <strong>{{ summary.totalCount }}</strong>
        </article>
        <article class="summary-item pass">
          <span class="label">PASS</span>
          <strong>{{ summary.passCount }}</strong>
        </article>
        <article class="summary-item fail">
          <span class="label">FAIL</span>
          <strong>{{ summary.failCount }}</strong>
        </article>
        <article class="summary-item">
          <span class="label">NORMAL/EX</span>
          <strong>{{ summary.normalCount }} / {{ summary.exceptionCount }}</strong>
        </article>
      </div>
      <div v-if="errorMessage" class="alert error">
        <strong>실행 오류</strong>
        <div>{{ errorMessage }}</div>
      </div>
    </section>

    <section class="card neo-card case-card">
      <div class="list-header">
        <h2>테스트 케이스</h2>
        <span class="small-text">{{ cases.length }}건</span>
      </div>

      <div v-if="loadingCases" class="muted">케이스를 불러오는 중...</div>
      <div v-else-if="cases.length === 0" class="empty">표시할 케이스가 없습니다.</div>
      <div v-else class="case-list">
        <article class="case-item" v-for="testCase in cases" :key="testCase.caseId">
          <div class="case-head">
            <div>
              <div class="case-title">{{ testCase.caseId }} · {{ testCase.title }}</div>
              <div class="small-text">{{ testCase.caseType }} · 예상코드: {{ testCase.expectedFinalCode }}</div>
            </div>
            <button class="button-ghost" type="button" :disabled="running" @click="runCase(testCase.caseId)">
              단건 실행
            </button>
          </div>
          <p class="case-desc">{{ testCase.description }}</p>
          <div class="small-text">예상결과: {{ testCase.expectedOutcome }}</div>
        </article>
      </div>
    </section>

    <section class="card neo-card result-card" v-if="results.length > 0">
      <div class="list-header">
        <h2>실행 결과</h2>
        <span class="small-text">최근 {{ results.length }}건</span>
      </div>
      <div class="result-list">
        <article class="result-item" v-for="result in results" :key="result.caseId + '-' + result.iterationCount">
          <div class="result-top">
            <div>
              <strong>{{ result.caseId }} · {{ result.title }}</strong>
              <div class="small-text">Expected {{ result.expectedFinalCode }} / Actual {{ result.finalCode }}</div>
            </div>
            <span class="badge" :class="result.passed ? 'pass' : 'fail'">{{ result.passed ? 'PASS' : 'FAIL' }}</span>
          </div>
          <div class="small-text">종료사유: {{ result.terminalReason }} · 반복: {{ result.iterationCount }}회</div>
          <details>
            <summary>Iteration 로그 보기</summary>
            <ul class="iteration-list">
              <li v-for="iter in result.iterations" :key="result.caseId + '-d' + iter.step">
                #{{ iter.step }} {{ iter.responseCode }} / action={{ iter.actionApplied }} / treaties={{ iter.treatySnapshot.join(',') || '-' }} / cov={{ iter.coverageSnapshot }}
              </li>
            </ul>
          </details>
        </article>
      </div>
    </section>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { useUwTransferStore } from "../stores/uwTransfer";

type UwInput = {
  contractId: string;
  age: number;
  coverageAmount: number;
  treatyCodes: string[];
};

type UwData = {
  riskGrade: string;
  diseaseHistoryCode: string;
  underwritingStage: string;
};

type UwSimulationCase = {
  caseId: string;
  caseType: string;
  title: string;
  description: string;
  expectedFinalCode: string;
  expectedOutcome: string;
  uwInput: UwInput;
  uwData: UwData;
};

type UwIterationLog = {
  step: number;
  responseCode: string;
  responseMessage: string;
  actionApplied: string;
  treatySnapshot: string[];
  coverageSnapshot: number;
};

type UwRunResult = {
  caseId: string;
  caseType: string;
  title: string;
  expectedFinalCode: string;
  finalCode: string;
  finalMessage: string;
  terminalReason: string;
  passed: boolean;
  iterationCount: number;
  iterations: UwIterationLog[];
};

type UwRunAllResponse = {
  totalCount: number;
  passCount: number;
  failCount: number;
  normalCount: number;
  exceptionCount: number;
  results: UwRunResult[];
};

type UwRunAllRequest = {
  cases: UwSimulationCase[];
};

const router = useRouter();
const transferStore = useUwTransferStore();

const cases = ref<UwSimulationCase[]>([]);
const results = ref<UwRunResult[]>([]);
const summary = ref<UwRunAllResponse | null>(null);
const loadingCases = ref(false);
const running = ref(false);
const errorMessage = ref("");

const MOCK_CASES: UwSimulationCase[] = [
  {
    caseId: "N001",
    caseType: "NORMAL",
    title: "고위험 A특약 자동추가",
    description: "HIGH 등급이면 A 특약을 자동으로 추가한다.",
    expectedFinalCode: "UW_APPROVED",
    expectedOutcome: "A 특약이 추가되고 승인",
    uwInput: { contractId: "C-N001", age: 35, coverageAmount: 150000, treatyCodes: ["TREATY_BASE"] },
    uwData: { riskGrade: "HIGH", diseaseHistoryCode: "NONE", underwritingStage: "REVIEW" },
  },
  {
    caseId: "N002",
    caseType: "NORMAL",
    title: "저위험 B특약 자동제거",
    description: "LOW 등급이면 B 특약을 제거한다.",
    expectedFinalCode: "UW_APPROVED",
    expectedOutcome: "B 특약이 제거되고 승인",
    uwInput: { contractId: "C-N002", age: 31, coverageAmount: 120000, treatyCodes: ["TREATY_BASE", "TREATY_B"] },
    uwData: { riskGrade: "LOW", diseaseHistoryCode: "NONE", underwritingStage: "REVIEW" },
  },
  {
    caseId: "N003",
    caseType: "NORMAL",
    title: "가입금액 자동조정",
    description: "20만 초과 가입금액이면 20만으로 조정한다.",
    expectedFinalCode: "UW_APPROVED",
    expectedOutcome: "가입금액 조정 후 승인",
    uwInput: { contractId: "C-N003", age: 44, coverageAmount: 350000, treatyCodes: ["TREATY_BASE"] },
    uwData: { riskGrade: "MEDIUM", diseaseHistoryCode: "NONE", underwritingStage: "REVIEW" },
  },
  {
    caseId: "N004",
    caseType: "NORMAL",
    title: "기본 특약 자동추가",
    description: "INITIAL 단계면 기본 특약을 추가한다.",
    expectedFinalCode: "UW_APPROVED",
    expectedOutcome: "기본 특약 추가 후 승인",
    uwInput: { contractId: "C-N004", age: 27, coverageAmount: 100000, treatyCodes: ["TREATY_A"] },
    uwData: { riskGrade: "LOW", diseaseHistoryCode: "NONE", underwritingStage: "INITIAL" },
  },
  {
    caseId: "N005",
    caseType: "NORMAL",
    title: "중증 이력 암특약 제거",
    description: "CRITICAL이면 암 특약을 제거한다.",
    expectedFinalCode: "UW_APPROVED",
    expectedOutcome: "암 특약 제거 후 승인",
    uwInput: { contractId: "C-N005", age: 48, coverageAmount: 150000, treatyCodes: ["TREATY_BASE", "TREATY_CANCER"] },
    uwData: { riskGrade: "MEDIUM", diseaseHistoryCode: "CRITICAL", underwritingStage: "REVIEW" },
  },
  {
    caseId: "E001",
    caseType: "EXCEPTION",
    title: "나이 오류",
    description: "나이 0은 즉시 오류",
    expectedFinalCode: "ERR_INVALID_AGE",
    expectedOutcome: "입력 검증 오류",
    uwInput: { contractId: "C-E001", age: 0, coverageAmount: 120000, treatyCodes: ["TREATY_BASE"] },
    uwData: { riskGrade: "MEDIUM", diseaseHistoryCode: "NONE", underwritingStage: "REVIEW" },
  },
  {
    caseId: "E002",
    caseType: "EXCEPTION",
    title: "가입금액 오류",
    description: "가입금액 0은 즉시 오류",
    expectedFinalCode: "ERR_INVALID_COVERAGE",
    expectedOutcome: "입력 검증 오류",
    uwInput: { contractId: "C-E002", age: 39, coverageAmount: 0, treatyCodes: ["TREATY_BASE"] },
    uwData: { riskGrade: "MEDIUM", diseaseHistoryCode: "NONE", underwritingStage: "REVIEW" },
  },
  {
    caseId: "E003",
    caseType: "EXCEPTION",
    title: "심사단계 누락",
    description: "심사단계가 비어 있으면 오류",
    expectedFinalCode: "ERR_STAGE_REQUIRED",
    expectedOutcome: "입력 검증 오류",
    uwInput: { contractId: "C-E003", age: 41, coverageAmount: 130000, treatyCodes: ["TREATY_BASE"] },
    uwData: { riskGrade: "MEDIUM", diseaseHistoryCode: "NONE", underwritingStage: "" },
  },
  {
    caseId: "E004",
    caseType: "EXCEPTION",
    title: "재호출 제한(다단계 보정)",
    description: "보정이 2단계 이상 필요하면 재호출 제한 종료",
    expectedFinalCode: "REINVOKE_LIMIT",
    expectedOutcome: "재호출 1회 제한으로 중단",
    uwInput: { contractId: "C-E004", age: 36, coverageAmount: 320000, treatyCodes: [] },
    uwData: { riskGrade: "HIGH", diseaseHistoryCode: "NONE", underwritingStage: "INITIAL" },
  },
  {
    caseId: "E005",
    caseType: "EXCEPTION",
    title: "재호출 제한(연속 조정)",
    description: "특약 제거 후 금액 조정이 또 필요하면 제한 종료",
    expectedFinalCode: "REINVOKE_LIMIT",
    expectedOutcome: "재호출 1회 제한으로 중단",
    uwInput: { contractId: "C-E005", age: 33, coverageAmount: 300000, treatyCodes: ["TREATY_B"] },
    uwData: { riskGrade: "LOW", diseaseHistoryCode: "NONE", underwritingStage: "REVIEW" },
  },
];

const loadCases = async () => {
  loadingCases.value = true;
  cases.value = MOCK_CASES;
  loadingCases.value = false;
};

const runAll = async () => {
  running.value = true;
  errorMessage.value = "";
  try {
    const requestBody: UwRunAllRequest = { cases: cases.value };
    const res = await fetch("/api/uw-sim/run-all", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(requestBody),
    });
    if (!res.ok) {
      throw new Error("전체 실행 실패");
    }
    const payload = (await res.json()) as UwRunAllResponse;
    summary.value = payload;
    results.value = payload.results;
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : "알 수 없는 오류";
  } finally {
    running.value = false;
  }
};

const runCase = async (caseId: string) => {
  running.value = true;
  errorMessage.value = "";
  try {
    const testCase = cases.value.find((item) => item.caseId === caseId);
    if (!testCase) {
      throw new Error("케이스를 찾을 수 없습니다.");
    }
    const res = await fetch("/api/uw-sim/run-case", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(testCase),
    });
    if (!res.ok) {
      throw new Error("단건 실행 실패");
    }
    const payload = (await res.json()) as UwRunResult;
    results.value = [payload].concat(results.value.filter((item) => item.caseId !== caseId));
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : "알 수 없는 오류";
  } finally {
    running.value = false;
  }
};

const runTransfer = async () => {
  running.value = true;
  errorMessage.value = "";
  try {
    await transferStore.runTransfer({
      scenarioId: "TRANSFER_SCENARIO_001",
      processName: "타상품 전환",
      uwInput: {
        contractId: "T-PROD-001",
        age: 38,
        coverageAmount: 240000,
        treatyCodes: ["TREATY_BASE", "TREATY_B", "TREATY_CANCER"],
        treatyDesigns: [
          { treatyCode: "TREATY_BASE", joinAmount: 10000000, minJoinAmount: 10000000 },
          { treatyCode: "TREATY_B", joinAmount: 50000000, minJoinAmount: 10000000 },
          { treatyCode: "TREATY_CANCER", joinAmount: 50000000, minJoinAmount: 10000000 },
        ],
      },
      uwData: {
        riskGrade: "MEDIUM",
        diseaseHistoryCode: "TRANSFER",
        underwritingStage: "REVIEW",
      },
    });
    router.push("/uw-other-product");
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : "알 수 없는 오류";
  } finally {
    running.value = false;
  }
};

const runBurden = async () => {
  running.value = true;
  errorMessage.value = "";
  try {
    await transferStore.runBurden({
      scenarioId: "BURDEN_SCENARIO_001",
      processName: "부담보",
      uwInput: {
        contractId: "B-PROD-001",
        age: 38,
        coverageAmount: 240000,
        treatyCodes: ["TREATY_BASE", "TREATY_B", "TREATY_CANCER"],
        treatyDesigns: [
          { treatyCode: "TREATY_BASE", joinAmount: 10000000, minJoinAmount: 10000000 },
          { treatyCode: "TREATY_B", joinAmount: 50000000, minJoinAmount: 10000000 },
          { treatyCode: "TREATY_CANCER", joinAmount: 50000000, minJoinAmount: 10000000 },
        ],
      },
      uwData: {
        riskGrade: "MEDIUM",
        diseaseHistoryCode: "BURDEN",
        underwritingStage: "REVIEW",
      },
    });
    router.push("/uw-other-product");
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : "알 수 없는 오류";
  } finally {
    running.value = false;
  }
};

const reloadCases = () => {
  void loadCases();
};

const goDashboard = () => {
  router.push("/");
};

onMounted(() => {
  void loadCases();
});
</script>

<style scoped>
.uw-page {
  padding-bottom: 80px;
}

.topbar {
  display: grid;
  gap: 10px;
}

.topbar h1 {
  margin: 0;
  font-size: 24px;
}

.top-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.control-card {
  display: grid;
  gap: 12px;
}

.run-all {
  font-size: 16px;
}

.control-line {
  display: grid;
  gap: 8px;
}

.transfer-btn {
  width: 100%;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.summary-item {
  border: 2px solid rgba(16, 34, 22, 0.18);
  border-radius: 14px;
  padding: 10px;
  background: #fff;
}

.summary-item.pass {
  background: #eafff1;
}

.summary-item.fail {
  background: #fff0f0;
}

.summary-item .label {
  display: block;
  font-size: 11px;
  color: var(--color-muted);
}

.case-list,
.result-list {
  display: grid;
  gap: 12px;
  margin-top: 10px;
}

.case-item,
.result-item {
  border: 2px solid rgba(16, 34, 22, 0.15);
  border-radius: 14px;
  padding: 12px;
  background: #fff;
}

.case-head,
.result-top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
}

.case-title {
  font-weight: 800;
}

.case-desc {
  margin: 8px 0;
}

.badge {
  border: 2px solid var(--color-ink);
  border-radius: 999px;
  padding: 4px 10px;
  font-weight: 800;
  font-size: 12px;
}

.badge.pass {
  background: #1fe76b;
}

.badge.fail {
  background: #ffbdbd;
}

.iteration-list {
  margin: 8px 0 0;
  padding-left: 16px;
  display: grid;
  gap: 4px;
  font-size: 12px;
}

.empty {
  margin-top: 12px;
  font-weight: 700;
  color: var(--color-muted);
}
</style>
