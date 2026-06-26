<template>
  <section class="page sandbox-page">
    <header class="sandbox-head">
      <div>
        <p class="eyebrow">SANDBOX</p>
        <h1>운명공동체 특약 변경</h1>
      </div>
      <button class="run-button" type="button" @click="runScenario">시나리오 실행</button>
    </header>

    <main class="sandbox-grid">
      <section class="sandbox-panel">
        <h2>현재 특약</h2>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>특약명</th>
              <th>상태</th>
              <th>가입금액</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="treaty in treatyList" :key="_.get(treaty, 'treatyId', '')">
              <td>{{ _.get(treaty, "treatyId", "") }}</td>
              <td>{{ _.get(treaty, "treatyName", "") }}</td>
              <td>{{ _.get(treaty, "enabled", false) ? "활성" : "비활성" }}</td>
              <td>{{ Number(_.get(treaty, "joinAmount", 0)).toLocaleString() }}</td>
            </tr>
          </tbody>
        </table>
      </section>

      <section class="sandbox-panel">
        <h2>변경 요청</h2>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>변경상태</th>
              <th>변경금액</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="change in userChangedTreatyList" :key="_.get(change, 'treatyId', '')">
              <td>{{ _.get(change, "treatyId", "") }}</td>
              <td>{{ _.get(change, "enabled", false) ? "활성" : "비활성" }}</td>
              <td>{{ Number(_.get(change, "joinAmount", 0)).toLocaleString() }}</td>
            </tr>
          </tbody>
        </table>
      </section>
    </main>

    <section class="sandbox-log">
      <h2>처리 로그</h2>
      <p v-for="log in logList" :key="log">{{ log }}</p>
    </section>

    <div v-if="modal.visible" class="modal-dim">
      <section class="modal-box" role="dialog" aria-modal="true">
        <h2>{{ _.get(modal, "title", "") }}</h2>
        <p>{{ _.get(modal, "message", "") }}</p>
        <div class="modal-actions">
          <button type="button" class="cancel-button" @click="closeModal(false)">취소</button>
          <button type="button" class="ok-button" @click="closeModal(true)">확인</button>
        </div>
      </section>
    </div>
  </section>
</template>

<script setup lang="ts">
import _ from "lodash";
import { ref } from "vue";
import {
  changeTreaty,
  findTreatyById,
  loadMandaTreatySandboxSeed,
} from "../services/mandaTreatySandboxService";

const mandaTreatyMap = ref<any>({});
const treatyList = ref<any[]>([]);
const userChangedTreatyList = ref<any[]>([]);
const logList = ref<any[]>([]);
const modal = ref<any>({
  visible: false,
  title: "",
  message: "",
  resolveFn: null,
});

// 서버의 하드코딩 샌드박스 데이터를 화면 상태로 넣는다.
async function loadSeed() {
  const seed = await loadMandaTreatySandboxSeed();

  mandaTreatyMap.value = _.get(seed, "mandaTreatyMap", {});
  treatyList.value = _.get(seed, "treatyList", []);
  userChangedTreatyList.value = _.get(seed, "userChangedTreatyList", []);
  logList.value = ["서버 샌드박스 데이터를 불러왔습니다."];
}

// userChangedTreatyList를 순환하며 운명공동체 특약까지 함께 변경한다.
async function runScenario() {
  const prevTreatyList = _.cloneDeep(treatyList.value);

  logList.value = ["시나리오를 시작합니다."];

  for (let i = 0; i < userChangedTreatyList.value.length; i += 1) {
    const userChange = _.get(userChangedTreatyList.value, i, {});
    const treatyId = Number(_.get(userChange, "treatyId", 0));
    const mandaTreatyIdList = _.get(mandaTreatyMap.value, String(treatyId), []);
    const ok = await openMandaConfirm(userChange, mandaTreatyIdList);

    if (!ok) {
      treatyList.value = prevTreatyList;
      logList.value.push(`특약 ${treatyId} 변경을 취소해서 선택 전 상태로 복귀했습니다.`);
      return;
    }

    applyUserChange(userChange, mandaTreatyIdList);
  }

  logList.value.push("모든 변경을 완료했습니다.");
}

// 모달 확인 후 현재 특약과 운명공동체 특약을 같은 값으로 바꾼다.
function applyUserChange(userChange: any, mandaTreatyIdList: any[]) {
  const treatyId = Number(_.get(userChange, "treatyId", 0));
  const enabled = _.get(userChange, "enabled", false);
  const joinAmount = Number(_.get(userChange, "joinAmount", 0));

  changeTreaty(treatyList.value, treatyId, enabled, joinAmount);
  logList.value.push(`특약 ${treatyId} 값을 ${enabled ? "활성" : "비활성"} / ${joinAmount} 으로 변경했습니다.`);

  for (const mandaTreatyId of mandaTreatyIdList) {
    changeTreaty(treatyList.value, Number(mandaTreatyId), enabled, joinAmount);
    logList.value.push(`운명공동체 특약 ${mandaTreatyId} 도 같은 값으로 변경했습니다.`);
  }
}

// 운명공동체 안내 모달을 Promise로 열어 await 흐름을 만든다.
function openMandaConfirm(userChange: any, mandaTreatyIdList: any[]) {
  const treatyId = Number(_.get(userChange, "treatyId", 0));
  const treaty = findTreatyById(treatyList.value, treatyId);
  const treatyName = String(_.get(treaty, "treatyName", ""));
  const enabledText = _.get(userChange, "enabled", false) ? "활성" : "비활성";
  const amountText = Number(_.get(userChange, "joinAmount", 0)).toLocaleString();
  const mandaText = makeTreatyNameText(mandaTreatyIdList);

  modal.value.visible = true;
  modal.value.title = `특약 ${treatyId} ${treatyName} 변경`;
  modal.value.message = `확인 시 ${enabledText} / ${amountText} 으로 변경되고, 운명공동체 ${mandaText} 도 함께 움직입니다.`;

  return new Promise(function (resolve) {
    modal.value.resolveFn = resolve;
  });
}

// 모달 확인/취소 값을 기다리던 Promise에 전달한다.
function closeModal(ok: any) {
  const resolveFn = _.get(modal.value, "resolveFn", null);

  modal.value.visible = false;
  modal.value.resolveFn = null;

  if (resolveFn) {
    resolveFn(ok);
  }
}

// 운명공동체 특약명을 사람이 읽기 좋은 문장으로 만든다.
function makeTreatyNameText(treatyIdList: any[]) {
  const nameList = [];

  for (const treatyId of treatyIdList) {
    const treaty = findTreatyById(treatyList.value, Number(treatyId));
    nameList.push(`${treatyId} ${_.get(treaty, "treatyName", "")}`);
  }

  if (_.isEmpty(nameList)) {
    return "없음";
  }

  return nameList.join(", ");
}

loadSeed();
</script>

<style scoped>
.sandbox-page {
  display: grid;
  gap: 18px;
  width: 100%;
  padding-bottom: 80px;
}

.sandbox-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
  padding: 22px;
  border: 3px solid #102216;
  border-radius: 8px;
  background: #fff7df;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.18);
}

.eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.12em;
}

.sandbox-head h1,
.sandbox-panel h2,
.sandbox-log h2,
.modal-box h2 {
  margin: 0;
}

.run-button,
.ok-button,
.cancel-button {
  min-height: 42px;
  padding: 0 14px;
  border: 3px solid #102216;
  border-radius: 8px;
  font-weight: 900;
  cursor: pointer;
}

.run-button,
.ok-button {
  background: #1fe76b;
  color: #102216;
}

.cancel-button {
  background: #ffffff;
  color: #102216;
}

.sandbox-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.sandbox-panel,
.sandbox-log {
  display: grid;
  gap: 14px;
  padding: 18px;
  border: 3px solid #102216;
  border-radius: 8px;
  background: #ffffff;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  padding: 10px;
  border-bottom: 2px solid #d9e2dc;
  text-align: left;
  font-size: 14px;
}

.sandbox-log p {
  margin: 0;
  color: #3d4f44;
}

.modal-dim {
  position: fixed;
  inset: 0;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(16, 34, 22, 0.42);
}

.modal-box {
  display: grid;
  gap: 16px;
  max-width: 440px;
  padding: 20px;
  border: 3px solid #102216;
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.22);
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 760px) {
  .sandbox-head,
  .sandbox-grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .sandbox-head {
    display: grid;
  }
}
</style>
