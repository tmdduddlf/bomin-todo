<template>
    <section class="page premium-calc-page">
        <header class="card neo-card topbar">
            <div>
                <div class="pill">PREMIUM CALCULATOR</div>
                <h1>보험료 계산기</h1>
                <p class="small-text">
                    그룹별 보장금액을 선택하고, 특약별 가입금액으로 보험료 계산 API를 호출합니다.
                </p>
            </div>
            <div class="top-actions">
                <!-- 설명: 대시보드로 이동하는 클릭 이벤트 버튼 -->
                <!-- 기능: goDashboard 이벤트 핸들러 호출 -->
                <!-- 예시: 사용자가 계산기 화면을 닫고 메인 대시보드로 돌아가고 싶을 때 클릭 -->
                <button class="button-ghost" type="button" @click="goDashboard">대시보드</button>
                <!-- 설명: 서버에서 최신 특약 설정을 다시 불러오는 클릭 이벤트 버튼 -->
                <!-- 기능: loadConfig 이벤트 핸들러 호출 -->
                <!-- 예시: 운영자가 특약 선택지(가입금액 옵션)를 바꾼 뒤 화면에서 재조회할 때 클릭 -->
                <button class="button-ghost" type="button" @click="loadConfig">데이터 새로고침</button>
            </div>
        </header>

        <section class="card neo-card" v-if="errorMessage">
            <div class="alert error">
                <strong>오류</strong>
                <div>{{ errorMessage }}</div>
            </div>
        </section>

        <section class="card neo-card" v-if="loading">
            <div class="muted">계산기 설정을 불러오는 중...</div>
        </section>

        <section v-else class="group-list">
            <article class="card neo-card group-card" v-for="group in groupedByCoverage" :key="group.groupName">
                <div class="group-title">{{ group.groupName }}</div>

        <button
          v-for="item in group.items"
          :key="item.cd"
          :class="['coverage-row', { blocked: isSelectingDisabled(item) }]"
          type="button"
          @click="openAmountSheet(item)"
        >
          <!-- 설명: 보장행 클릭으로 금액 선택 바텀시트를 연다 -->
          <!-- 기능: 부모특약 룰 검사 후 안내 팝업 또는 금액 선택 시트 오픈 -->
          <!-- 예시: cd2(자식특약) 클릭 + cd1(부모)=0 -> 안내 팝업 확인 시 cd1 선택 시트로 이동 -->
          <div>
            <strong>{{ item.coverageName }}</strong>
                        <div class="small-text">
                            {{ item.treatyName }}
                            <span v-if="item.parentCd" class="parent-rule">(부모: {{ item.parentCd }})</span>
                        </div>
                    </div>
                    <div class="coverage-amount">{{ selectedAmount(item.cd) }} 만원</div>
                </button>
            </article>
        </section>

        <section class="card neo-card result-card" v-if="calcResult">
            <div class="list-header">
                <h2>보험료 계산 결과</h2>
            </div>
            <div class="summary-grid">
                <article class="summary-item">
                    <span class="label">총 가입금액</span>
                    <strong>{{ calcResult.totalJoinAmount.toLocaleString("ko-KR") }} 만원</strong>
                </article>
                <article class="summary-item">
                    <span class="label">월 보험료(가상)</span>
                    <strong>{{ calcResult.monthlyPremium.toLocaleString("ko-KR") }} 원</strong>
                </article>
            </div>

            <div v-if="calcResult.warnings.length > 0" class="alert warn">
                <strong>안내</strong>
                <ul>
                    <li v-for="(warn, idx) in calcResult.warnings" :key="idx">{{ warn }}</li>
                </ul>
            </div>

            <div class="result-list">
                <article class="result-item" v-for="row in calcResult.coverageResults" :key="row.cd">
                    <div>
                        <strong>{{ row.groupName }} · {{ row.coverageName }}</strong>
                        <div class="small-text">{{ row.treatyName }} ({{ row.cd }})</div>
                    </div>
                    <div class="coverage-amount">{{ row.joinAmount }} 만원</div>
                </article>
            </div>
        </section>

        <div class="calc-actions">
            <!-- 설명: 현재 선택된 특약별 가입금액으로 계산 API 호출 -->
            <!-- 기능: calculatePremium 이벤트 핸들러 실행 -->
            <!-- 예시: cd1=1000, cd2=2000, cd4=5000이면 payload로 [{cd:"cd1",joinAmount:1000}, ...] 전송 -->
            <button class="button-primary" type="button" :disabled="calculating || loading" @click="calculatePremium">
                {{ calculating ? "계산 중..." : "보험료 계산 API 호출" }}
            </button>
        </div>

        <teleport to="body">
            <div v-if="sheetOpen" class="sheet-backdrop" @click.self="closeSheet">
                <div class="sheet" role="dialog" aria-modal="true">
                    <div class="sheet-head">
                        <strong>{{ sheetTarget?.coverageName }} 가입금액 선택</strong>
                        <!-- 설명: 바텀시트를 닫는 이벤트 -->
                        <!-- 기능: closeSheet 이벤트 핸들러 호출 -->
                        <!-- 예시: 잘못 열었을 때 닫기 버튼으로 선택 과정 취소 -->
                        <button class="button-ghost" type="button" @click="closeSheet">닫기</button>
                    </div>
                    <div class="small-text sheet-sub">가능한 가입금액만 선택할 수 있습니다.</div>
                    <div class="sheet-options">
                        <button
                            v-for="amount in sheetOptions"
                            :key="amount"
                            class="sheet-option"
                            type="button"
                            :disabled="isAmountDisabled(sheetTarget, amount)"
                            @click="selectAmount(amount)"
            >
              <!-- 설명: 선택한 금액을 특약 코드에 반영 -->
              <!-- 기능: selectAmount 이벤트 핸들러로 selectedByCd 갱신 -->
              <!-- 예시: cd1에서 1500 선택 시 selectedByCd["cd1"]=1500 -->
              {{ amount <= 0 ? "미가입" : `${amount} 만원` }}
            </button>
          </div>
        </div>
            </div>
        </teleport>
    </section>
</template>

<script setup lang="ts">
import {computed, onMounted, ref, watch} from "vue";
import {useRouter} from "vue-router";

// 설명: 화면에서 사용하는 특약 설정 데이터 타입
// 기능: 백엔드 /config 응답 각 row 구조를 타입으로 고정
// 예시: { cd: "cd1", groupName: "암그룹", defaultJoinAmount: 1000, parentCd: null }
type TreatyConfig = {
    id: number;
    cd: string;
    groupName: string;
    coverageName: string;
    treatyName: string;
    defaultJoinAmount: number;
    parentCd: string | null;
    selectableJoinAmounts: number[];
};

// 설명: 계산기 설정 API 응답 타입
// 기능: 화면 초기 렌더용 특약 목록을 안전하게 파싱
// 예시: { treaties: [cd1, cd2, cd3 ...] }
type ConfigResponse = {
    treaties: TreatyConfig[];
};

// 설명: 그룹별 노출용 뷰모델 타입
// 기능: 같은 groupName 특약들을 한 카드로 묶기 위한 구조
// 예시: { groupName: "암그룹", items: [cd1, cd2, cd3] }
type GroupedCoverage = {
    groupName: string;
    items: TreatyConfig[];
};

// 설명: 계산 API 응답 타입
// 기능: 총가입금액/월보험료/경고/적용금액/결과목록을 한 번에 표현
// 예시: 월보험료 2,760,000원, 경고 ["cd2는 부모특약 가입 필요"] 형태
type CalculateResponse = {
    totalJoinAmount: number;
    monthlyPremium: number;
    warnings: string[];
    appliedTreatyJoinAmounts: Array<{ cd: string; joinAmount: number }>;
    coverageResults: Array<{
        groupName: string;
        coverageName: string;
        treatyName: string;
        cd: string;
        joinAmount: number;
    }>;
};

const router = useRouter();

// 설명: 초기 설정 조회 중 여부
// 기능: 로딩 UI 제어와 중복 요청 방지
// 예시: loadConfig 시작 시 true, 완료 시 false
const loading = ref(false);
// 설명: 계산 API 호출 중 여부
// 기능: 계산 버튼 비활성화 및 "계산 중..." 문구 표시
// 예시: calculatePremium 실행 구간에서 true
const calculating = ref(false);
// 설명: 사용자에게 보여줄 오류 메시지 상태
// 기능: API 실패, 부모특약 미가입 안내 등 공통 에러 출력
// 예시: "cd2는 부모특약(cd1) 가입 후 선택할 수 있습니다."
const errorMessage = ref("");

// 설명: 서버 설정 원본 데이터판
// 기능: 그룹핑/선택/부모자식 검증의 기준 데이터
// 예시: cd1~cd6 기본 설정 목록
const treaties = ref<TreatyConfig[]>([]);
// 설명: 화면에서 실제로 선택된 가입금액 데이터판
// 기능: key=특약코드(cd), value=가입금액(만원)
// 예시: { cd1: 1000, cd2: 2000, cd3: 3000 }
const selectedByCd = ref<Record<string, number>>({});

// 설명: 바텀시트 표시 여부
// 기능: 금액 선택 UI 열림/닫힘 제어
const sheetOpen = ref(false);
// 설명: 현재 바텀시트 대상 특약
// 기능: 어떤 특약의 선택지를 보여줄지 결정
// 예시: 사용자가 cd4 행을 누르면 sheetTarget=cd4
const sheetTarget = ref<TreatyConfig | null>(null);

// 설명: 계산 API 최종 응답 데이터판
// 기능: 계산 결과 카드 렌더링용
// 예시: 총가입금액 23000, 월보험료 2760000
const calcResult = ref<CalculateResponse | null>(null);

// 설명: 데이터판 추적 로그 함수
// 기능: 각 단계 입력/출력 상태를 console로 확인
// 예시: calculateRequest(payload), calculateResponse(result) 순서 검증
const logBoard = (label: string, payload: unknown) => {
    console.log(`[PremiumCalc][Board] ${label}`, payload);
};

// 설명: 원본 특약 목록을 그룹별 카드 구조로 변환
// 기능: grp(=groupName) 기준 그룹핑 후 화면 표시용 데이터 생성
// 예시: 암그룹 -> [암보장1, 암보장2, 암보장3]
const groupedByCoverage = computed<GroupedCoverage[]>(() => {
    const map: Record<string, TreatyConfig[]> = {}; // groupName별 임시 버킷
    for (const treaty of treaties.value) {
        if (!map[treaty.groupName]) {
            map[treaty.groupName] = []; // 처음 본 그룹이면 배열 생성
        }
        map[treaty.groupName].push(treaty); // 해당 그룹 배열에 특약 추가
    }
    return Object.keys(map).map((groupName) => ({
        groupName, // 그룹명
        items: map[groupName], // 그룹 소속 특약 리스트
    }));
});

// 설명: 현재 선택된 특약의 가입금액 선택지 목록
// 기능: 바텀시트에서 보여줄 버튼 목록 계산
// 예시: cd1 선택 시 [0, 500, 1000, 1500, 2000, 3000]
const sheetOptions = computed(() => {
    if (!sheetTarget.value) return []; // 타겟이 없으면 선택지 없음
    return sheetTarget.value.selectableJoinAmounts; // 타겟 특약의 허용 선택지 반환
});

// 설명: 특정 특약의 현재 선택 금액 조회 헬퍼
// 기능: selectedByCd 값이 없으면 0으로 안전 반환
// 예시: selectedAmount("cd9") -> 0
const selectedAmount = (cd: string) => selectedByCd.value[cd] ?? 0;

// 설명: 코드(cd)로 특약 설정 객체 찾기
// 기능: 부모특약 검증, 선택지 제어에 공통 사용
// 예시: findTreaty("cd1") -> 암보장1 설정 객체
const findTreaty = (cd: string | null) => {
    if (!cd) return null; // cd가 없으면 조회 대상 없음
    return treaties.value.find((item) => item.cd === cd) || null; // 코드로 특약 1건 조회
};

// 설명: 보장행 자체를 클릭 가능한지 판단
// 기능: 부모특약 미가입이면 자식특약이 "직접 선택" 불가 상태인지 판별
// 예시: cd2.parentCd=cd1, cd1 금액 0이면 true(팝업으로 부모선택 유도)
const isSelectingDisabled = (item: TreatyConfig) => {
    if (!item.parentCd) return false; // 부모가 없으면 항상 선택 가능
    const parent = findTreaty(item.parentCd); // 부모 특약 조회
    if (!parent) return false; // 부모 설정이 비정상적으로 없으면 차단하지 않음
    return selectedAmount(parent.cd) <= 0; // 부모 금액이 0 이하이면 선택 차단
};

// 설명: 바텀시트의 특정 금액 옵션이 선택 가능한지 판단
// 기능: 부모특약 미가입 상태에서는 자식특약의 0 초과 금액 선택 차단
// 예시: parent=0, child option=1000 => disabled(true)
const isAmountDisabled = (item: TreatyConfig | null, amount: number) => {
    if (!item) return true; // 타겟이 없으면 아무 옵션도 선택 불가
    if (!item.parentCd) return false; // 부모 없는 특약은 옵션 모두 가능
    const parent = findTreaty(item.parentCd); // 부모 특약 조회
    if (!parent) return false; // 부모 설정 누락 시 차단하지 않음
    if (selectedAmount(parent.cd) > 0) return false; // 부모 가입됨 -> 자식 옵션 허용
    return amount > 0; // 부모 미가입 -> 0 제외한 옵션만 차단
};

// 설명: 부모특약을 0으로 내렸을 때 하위 자식특약들을 연쇄 초기화
// 기능: 부모-자식 가입규칙 정합성 유지
// 예시: cd4=0 선택 시 cd5, cd6도 자동 0
const resetChildrenAmounts = (parentCd: string) => {
    const childList = treaties.value.filter((item) => item.parentCd === parentCd); // 직계 자식들 조회
    for (const child of childList) {
        selectedByCd.value[child.cd] = 0; // 자식 금액을 0으로 리셋
        resetChildrenAmounts(child.cd); // 손자 이하도 재귀 리셋
    }
};

// 설명: 보장행 클릭 이벤트 핸들러
// 기능: 부모특약 검증 후 바텀시트 열기 또는 오류 안내
// 예시: cd2 클릭 + cd1=0 -> 오류 메시지 출력 후 시트 미오픈
const openAmountSheet = (item: TreatyConfig) => {
  if (isSelectingDisabled(item)) {
    const parent = findTreaty(item.parentCd); // 선택이 필요한 부모 특약 조회
    if (!parent) {
      errorMessage.value = `${item.cd}는 부모특약(${item.parentCd}) 가입 후 선택할 수 있습니다.`; // 부모정보가 없을 때 메시지 안내
      return; // 부모가 없으면 추가 진행 불가
    }
    const moveToParent = window.confirm(
      `${item.coverageName}을(를) 선택하려면 부모특약(${parent.coverageName}) 가입이 필요합니다.\n확인을 누르면 부모 가입금액 선택으로 이동합니다.`
    ); // 자식 단독 선택 시 부모 선택 유도 팝업
    logBoard("selectionBlockedByParentRule", {
      cd: item.cd, // 클릭한 자식 코드
      parentCd: item.parentCd, // 부모 코드
      parentAmount: item.parentCd ? selectedAmount(item.parentCd) : 0, // 현재 부모 금액
      confirmed: moveToParent, // 팝업에서 확인/취소 결과
    });
    if (moveToParent) {
      errorMessage.value = ""; // 확인 시 기존 오류 문구 제거
      sheetTarget.value = parent; // 부모 특약 선택 시트로 타겟 전환
      sheetOpen.value = true; // 부모 가입금액 선택 시트 오픈
      logBoard("sheetOpened(parentForChildRule)", {
        fromChildCd: item.cd, // 자식에서 유입된 코드
        parentCd: parent.cd, // 실제 열린 부모 코드
        selectableJoinAmounts: parent.selectableJoinAmounts, // 부모 선택지
      });
      return; // 부모 시트 오픈 후 종료
    }
    errorMessage.value = `${item.coverageName} 선택을 위해 부모특약(${parent.coverageName}) 가입이 필요합니다.`; // 취소 시 안내 문구 유지
    return; // 취소 시 종료
  }
  errorMessage.value = ""; // 이전 오류 메시지 초기화
    sheetTarget.value = item; // 현재 시트 대상 특약 설정
    sheetOpen.value = true; // 바텀시트 열기
    logBoard("sheetOpened", {
        cd: item.cd, // 대상 코드
        coverageName: item.coverageName, // 보장명
        selectableJoinAmounts: item.selectableJoinAmounts, // 가능한 옵션 리스트
        currentSelectedAmount: selectedAmount(item.cd), // 현재 선택값
    });
};

// 설명: 바텀시트 닫기 이벤트 핸들러
// 기능: 시트 상태 및 타겟 초기화
const closeSheet = () => {
    sheetOpen.value = false; // 시트 닫기
    sheetTarget.value = null; // 대상 초기화
};

// 설명: 바텀시트 금액 선택 이벤트 핸들러
// 기능: 선택 금액 반영 + 부모 0 선택 시 자식 연쇄 0 처리
// 예시: cd1을 0으로 선택하면 cd2/cd3도 0으로 동기화
const selectAmount = (amount: number) => {
    if (!sheetTarget.value) return; // 타겟 없으면 처리 중단
    if (isAmountDisabled(sheetTarget.value, amount)) return; // 룰 위반 옵션이면 처리 중단

    const targetCd = sheetTarget.value.cd; // 현재 선택 대상 코드
    selectedByCd.value[targetCd] = amount; // 선택 금액 반영

    if (amount <= 0) {
        resetChildrenAmounts(targetCd); // 부모를 0으로 내렸다면 하위도 0으로 동기화
    }
    logBoard("selectedByCd(afterSelect)", selectedByCd.value); // 선택 후 데이터판 로그
    closeSheet(); // 선택 완료 후 시트 닫기
};

// 설명: 초기 설정 조회 함수
// 기능: /config API 호출 후 원본 데이터판과 선택 데이터판 초기화
// 예시: 서버 기본값 cd1=1000, cd2=2000을 selectedByCd에 세팅
const loadConfig = async () => {
    loading.value = true; // 로딩 시작
    errorMessage.value = ""; // 오류 초기화
    try {
        const res = await fetch("/api/premium-calculator/config"); // 설정 API 호출
        if (!res.ok) {
            throw new Error("계산기 설정 조회 실패"); // http 오류면 예외 발생
        }
        const data = (await res.json()) as ConfigResponse; // 응답 파싱
        treaties.value = data.treaties; // 원본 데이터판 반영
        logBoard("baseTreaties(config)", data.treaties);

        const nextMap: Record<string, number> = {}; // selectedByCd 초기화용 맵
        for (const treaty of data.treaties) {
            nextMap[treaty.cd] = treaty.defaultJoinAmount; // 각 코드의 기본 가입금액 세팅
        }
        selectedByCd.value = nextMap; // 선택 데이터판 초기 반영
        logBoard("selectedByCd(initialized)", nextMap);
    } catch (err) {
        errorMessage.value = err instanceof Error ? err.message : "알 수 없는 오류"; // 사용자 메시지 세팅
    } finally {
        loading.value = false; // 로딩 종료
    }
};

// 설명: 계산 실행 함수
// 기능: 현재 선택값으로 /calculate API 호출 후 결과/경고/동기화 반영
// 예시: 자식만 선택해도 백엔드가 부모룰 적용 후 0으로 조정하여 반환
const calculatePremium = async () => {
    calculating.value = true; // 계산 시작
    errorMessage.value = ""; // 이전 오류 제거
    try {
        const treatyJoinAmounts = treaties.value.map((item) => ({
            cd: item.cd, // 특약 코드
            joinAmount: selectedAmount(item.cd), // 현재 선택 금액
        }));
        logBoard("calculateRequest(payload)", treatyJoinAmounts);

        debugger
        const res = await fetch("/api/premium-calculator/calculate", {
            method: "POST", // 계산은 POST
            headers: {"Content-Type": "application/json"}, // JSON 요청 헤더
            body: JSON.stringify({treatyJoinAmounts}), // 특약별 가입금액 payload
        });
        if (!res.ok) {
            throw new Error("보험료 계산 API 호출 실패"); // http 오류 처리
        }
        debugger
        calcResult.value = (await res.json()) as CalculateResponse; // 결과 데이터판 반영
        logBoard("calculateResponse(result)", calcResult.value);
        debugger
        const syncedMap: Record<string, number> = {}; // 서버 확정값 동기화 맵
        for (const row of calcResult.value.appliedTreatyJoinAmounts) {
            syncedMap[row.cd] = row.joinAmount; // 서버가 확정한 값 저장
        }
        selectedByCd.value = {...selectedByCd.value, ...syncedMap}; // 화면 상태와 서버 상태 동기화
        logBoard("selectedByCd(syncedFromApi)", selectedByCd.value);
    } catch (err) {
        errorMessage.value = err instanceof Error ? err.message : "알 수 없는 오류"; // 오류 메시지 표시
    } finally {
        calculating.value = false; // 계산 종료
    }
};

// 설명: 상단 대시보드 이동 이벤트
// 기능: 라우터로 메인("/") 이동
const goDashboard = () => {
    router.push("/"); // 메인 페이지로 라우팅
};

// 설명: 페이지 진입 시 자동 초기 로드
// 기능: 사용자 클릭 없이 설정값 즉시 조회
onMounted(() => {
    void loadConfig(); // 진입 즉시 설정 조회 실행
});

// 설명: 그룹핑 결과 뷰모델 변경 감시
// 기능: 데이터판이 어떻게 바뀌는지 디버깅 로그 남김
// 예시: loadConfig 후 groupedByCoverage가 암그룹/사망그룹으로 갱신됨
watch(
    groupedByCoverage,
    (value) => {
        logBoard("groupedByCoverage(viewModel)", value); // 그룹 뷰모델 변화 추적
    },
    {deep: true} // 배열/객체 내부 변경도 감지
);
</script>

<style scoped>
.premium-calc-page {
    padding-bottom: 110px;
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

.group-title {
    font-weight: 900;
    font-size: 18px;
}

.coverage-row {
    width: 100%;
    border: 2px solid rgba(16, 34, 22, 0.2);
    border-radius: 12px;
    background: #fff;
    padding: 10px 12px;
    text-align: left;
    display: flex;
    justify-content: space-between;
    gap: 12px;
    align-items: center;
    cursor: pointer;
}

.coverage-row.blocked {
  border-color: rgba(180, 73, 0, 0.55);
  background: #fff8f1;
}

.coverage-amount {
    font-weight: 900;
    white-space: nowrap;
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

.calc-actions {
    position: sticky;
    bottom: 14px;
    z-index: 10;
}

.calc-actions .button-primary {
    width: 100%;
    font-size: 16px;
    box-shadow: 0 8px 0 rgba(16, 34, 22, 0.2);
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
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 8px;
}

.sheet-option {
    border: 2px solid #102216;
    border-radius: 10px;
    background: #fff;
    padding: 10px 8px;
    font-weight: 700;
}

.sheet-option:disabled {
    opacity: 0.45;
}

@media (max-width: 720px) {
    .sheet-options {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .summary-grid {
        grid-template-columns: 1fr;
    }
}
</style>
