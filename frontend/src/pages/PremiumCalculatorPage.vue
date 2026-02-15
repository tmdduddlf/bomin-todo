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
                <button class="button-ghost" type="button" :disabled="계산중 || 불러오는중" @click="다시계산실행()">다시 계산</button>
            </div>
        </header>

        <section class="card neo-card pack-card" v-if="추천설계목록.length > 0">
            <div class="pack-title">추천설계 3팩</div>
            <div class="pack-list" @click.capture="추천설계리스트클릭" @touchend.capture.prevent="추천설계리스트터치">
                <button
                    v-for="설계 in 추천설계목록"
                    :key="설계.recommendationIndex"
                    type="button"
                    :data-pack-index="설계.recommendationIndex"
                    :class="['pack-button', { selected: 설계.recommendationIndex === 선택추천인덱스 }]"
                >
                    <strong>{{ 설계.recommendationName }}</strong>
                    <span>{{ 설계.monthlyPremium.toLocaleString("ko-KR") }}원</span>
                </button>
            </div>
        </section>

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
                        <button
                            class="amount-button"
                            type="button"
                            :data-cd="항목.cd"
                            :data-current-join-amount="선택금액조회(항목.cd)"
                            @click.stop="가입금액버튼클릭"
                        >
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
            <div class="input-used-box" v-if="계산결과.입력특약목록.length > 0">
                <strong>계산에 사용한 입력</strong>
                <ul>
                    <li v-for="입력행 in 계산결과.입력특약목록" :key="'input-' + 입력행.cd">
                        {{ 입력행.cd }} : {{ 입력행.joinAmount }} 만원
                    </li>
                </ul>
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
                        <strong>{{ 가입금액팝업제목() }} 가입금액 선택</strong>
                        <button class="button-ghost" type="button" @click="가입금액팝업닫기">닫기</button>
                    </div>
                    <div class="small-text sheet-sub">가능한 가입금액만 선택할 수 있습니다.</div>
                    <div class="sheet-options">
                        <button
                            v-for="optionAmount in 편집선택지"
                            :key="'amount-' + optionAmount"
                            :class="['sheet-option', { selected: 편집가입금액 === optionAmount }]"
                            type="button"
                            @click="가입금액빠른적용(optionAmount)"
                        >
                            {{ 가입금액선택지라벨(optionAmount) }}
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
import { computed, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import _ from "lodash";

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

type 추천설계결과 = {
    recommendationIndex: number;
    recommendationCode: string;
    recommendationName: string;
    inputTimestamp: number;
    calculatedTimestamp: number;
    totalJoinAmount: number;
    monthlyPremium: number;
    warnings: string[];
    inputTreatyJoinAmounts?: Array<{ cd: string; joinAmount: number }>;
    appliedTreatyJoinAmounts?: Array<{ cd: string; joinAmount: number }>;
    coverageResults?: 계산결과행[];
    treaties?: 특약행[];
};

type 계산응답 = {
    selectedRecommendationIndex: number;
    designInputKey: string;
    recommendationResults: 추천설계결과[];
};

type 계산모드 = "TEMPLATE" | "SINGLE" | "COMPOUND";

type 계산상태 = {
    특약목록: 특약행[];
    총가입금액: number;
    월보험료: number;
    경고목록: string[];
    입력특약목록: Array<{ cd: string; joinAmount: number }>;
    보장결과목록: 계산결과행[];
};

type 그룹행 = { groupName: string; items: 특약행[] };

const 라우터 = useRouter();
const 라우트 = useRoute();

const 불러오는중 = ref(false);
const 계산중 = ref(false);
const 보류요청 = ref<{
    목록: Array<{ cd: string; joinAmount: number }>;
    선택인덱스: number;
    계산모드: 계산모드;
    입력스냅샷타임스탬프: number | null;
} | null>(null);
const 계산완료 = ref(false);
const 오류메시지 = ref("");
const 설계입력키 = ref("default-design-key");
const 선택추천인덱스 = ref(0);
const 추천설계목록 = ref<추천설계결과[]>([]);
const 최근추천탭 = ref<{ index: number; ts: number } | null>(null);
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
    입력특약목록: [],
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

function 선택추천결과조회(인덱스?: number): 추천설계결과 | null {
    let targetIndex = 선택추천인덱스.value;
    if (_.isNumber(인덱스)) {
        targetIndex = 인덱스;
    }
    return (
        _.find(추천설계목록.value, function (항목) {
            return 항목.recommendationIndex === targetIndex;
        }) || null
    );
}

function 선택추천결과반영(결과: 추천설계결과 | null): void {
    if (!결과) {
        계산결과.value.총가입금액 = 0;
        계산결과.value.월보험료 = 0;
        계산결과.value.경고목록 = [];
        계산결과.value.입력특약목록 = [];
        계산결과.value.보장결과목록 = [];
        계산결과.value.특약목록 = [];
        return;
    }

    계산결과.value.총가입금액 = 결과.totalJoinAmount || 0;
    계산결과.value.월보험료 = 결과.monthlyPremium || 0;
    계산결과.value.경고목록 = 결과.warnings || [];
    계산결과.value.입력특약목록 = 결과.inputTreatyJoinAmounts || [];
    계산결과.value.보장결과목록 = 결과.coverageResults || [];
    응답특약목록반영(결과.treaties || []);
}

function 추천응답반영(응답데이터: 계산응답): void {
    추천설계목록.value = 응답데이터.recommendationResults || [];
    설계입력키.value = 응답데이터.designInputKey || 설계입력키.value;
    if (typeof 응답데이터.selectedRecommendationIndex === "number") {
        선택추천인덱스.value = 응답데이터.selectedRecommendationIndex;
    } else {
        선택추천인덱스.value = 0;
    }
    선택추천결과반영(선택추천결과조회());
    계산완료.value = true;
}

function 추천설계선택(추천인덱스: number): void {
    if (추천인덱스 === 선택추천인덱스.value) return;
    // 설명: 추천설계 탭 클릭은 화면 표시 전환만 수행한다(서버 재계산 호출 없음).
    선택추천인덱스.value = 추천인덱스;
    선택추천결과반영(선택추천결과조회(추천인덱스));
}

function 추천설계버튼클릭(추천인덱스: number): void {
    const 현재시각 = Date.now();
    const 최근탭 = 최근추천탭.value;
    if (최근탭 && 최근탭.index === 추천인덱스 && 현재시각 - 최근탭.ts < 250) return;
    최근추천탭.value = { index: 추천인덱스, ts: 현재시각 };
    추천설계선택(추천인덱스);
}

function 추천설계인덱스추출(이벤트대상: EventTarget | null): number | null {
    const 요소 = (이벤트대상 as HTMLElement | null)?.closest?.("[data-pack-index]") as HTMLElement | null;
    if (!요소) return null;
    const raw = Number(요소.getAttribute("data-pack-index"));
    if (!Number.isFinite(raw)) return null;
    return raw;
}

function 추천설계리스트클릭(이벤트: MouseEvent): void {
    const 추천인덱스 = 추천설계인덱스추출(이벤트.target);
    if (추천인덱스 === null) return;
    추천설계버튼클릭(추천인덱스);
}

function 추천설계리스트터치(이벤트: TouchEvent): void {
    const 추천인덱스 = 추천설계인덱스추출(이벤트.target);
    if (추천인덱스 === null) return;
    추천설계버튼클릭(추천인덱스);
}

function 특약찾기(특약코드: string | null): 특약행 | null {
    if (!특약코드) return null;
    return (
        _.find(계산결과.value.특약목록, function (항목) {
            return 항목.cd === 특약코드;
        }) || null
    );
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

function 가입금액팝업제목(): string {
    if (!편집보장명.value || !편집코드.value) return "";
    return 편집보장명.value + " (" + 편집코드.value + ")";
}

function 가입금액선택지라벨(가입금액: number): string {
    if (가입금액 <= 0) return "미가입";
    return 가입금액 + " 만원";
}

function 팝업대상특약설정(특약항목: 특약행 | null): void {
    if (!특약항목) {
        팝업상태초기화();
        return;
    }

    const 현재가입금액 = 선택금액조회(특약항목.cd);
    const 선택지목록 = 특약항목.selectableJoinAmounts || [];
    const 첫번째선택지 = _.first(선택지목록);
    // 설명: 사용자가 이미 선택해 둔 금액이 현재 선택지 목록에 있으면 그대로 유지한다.
    // 설명: 선택지에서 사라진 금액이면 첫 번째 선택지(없으면 0)로 강제 보정해 잘못된 상태를 막는다.
    let 기본선택금액 = 0;
    if (_.isFinite(첫번째선택지)) {
        기본선택금액 = Number(첫번째선택지);
    }
    let 최종편집금액 = 기본선택금액;
    if (_.includes(선택지목록, 현재가입금액)) {
        최종편집금액 = 현재가입금액;
    }

    편집코드.value = 특약항목.cd;
    편집보장명.value = 특약항목.coverageName;
    편집선택지.value = _.clone(선택지목록);
    편집가입금액.value = 최종편집금액;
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
    return _.chain(계산결과.value.특약목록)
        .groupBy("groupName")
        .map(function (items, groupName) {
            return { groupName: groupName, items: items };
        })
        .value();
});

function 직접선택불가여부(특약항목: 특약행): boolean {
    const 부모특약 = 특약찾기(특약항목.parentCd);
    if (!특약항목.parentCd || !부모특약) return false;
    return 선택금액조회(부모특약.cd) <= 0;
}

function 금액선택불가여부(특약항목: 특약행 | null, 가입금액: number): boolean {
    let 부모특약: 특약행 | null = null;
    if (특약항목) {
        부모특약 = 특약찾기(특약항목.parentCd);
    }
    if (!특약항목) return true;
    if (!특약항목.parentCd || !부모특약) return false;
    if (선택금액조회(부모특약.cd) > 0) return false;
    return 가입금액 > 0;
}

function 하위특약초기화(부모코드: string): void {
    _.forEach(계산결과.value.특약목록, function (자식특약) {
        if (자식특약.parentCd === 부모코드) {
            자식특약.joinAmount = 0;
            하위특약초기화(자식특약.cd);
        }
    });
}

function 하위특약영향목록조회(부모코드: string): 특약행[] {
    return _.flatMap(계산결과.value.특약목록, function (후보특약) {
        if (후보특약.parentCd !== 부모코드) return [];
        const 현재선택중목록: 특약행[] = [];
        if (선택금액조회(후보특약.cd) > 0) {
            현재선택중목록.push(후보특약);
        }
        return 현재선택중목록.concat(하위특약영향목록조회(후보특약.cd));
    });
}

function 가입금액버튼클릭(이벤트: MouseEvent): void {
    const 버튼 = 이벤트.currentTarget as HTMLElement | null;
    let 특약코드: string | null = null;
    if (버튼) {
        특약코드 = 버튼.getAttribute("data-cd");
    }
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
    // 설명: 사용자가 화면에서 금액을 직접 바꾼 경우는 항상 SINGLE 재계산이다.
    await 보험료계산호출(undefined, undefined, null, "SINGLE");
}

async function 가입금액빠른적용(선택옵션금액: number): Promise<void> {
    if (!Number.isFinite(선택옵션금액)) return;
    편집가입금액.value = 선택옵션금액;
    await 가입금액선택();
}

function 응답특약목록반영(원본특약목록: 특약행[]): void {
    const 다음특약목록 = _.map(원본특약목록, function (원본특약) {
        const 기본가입금액 = Number(원본특약.defaultJoinAmount);
        const 현재가입금액 = Number(원본특약.joinAmount);
        const 선택지목록 = _.chain(원본특약.selectableJoinAmounts || [])
            .map(function (금액) {
                return Number(금액);
            })
            .filter(function (금액) {
                return _.isFinite(금액);
            })
            .value();
        // 설명: 서버 응답값이 비정상일 때를 대비해 '현재값 우선, 없으면 기본값, 그것도 없으면 0'으로 정규화한다.
        let 안전기본금액 = 0;
        if (_.isFinite(기본가입금액)) {
            안전기본금액 = 기본가입금액;
        }
        let 안전현재금액 = 안전기본금액;
        if (_.isFinite(현재가입금액)) {
            안전현재금액 = 현재가입금액;
        }

        return {
            id: 원본특약.id,
            cd: 원본특약.cd,
            groupName: 원본특약.groupName,
            coverageName: 원본특약.coverageName,
            treatyName: 원본특약.treatyName,
            defaultJoinAmount: 안전기본금액,
            parentCd: 원본특약.parentCd,
            selectableJoinAmounts: 선택지목록,
            joinAmount: 안전현재금액,
        };
    });

    계산결과.value.특약목록 = 다음특약목록;
}

function 계산요청목록생성(): Array<{ cd: string; joinAmount: number }> {
    return _.map(계산결과.value.특약목록, function (특약항목) {
        const 현재선택금액 = 선택금액조회(특약항목.cd);
        let 요청가입금액 = 0;
        if (_.isFinite(현재선택금액)) {
            요청가입금액 = 현재선택금액;
        }
        return {
            cd: 특약항목.cd,
            // 설명: 화면에서 금액이 비어도 API에는 숫자만 보내야 하므로 0으로 치환한다.
            joinAmount: 요청가입금액,
        };
    });
}

async function 보험료계산호출(
    강제요청목록?: Array<{ cd: string; joinAmount: number }>,
    강제선택인덱스?: number,
    입력스냅샷타임스탬프?: number | null,
    강제계산모드?: 계산모드
): Promise<void> {
    // 설명: 화면 상태를 API 입력(JSON)으로 만들기 위해 특약별 가입금액 목록을 수집.
    let 요청목록 = 계산요청목록생성();
    if (Array.isArray(강제요청목록)) {
        요청목록 = 강제요청목록;
    }
    // 설명: 화면에서 현재 선택한 추천설계 인덱스를 계산 대상 인덱스로 확정.
    let 선택인덱스 = 선택추천인덱스.value;
    if (_.isNumber(강제선택인덱스)) {
        선택인덱스 = 강제선택인덱스;
    }
    let 복원타임스탬프 = NaN;
    if (_.isNumber(입력스냅샷타임스탬프)) {
        복원타임스탬프 = 입력스냅샷타임스탬프;
    }
    // 설명: 계산 모드는 3종류다.
    // TEMPLATE: 기본 정의 금액 3팩 강제 계산
    // SINGLE: 세션 3팩 중 선택 1팩만 재계산
    // COMPOUND: 특정 입력(timestamp/요청입력) 1팩 + 기본 2팩 조합 계산
    let 계산모드값: 계산모드 = "TEMPLATE";
    if (강제계산모드) {
        계산모드값 = 강제계산모드;
    } else if (_.isFinite(복원타임스탬프) && 복원타임스탬프 > 0) {
        계산모드값 = "COMPOUND";
    } else if (요청목록.length > 0) {
        계산모드값 = "SINGLE";
    }
    let 보류타임스탬프: number | null = null;
    if (_.isFinite(복원타임스탬프) && 복원타임스탬프 > 0) {
        보류타임스탬프 = 복원타임스탬프;
    }

    if (계산중.value) {
        // 설명: 연속 클릭 시 가장 최신 요청만 남기고, 현재 요청 종료 후 1회 재실행.
        보류요청.value = {
            목록: 요청목록,
            선택인덱스: 선택인덱스,
            계산모드: 계산모드값,
            입력스냅샷타임스탬프: 보류타임스탬프,
        };
        return;
    }

    계산중.value = true;
    오류메시지.value = "";

    try {
        // 설명: 아래 3개 키 이름은 백엔드 DTO와 완전히 동일하게 유지한다.
        // - designInputKey
        // - selectedRecommendationIndex
        // - treatyJoinAmounts
        const body: {
            calculationMode: 계산모드;
            designInputKey: string;
            selectedRecommendationIndex: number;
            treatyJoinAmounts?: Array<{ cd: string; joinAmount: number }>;
            timestamp?: number;
        } = {
            // 설명: 서버 분기 표식.
            calculationMode: 계산모드값,
            // 설명: 화면 인풋 세트를 구분하는 키.
            designInputKey: 설계입력키.value,
            // 설명: 3팩 중 어떤 팩을 재계산할지 지정.
            selectedRecommendationIndex: 선택인덱스,
        };

        // 설명: COMPOUND(timestamp)면 timestamp를 보낸다.
        // 설명: SINGLE/COMPOUND(입력직접전달)일 때만 treatyJoinAmounts를 보낸다.
        if (계산모드값 === "COMPOUND" && _.isFinite(복원타임스탬프) && 복원타임스탬프 > 0) {
            body.timestamp = 복원타임스탬프;
        } else if (계산모드값 !== "TEMPLATE" && 요청목록.length > 0) {
            body.treatyJoinAmounts = 요청목록;
        }

        const 응답 = await fetch("/api/premium-calculator/calculate", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body),
        });

        if (!응답.ok) throw new Error("보험료 계산 API 호출 실패");
        const 응답데이터 = (await 응답.json()) as 계산응답;
        const 최신변경대기중 = 보류요청.value !== null;

        if (!최신변경대기중) {
            추천응답반영(응답데이터);
        }
    } catch (오류: unknown) {
        const 오류객체 = 오류 as { message?: string };
        if (오류객체 && 오류객체.message) {
            오류메시지.value = 오류객체.message;
        } else {
            오류메시지.value = "알 수 없는 오류";
        }
    } finally {
        계산중.value = false;
        if (보류요청.value) {
            const 다음요청 = 보류요청.value;
            보류요청.value = null;
            await 보험료계산호출(다음요청.목록, 다음요청.선택인덱스, 다음요청.입력스냅샷타임스탬프, 다음요청.계산모드);
        }
    }
}

async function 다시계산실행(): Promise<void> {
    // 설명: 다시 계산 버튼은 현재 선택 추천설계 1건만 갱신해야 하므로 SINGLE 고정.
    await 보험료계산호출(undefined, undefined, null, "SINGLE");
}

function 대시보드이동(): void {
    라우터.push("/");
}

async function 랜딩계산실행(): Promise<void> {
    let queryTimestamp: string | null = null;
    if (_.isString(라우트.query.timestamp)) {
        queryTimestamp = 라우트.query.timestamp;
    }
    let parsedTimestamp = NaN;
    if (queryTimestamp != null) {
        parsedTimestamp = Number(queryTimestamp);
    }
    const 유효타임스탬프 = _.isFinite(parsedTimestamp) && parsedTimestamp > 0;
    let 초기계산모드: 계산모드 = "TEMPLATE";
    let 초기타임스탬프: number | null = null;
    if (유효타임스탬프) {
        초기계산모드 = "COMPOUND";
        초기타임스탬프 = parsedTimestamp;
    }

    // 설명: 랜딩은 항상 보험료계산호출() 경로를 사용한다.
    // 설명: timestamp가 있으면 COMPOUND, 없으면 TEMPLATE 모드로 서버에 분기 표식을 보낸다.
    await 보험료계산호출(undefined, undefined, 초기타임스탬프, 초기계산모드);
}

onMounted(async function () {
    불러오는중.value = true;
    try {
        await 랜딩계산실행();
    } finally {
        불러오는중.value = false;
    }
});

watch(
    function () {
        return 라우트.fullPath;
    },
    async function () {
        // 설명: 같은 페이지에서 쿼리스트링(timestamp)만 바뀌어도 복원/기본계산을 다시 실행한다.
        if (불러오는중.value || 계산중.value) return;
        불러오는중.value = true;
        try {
            await 랜딩계산실행();
        } finally {
            불러오는중.value = false;
        }
    }
);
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

.pack-card {
    display: grid;
    gap: 10px;
}

.pack-title {
    font-size: 14px;
    font-weight: 900;
}

.pack-list {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 8px;
}

.pack-button {
    border: 2px solid #102216;
    border-radius: 12px;
    background: #fff;
    padding: 10px 8px;
    display: grid;
    gap: 4px;
    text-align: left;
    touch-action: manipulation;
    cursor: pointer;
    user-select: none;
}

.pack-button strong {
    font-size: 14px;
}

.pack-button span {
    font-size: 12px;
    color: var(--color-muted);
}

.pack-button.selected {
    background: #102216;
    color: #fffef2;
}

.pack-button.selected span {
    color: #f2edd6;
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

.input-used-box {
    border: 2px solid rgba(16, 34, 22, 0.18);
    border-radius: 12px;
    background: #fff;
    padding: 10px;
}

.input-used-box ul {
    margin: 8px 0 0;
    padding-left: 18px;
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

.sheet-options {
    margin-top: 12px;
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
}

.sheet-option {
    border: 2px solid #102216;
    border-radius: 10px;
    background: #fff;
    padding: 10px 8px;
    font-weight: 800;
}

.sheet-option.selected {
    background: #102216;
    color: #fffef2;
    box-shadow: 0 0 0 2px rgba(16, 34, 22, 0.18) inset;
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
    .pack-list {
        grid-template-columns: 1fr;
    }

    .summary-grid {
        grid-template-columns: 1fr;
    }

}
</style>
