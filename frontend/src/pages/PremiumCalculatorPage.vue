<template>
    <section class="page premium-calc-page">
        <header class="card neo-card topbar">
            <div>
                <div class="pill">PREMIUM CALCULATOR</div>
                <h1>보험료 계산기</h1>
                <p class="small-text">마운트 시 자동 계산되고, 가입금액 변경 시 즉시 재계산됩니다.</p>
            </div>
            <div class="top-actions">
                <button class="button-ghost" type="button" @click="대시보드이동">대시보드</button>
                <button class="button-ghost" type="button" :disabled="계산중 || 불러오는중" @click="보험료계산호출">다시 계산</button>
            </div>
        </header>

        <section class="card neo-card" v-if="오류메시지">
            <div class="alert error">
                <strong>오류</strong>
                <div>{{ 오류메시지 }}</div>
            </div>
        </section>

        <section class="card neo-card" v-if="불러오는중">
            <div class="muted">보험료 계산 중...</div>
        </section>

        <section v-else class="group-list">
            <article class="card neo-card group-card" v-for="그룹 in 그룹별보장목록" :key="그룹.groupName">
                <div class="group-head">
                    <div>
                        <div class="group-title">{{ 그룹.groupName }}</div>
                        <div class="group-hint">아래 특약별로 가입금액을 변경할 수 있어요.</div>
                    </div>
                    <span class="group-count">{{ 그룹.items.length }}개 특약</span>
                </div>

                <ul class="treaty-list">
                    <li
                        class="treaty-row"
                        v-for="항목 in 그룹.items"
                        :key="항목.cd"
                        :class="{ blocked: 직접선택불가여부(항목) }"
                    >
                        <div class="treaty-left">
                            <strong>{{ 항목.coverageName }}</strong>
                            <div class="small-text">
                                {{ 항목.treatyName }}
                                <span v-if="항목.parentCd" class="parent-rule">(부모: {{ 항목.parentCd }})</span>
                            </div>
                        </div>
                        <button class="amount-button" type="button" :data-cd="항목.cd" @click.stop="가입금액버튼클릭">
                            <span class="amount-value">{{ 선택금액조회(항목.cd) }} 만원</span>
                            <span class="amount-change">변경</span>
                        </button>
                    </li>
                </ul>
            </article>
        </section>

        <section class="card neo-card result-card" v-if="계산완료">
            <div class="list-header">
                <h2>보험료 계산 결과</h2>
            </div>
            <div class="summary-grid">
                <article class="summary-item">
                    <span class="label">총 가입금액</span>
                    <strong>{{ 계산결과.총가입금액.toLocaleString("ko-KR") }} 만원</strong>
                </article>
                <article class="summary-item">
                    <span class="label">월 보험료(가상)</span>
                    <strong>{{ 계산결과.월보험료.toLocaleString("ko-KR") }} 원</strong>
                </article>
            </div>

            <div v-if="계산결과.경고목록.length > 0" class="alert warn">
                <strong>안내</strong>
                <ul>
                    <li v-for="(경고, index) in 계산결과.경고목록" :key="index">{{ 경고 }}</li>
                </ul>
            </div>

            <div class="result-list">
                <article class="result-item" v-for="결과행 in 계산결과.보장결과목록" :key="결과행.cd">
                    <div>
                        <strong>{{ 결과행.groupName }} · {{ 결과행.coverageName }}</strong>
                        <div class="small-text">{{ 결과행.treatyName }} ({{ 결과행.cd }})</div>
                    </div>
                    <div class="coverage-amount">{{ 결과행.joinAmount }} 만원</div>
                </article>
            </div>
        </section>

        <teleport to="body">
            <div v-if="선택팝업열림" class="sheet-backdrop" @click.self="가입금액팝업닫기">
                <div class="sheet" role="dialog" aria-modal="true">
                    <div class="sheet-head">
                        <strong>{{ 편집보장명 ? 편집보장명 + " (" + 편집코드 + ")" : "" }} 가입금액 선택</strong>
                        <button class="button-ghost" type="button" @click="가입금액팝업닫기">닫기</button>
                    </div>
                    <div class="small-text sheet-sub">가능한 가입금액만 선택할 수 있습니다.</div>
                    <div class="sheet-form">
                        <select v-model.number="편집가입금액" class="amount-select">
                            <option v-for="가입금액 in 편집선택지" :key="가입금액" :value="가입금액">
                                {{ 가입금액 <= 0 ? "미가입" : 가입금액 + " 만원" }}
                            </option>
                        </select>
                        <button class="button-primary sheet-apply" type="button" :disabled="!편집코드 || 편집가입금액 === null" @click="가입금액선택">
                            가입금액 적용
                        </button>
                    </div>
                </div>
            </div>
        </teleport>

        <teleport to="body">
            <div v-if="안내모달열림" class="modal-backdrop" @click.self="안내모달취소">
                <div class="modal-box" role="dialog" aria-modal="true">
                    <div class="modal-title">{{ 안내모달제목 }}</div>
                    <ul class="modal-message-list">
                        <li v-for="(문구, index) in 안내모달메시지목록" :key="index">{{ 문구 }}</li>
                    </ul>
                    <div class="modal-actions">
                        <button v-if="안내모달취소버튼표시" class="button-ghost" type="button" @click="안내모달취소">
                            {{ 안내모달취소버튼문구 }}
                        </button>
                        <button class="button-primary" type="button" @click="안내모달확인">{{ 안내모달확인버튼문구 }}</button>
                    </div>
                </div>
            </div>
        </teleport>
    </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";

type 특약행 = {
    id: number;
    cd: string;
    groupName: string;
    coverageName: string;
    treatyName: string;
    defaultJoinAmount: number;
    parentCd: string | null;
    selectableJoinAmounts: number[];
    joinAmount?: number;
};

type 계산결과행 = {
    groupName: string;
    coverageName: string;
    treatyName: string;
    cd: string;
    joinAmount: number;
};

type 계산응답 = {
    totalJoinAmount: number;
    monthlyPremium: number;
    warnings: string[];
    appliedTreatyJoinAmounts?: Array<{ cd: string; joinAmount: number }>;
    coverageResults?: 계산결과행[];
    treaties?: 특약행[];
};

type 계산상태 = {
    특약목록: 특약행[];
    총가입금액: number;
    월보험료: number;
    경고목록: string[];
    보장결과목록: 계산결과행[];
};

type 그룹행 = { groupName: string; items: 특약행[] };

const 라우터 = useRouter();

const 불러오는중 = ref(false);
const 계산중 = ref(false);
const 보류요청목록 = ref<Array<{ cd: string; joinAmount: number }> | null>(null);
const 계산완료 = ref(false);
const 오류메시지 = ref("");
const 선택팝업열림 = ref(false);
const 편집코드 = ref<string | null>(null);
const 편집보장명 = ref("");
const 편집선택지 = ref<number[]>([]);
const 편집가입금액 = ref<number | null>(null);
const 안내모달열림 = ref(false);
const 안내모달제목 = ref("안내");
const 안내모달메시지목록 = ref<string[]>([]);
const 안내모달확인버튼문구 = ref("확인");
const 안내모달취소버튼표시 = ref(false);
const 안내모달취소버튼문구 = ref("취소");
const 계산결과 = ref<계산상태>({
    특약목록: [],
    총가입금액: 0,
    월보험료: 0,
    경고목록: [],
    보장결과목록: [],
});
let 안내모달해결함수: ((값: boolean) => void) | null = null;

function 안내모달열기(옵션: {
    제목: string;
    메시지목록: string[];
    확인버튼문구?: string;
    취소버튼표시?: boolean;
    취소버튼문구?: string;
}): Promise<boolean> {
    안내모달제목.value = 옵션.제목;
    안내모달메시지목록.value = 옵션.메시지목록;
    안내모달확인버튼문구.value = 옵션.확인버튼문구 || "확인";
    안내모달취소버튼표시.value = !!옵션.취소버튼표시;
    안내모달취소버튼문구.value = 옵션.취소버튼문구 || "취소";
    안내모달열림.value = true;
    return new Promise<boolean>(function (resolve) {
        안내모달해결함수 = resolve;
    });
}

function 안내모달닫기(결과값: boolean): void {
    const resolve = 안내모달해결함수;
    안내모달해결함수 = null;
    안내모달열림.value = false;
    if (resolve) resolve(결과값);
}

function 안내모달확인(): void {
    안내모달닫기(true);
}

function 안내모달취소(): void {
    안내모달닫기(false);
}

function 특약찾기(특약코드: string | null): 특약행 | null {
    let index: number;
    if (!특약코드) return null;
    for (index = 0; index < 계산결과.value.특약목록.length; index += 1) {
        if (계산결과.value.특약목록[index].cd === 특약코드) return 계산결과.value.특약목록[index];
    }
    return null;
}

const 선택대상특약 = computed(function (): 특약행 | null {
    return 특약찾기(편집코드.value);
});

function 팝업상태초기화(): void {
    편집코드.value = null;
    편집보장명.value = "";
    편집선택지.value = [];
    편집가입금액.value = null;
}

function 팝업대상특약설정(특약항목: 특약행 | null): void {
    if (!특약항목) {
        팝업상태초기화();
        return;
    }

    const 현재가입금액 = 선택금액조회(특약항목.cd);
    const 선택지목록 = 특약항목.selectableJoinAmounts || [];

    편집코드.value = 특약항목.cd;
    편집보장명.value = 특약항목.coverageName;
    편집선택지.value = 선택지목록.slice();
    편집가입금액.value = 선택지목록.indexOf(현재가입금액) >= 0 ? 현재가입금액 : 선택지목록.length > 0 ? 선택지목록[0] : 0;
}

function 선택금액조회(특약코드: string): number {
    const 특약항목 = 특약찾기(특약코드);
    if (!특약항목 || typeof 특약항목.joinAmount !== "number") return 0;
    return 특약항목.joinAmount;
}

function 선택금액설정(특약코드: string, 가입금액: number): void {
    const 특약항목 = 특약찾기(특약코드);
    if (!특약항목) return;
    특약항목.joinAmount = 가입금액;
}

const 그룹별보장목록 = computed(function (): 그룹행[] {
    const 그룹맵: Record<string, 특약행[]> = {};
    const 결과목록: 그룹행[] = [];
    const 그룹이름목록: string[] = [];
    let index: number;
    let 항목: 특약행;

    for (index = 0; index < 계산결과.value.특약목록.length; index += 1) {
        항목 = 계산결과.value.특약목록[index];
        if (!그룹맵[항목.groupName]) {
            그룹맵[항목.groupName] = [];
            그룹이름목록.push(항목.groupName);
        }
        그룹맵[항목.groupName].push(항목);
    }

    for (index = 0; index < 그룹이름목록.length; index += 1) {
        결과목록.push({ groupName: 그룹이름목록[index], items: 그룹맵[그룹이름목록[index]] });
    }
    return 결과목록;
});

function 직접선택불가여부(특약항목: 특약행): boolean {
    const 부모특약 = 특약찾기(특약항목.parentCd);
    if (!특약항목.parentCd || !부모특약) return false;
    return 선택금액조회(부모특약.cd) <= 0;
}

function 금액선택불가여부(특약항목: 특약행 | null, 가입금액: number): boolean {
    const 부모특약 = 특약항목 ? 특약찾기(특약항목.parentCd) : null;
    if (!특약항목) return true;
    if (!특약항목.parentCd || !부모특약) return false;
    if (선택금액조회(부모특약.cd) > 0) return false;
    return 가입금액 > 0;
}

function 하위특약초기화(부모코드: string): void {
    let index: number;
    let 자식특약: 특약행;
    for (index = 0; index < 계산결과.value.특약목록.length; index += 1) {
        자식특약 = 계산결과.value.특약목록[index];
        if (자식특약.parentCd === 부모코드) {
            자식특약.joinAmount = 0;
            하위특약초기화(자식특약.cd);
        }
    }
}

function 하위특약영향목록조회(부모코드: string): 특약행[] {
    const 영향목록: 특약행[] = [];
    let index: number;
    for (index = 0; index < 계산결과.value.특약목록.length; index += 1) {
        const 후보특약 = 계산결과.value.특약목록[index];
        if (후보특약.parentCd === 부모코드) {
            if (선택금액조회(후보특약.cd) > 0) 영향목록.push(후보특약);
            영향목록.push(...하위특약영향목록조회(후보특약.cd));
        }
    }
    return 영향목록;
}

function 가입금액버튼클릭(이벤트: MouseEvent): void {
    const 버튼 = 이벤트.currentTarget as HTMLElement | null;
    const 특약코드 = 버튼 ? 버튼.getAttribute("data-cd") : null;
    if (!특약코드) return;
    void 가입금액팝업열기(특약코드);
}

async function 가입금액팝업열기(특약코드: string): Promise<void> {
    const 특약항목 = 특약찾기(특약코드);
    if (!특약항목) return;
    팝업대상특약설정(특약항목);
    선택팝업열림.value = true;
}

function 가입금액팝업닫기(): void {
    선택팝업열림.value = false;
    팝업대상특약설정(null);
}

async function 부모특약이동처리(특약항목: 특약행, 가입금액: number): Promise<boolean> {
    if (!금액선택불가여부(특약항목, 가입금액)) return false;
    const 부모특약 = 특약찾기(특약항목.parentCd);
    if (!부모특약) return true;

    const 이동여부 = await 안내모달열기({
        제목: "부모특약 가입 필요",
        메시지목록: [
            특약항목.coverageName + "은(는) 부모특약(" + 부모특약.coverageName + ") 가입 후 선택 가능합니다.",
            "부모특약 가입금액 선택으로 이동할까요?",
        ],
        확인버튼문구: "이동",
        취소버튼표시: true,
        취소버튼문구: "닫기",
    });

    if (이동여부) {
        팝업대상특약설정(부모특약);
        선택팝업열림.value = true;
    }
    return true;
}

async function 하위특약해제확인(선택코드: string, 가입금액: number): Promise<boolean> {
    if (가입금액 > 0) return true;
    const 영향목록 = 하위특약영향목록조회(선택코드);
    if (영향목록.length === 0) return true;

    return 안내모달열기({
        제목: "자식특약 자동 해제 안내",
        메시지목록: [
            "부모특약을 미가입으로 변경하면 아래 특약도 미가입으로 변경됩니다.",
            ...영향목록.map(function (특약) {
                return "- " + 특약.coverageName + " (" + 특약.cd + ")";
            }),
        ],
        확인버튼문구: "계속",
        취소버튼표시: true,
        취소버튼문구: "취소",
    });
}

function 가입금액반영(선택코드: string, 가입금액: number): void {
    선택금액설정(선택코드, 가입금액);
    if (가입금액 <= 0) 하위특약초기화(선택코드);
}

async function 가입금액선택(): Promise<void> {
    const 현재선택대상 = 선택대상특약.value;
    const 가입금액 = Number(편집가입금액.value);
    if (!현재선택대상 || !Number.isFinite(가입금액)) return;
    if ((현재선택대상.selectableJoinAmounts || []).indexOf(가입금액) < 0) return;

    if (await 부모특약이동처리(현재선택대상, 가입금액)) return;
    if (!(await 하위특약해제확인(현재선택대상.cd, 가입금액))) return;

    가입금액반영(현재선택대상.cd, 가입금액);
    가입금액팝업닫기();
    await 보험료계산호출();
}

function 응답특약목록반영(원본특약목록: 특약행[]): void {
    let index: number;
    const 다음특약목록: 특약행[] = [];

    for (index = 0; index < 원본특약목록.length; index += 1) {
        const 원본특약 = 원본특약목록[index];
        const 기본가입금액 = Number(원본특약.defaultJoinAmount);
        const 현재가입금액 = Number(원본특약.joinAmount);
        const 선택지목록 = (원본특약.selectableJoinAmounts || [])
            .map(function (금액) {
                return Number(금액);
            })
            .filter(function (금액) {
                return Number.isFinite(금액);
            });
        다음특약목록.push({
            id: 원본특약.id,
            cd: 원본특약.cd,
            groupName: 원본특약.groupName,
            coverageName: 원본특약.coverageName,
            treatyName: 원본특약.treatyName,
            defaultJoinAmount: Number.isFinite(기본가입금액) ? 기본가입금액 : 0,
            parentCd: 원본특약.parentCd,
            selectableJoinAmounts: 선택지목록,
            joinAmount: Number.isFinite(현재가입금액) ? 현재가입금액 : Number.isFinite(기본가입금액) ? 기본가입금액 : 0,
        });
    }

    계산결과.value.특약목록 = 다음특약목록;
}

function 계산요청목록생성(): Array<{ cd: string; joinAmount: number }> {
    let index: number;
    const 요청목록: Array<{ cd: string; joinAmount: number }> = [];
    for (index = 0; index < 계산결과.value.특약목록.length; index += 1) {
        const 현재선택금액 = 선택금액조회(계산결과.value.특약목록[index].cd);
        요청목록.push({
            cd: 계산결과.value.특약목록[index].cd,
            joinAmount: Number.isFinite(현재선택금액) ? 현재선택금액 : 0,
        });
    }
    return 요청목록;
}

async function 보험료계산호출(강제요청목록?: Array<{ cd: string; joinAmount: number }> | MouseEvent): Promise<void> {
    let rowIndex: number;
    const 요청목록 = Array.isArray(강제요청목록) ? 강제요청목록 : 계산요청목록생성();

    if (계산중.value) {
        보류요청목록.value = 요청목록;
        return;
    }

    계산중.value = true;
    오류메시지.value = "";

    try {
        const 응답 = await fetch("/api/premium-calculator/calculate", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ treatyJoinAmounts: 요청목록 }),
        });

        if (!응답.ok) throw new Error("보험료 계산 API 호출 실패");

        const 응답데이터 = (await 응답.json()) as 계산응답;
        const 적용결과목록 = 응답데이터.appliedTreatyJoinAmounts || [];
        const 응답특약목록 = 응답데이터.treaties || [];
        const 최신변경대기중 = 보류요청목록.value !== null;

        if (!최신변경대기중) {
            계산결과.value.총가입금액 = 응답데이터.totalJoinAmount || 0;
            계산결과.value.월보험료 = 응답데이터.monthlyPremium || 0;
            계산결과.value.경고목록 = 응답데이터.warnings || [];
            계산결과.value.보장결과목록 = 응답데이터.coverageResults || [];

            if (응답특약목록.length > 0) {
                응답특약목록반영(응답특약목록);
            } else {
                for (rowIndex = 0; rowIndex < 적용결과목록.length; rowIndex += 1) {
                    선택금액설정(적용결과목록[rowIndex].cd, 적용결과목록[rowIndex].joinAmount);
                }
            }
            계산완료.value = true;
        }
    } catch (오류: unknown) {
        const 오류객체 = 오류 as { message?: string };
        오류메시지.value = 오류객체 && 오류객체.message ? 오류객체.message : "알 수 없는 오류";
    } finally {
        계산중.value = false;
        if (보류요청목록.value) {
            const 다음요청 = 보류요청목록.value;
            보류요청목록.value = null;
            await 보험료계산호출(다음요청);
        }
    }
}

function 대시보드이동(): void {
    라우터.push("/");
}

onMounted(async function () {
    불러오는중.value = true;
    try {
        await 보험료계산호출();
    } finally {
        불러오는중.value = false;
    }
});
</script>

<style scoped>
.premium-calc-page {
    padding-bottom: 80px;
}

.topbar {
    display: grid;
    gap: 10px;
}

.topbar h1 {
    margin: 0;
}

.top-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

.group-list {
    display: grid;
    gap: 12px;
}

.group-card {
    display: grid;
    gap: 10px;
}

.group-head {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 12px;
}

.group-title {
    font-size: 18px;
    font-weight: 900;
}

.group-hint {
    color: var(--color-muted);
    font-size: 12px;
}

.group-count {
    border: 2px solid #102216;
    background: #fff;
    border-radius: 999px;
    padding: 4px 10px;
    font-size: 12px;
    font-weight: 800;
    white-space: nowrap;
}

.treaty-list {
    list-style: none;
    margin: 0;
    padding: 0;
    display: grid;
    gap: 8px;
}

.treaty-row {
    position: relative;
    border: 2px solid rgba(16, 34, 22, 0.2);
    border-radius: 12px;
    background: #fff;
    padding: 12px 10px 12px 18px;
    display: grid;
    grid-template-columns: minmax(0, 1fr) auto;
    align-items: center;
    gap: 10px;
}

.treaty-row::before {
    content: "";
    position: absolute;
    left: 8px;
    top: 8px;
    bottom: 8px;
    width: 3px;
    border-radius: 999px;
    background: #102216;
}

.treaty-row.blocked {
    border-color: rgba(180, 73, 0, 0.55);
    background: #fff8f1;
}

.treaty-left {
    min-width: 0;
}

.amount-button {
    border: 2px solid #102216;
    border-radius: 10px;
    background: #fffef2;
    min-width: 104px;
    padding: 8px 10px;
    display: grid;
    justify-items: end;
    cursor: pointer;
}

.amount-value {
    font-weight: 900;
    white-space: nowrap;
}

.amount-change {
    font-size: 12px;
    color: var(--color-muted);
}

.parent-rule {
    color: #7a5a00;
}

.result-card {
    display: grid;
    gap: 10px;
}

.summary-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
}

.summary-item {
    border: 2px solid rgba(16, 34, 22, 0.2);
    border-radius: 12px;
    padding: 10px;
    background: #fff;
}

.summary-item .label {
    display: block;
    font-size: 12px;
    color: var(--color-muted);
}

.result-list {
    display: grid;
    gap: 8px;
}

.result-item {
    border: 2px solid rgba(16, 34, 22, 0.18);
    border-radius: 12px;
    background: #fff;
    padding: 10px;
    display: flex;
    justify-content: space-between;
    gap: 8px;
}

.coverage-amount {
    font-weight: 900;
    white-space: nowrap;
}

.sheet-backdrop {
    position: fixed;
    inset: 0;
    z-index: 70;
    background: rgba(0, 0, 0, 0.35);
    display: flex;
    align-items: flex-end;
}

.sheet {
    width: 100%;
    background: #fffef2;
    border-top-left-radius: 18px;
    border-top-right-radius: 18px;
    border: 3px solid #102216;
    border-bottom: none;
    padding: 14px;
    max-height: 70vh;
    overflow: auto;
}

.sheet-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 8px;
}

.sheet-sub {
    margin-top: 6px;
}

.sheet-form {
    margin-top: 12px;
    display: grid;
    gap: 10px;
}

.amount-select {
    width: 100%;
    border: 2px solid #102216;
    border-radius: 10px;
    background: #fff;
    padding: 12px 10px;
    font-weight: 700;
    font-size: 16px;
}

.sheet-apply {
    width: 100%;
}

.modal-backdrop {
    position: fixed;
    inset: 0;
    z-index: 80;
    background: rgba(0, 0, 0, 0.45);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 16px;
}

.modal-box {
    width: 100%;
    max-width: 420px;
    border: 3px solid #102216;
    border-radius: 16px;
    background: #fffef2;
    box-shadow: 0 12px 0 rgba(16, 34, 22, 0.2);
    padding: 14px;
    display: grid;
    gap: 10px;
}

.modal-title {
    font-size: 16px;
    font-weight: 900;
}

.modal-message-list {
    margin: 0;
    padding-left: 18px;
    display: grid;
    gap: 6px;
    font-size: 14px;
}

.modal-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
}

@media (max-width: 720px) {
    .summary-grid {
        grid-template-columns: 1fr;
    }

}
</style>
