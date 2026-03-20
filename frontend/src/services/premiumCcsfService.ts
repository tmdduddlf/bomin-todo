// Vue에서 ref, computed, proxyRefs를 가져온다.
// ref는 원천 반응형 값 선언에 쓰고, computed는 파생값 계산에 쓰고, proxyRefs는 뷰에서 .value 없이 쓰기 위해 쓴다.
import { computed, proxyRefs, ref } from "vue";

// lodash는 안전한 값 접근과 복제, 배열/객체 처리에 넓게 사용한다.
import _ from "lodash";

// API_BASE는 백엔드 주소가 따로 있을 때 붙이기 위한 값이다.
import { API_BASE } from "../api";

// API_BASE가 있으면 백엔드 절대경로를 붙인다.
// API_BASE가 없으면 현재 오리진 기준 상대경로를 그대로 사용한다.
const buildApiUrl = (path: string) => (API_BASE ? `${API_BASE}${path}` : path);

// 화면과 백엔드가 공통으로 이해하는 특약 코드 목록이다.
// 이 순서를 고정해두면 treatyRequestList를 만들 때 항상 같은 순서로 payload를 만들 수 있다.
const TREATY_CODES = ["treatyCd1", "treatyCd2", "treatyCd3", "treatyCd4", "treatyCd5", "treatyCd6", "treatyCd7", "treatyCd8"];

// 여기부터 이 서비스가 쓰는 반응형 값들을 한곳에 모아둔다.
// 요청하신 방향대로 내부 TS 로직에서는 planTabList.value[0] 같은 방식으로 직접 읽고 쓴다.

// ui는 로딩/에러/저장 timestamp처럼 화면의 제어 상태를 담는다.
const ui = ref({
  // 첫 진입 로딩 여부다.
  loading: false,
  // 재계산 로딩 여부다.
  recalculating: false,
  // 사용자에게 보여줄 에러 문구다.
  errorMessage: "",
  // 마지막 single 저장 시 서버가 돌려준 timestamp다.
  lastSavedTimestamp: null as number | null,
});

// 현재 화면이 CC 탭인지 SF 탭인지 나타낸다.
const selectedPackageTab = ref("cc");

// 현재 선택된 추천팩 인덱스다.
// 추천팩과 딱 맞지 않으면 null일 수 있다.
const selectedCcIndex = ref<number | null>(null);

// 화면이 알고 있는 추천팩 목록이다.
const ccPresetList = ref<Array<Record<string, any>>>([]);

// 보험료 계산 API 호출 직전에 최종 payload를 담아둘 반응형 변수다.
const basInpt = ref<Record<string, any>>({});

// 현재 화면이 관리하는 원천 계산 결과 배열이다.
// 0번은 CC 탭, 1번은 SF 탭으로 고정해서 쓴다.
const planTabList = ref<Array<Record<string, any> | null>>([null, null]);

// 화면이 실제 렌더링에 사용하는 가공 데이터다.
const tabCustomInfo = ref<Record<string, any>>({});

// synchronize가 파라미터 없이 동작하도록 최근 동기화 이유를 저장한다.
const syncReason = ref("");

// synchronize가 파라미터 없이 동작하도록 최근 동기화 부가정보를 저장한다.
const syncExtra = ref<Record<string, any>>({});

// synchronize가 첫 계산 응답을 CC/SF 양쪽 캐시에 모두 심을지 여부를 저장한다.
const syncSeedBoth = ref(false);

// 드롭다운에서 공통으로 쓸 허용 가입금액 선택지다.
const amountOptions = ref([0, 500, 1000, 1500, 2000]);

// 섹션 스위치를 껐다 켤 때 이전 값을 복원하기 위한 메모 저장소다.
const sectionMemory = ref<Record<string, any>>({});

// tabCustomInfo가 비어있을 때 자식 컴포넌트가 안전하게 렌더링되도록 기본 구조를 만든다.
function createEmptyTabCustomInfo() {
  // summary는 보험료 요약 카드용 데이터다.
  // packages와 packageInfo는 상단 탭/카드용 데이터다.
  // sections는 하위 보장항목 렌더링용 그룹 데이터다.
  return {
    summary: {},
    packages: [],
    packageInfo: {},
    sections: [],
  };
}

// 추천팩을 짧게 정의하기 위해 공통 기본 입력값 위에 override를 덮는 함수를 만든다.
function buildPresetInput(overrides: Record<string, any>) {
  // baseInput은 추천팩 미지정 특약에 들어갈 기본 금액이다.
  const baseInput = {
    // 일반암 기본값.
    treatyCd1: 1500,
    // 고액암 기본값.
    treatyCd2: 1000,
    // 소액암 기본값.
    treatyCd3: 500,
    // 뇌혈관 기본값.
    treatyCd4: 1500,
    // 허혈성 심장질환 기본값.
    treatyCd5: 1000,
    // 질병 수술비 기본값.
    treatyCd6: 1000,
    // 간병인 사용 기본값.
    treatyCd7: 500,
    // 입원일당 기본값.
    treatyCd8: 500,
  };

  // baseInput 위에 override를 덮어서 최종 preset input을 만든다.
  return {
    ...baseInput,
    ...overrides,
  };
}

// 전체 상태를 초기값으로 되돌린다.
// board 객체를 없앴기 때문에 각 ref.value를 직접 재설정한다.
function resetState() {
  // ui 상태를 초기화한다.
  ui.value = {
    // 로딩은 꺼진 상태로 시작한다.
    loading: false,
    // 재계산 로딩도 꺼진 상태로 시작한다.
    recalculating: false,
    // 에러 문구는 빈 문자열로 만든다.
    errorMessage: "",
    // 마지막 저장 timestamp도 비운다.
    lastSavedTimestamp: null,
  };

  // 기본 탭은 CC다.
  selectedPackageTab.value = "cc";

  // 추천팩 선택 인덱스는 아직 없다고 본다.
  selectedCcIndex.value = null;

  // 추천팩 목록은 비워둔다.
  ccPresetList.value = [];

  // 마지막 API payload도 비운다.
  basInpt.value = {};

  // 현재 화면 원천 결과는 CC/SF 두 칸짜리 배열로 비운다.
  planTabList.value = [null, null];

  // 화면용 가공 데이터도 초기 구조로 되돌린다.
  tabCustomInfo.value = createEmptyTabCustomInfo();

  // 마지막 synchronize reason을 비운다.
  syncReason.value = "";

  // 마지막 synchronize extra를 비운다.
  syncExtra.value = {};

  // seedBoth 플래그를 끈다.
  syncSeedBoth.value = false;

  // 가입금액 선택지는 기본 목록으로 되돌린다.
  amountOptions.value = [0, 500, 1000, 1500, 2000];

  // 섹션 복원 메모도 비운다.
  sectionMemory.value = {};
}

// CC 추천팩 세 가지를 화면 기준으로 정의한다.
function buildCcPresetList() {
  return [
    {
      // 추천팩 내부 코드다.
      ccCode: "cc-0",
      // 화면에 보일 이름이다.
      ccName: "암 든든형",
      // 카드에 보일 배지다.
      badge: "CC 01",
      // 이 추천팩을 눌렀을 때 재계산에 사용할 기준 input이다.
      inputObj: buildPresetInput({
        // 일반암은 500.
        treatyCd1: 500,
        // 고액암은 500.
        treatyCd2: 500,
        // 소액암은 500.
        treatyCd3: 500,
        // 뇌혈관은 1000.
        treatyCd4: 1000,
      }),
    },
    {
      // 두 번째 추천팩 코드다.
      ccCode: "cc-1",
      // 두 번째 추천팩 이름이다.
      ccName: "표준 균형형",
      // 두 번째 배지다.
      badge: "CC 02",
      // 두 번째 추천팩 계산 기준이다.
      inputObj: buildPresetInput({
        // 일반암은 1000.
        treatyCd1: 1000,
        // 고액암은 1000.
        treatyCd2: 1000,
        // 소액암은 1000.
        treatyCd3: 1000,
      }),
    },
    {
      // 세 번째 추천팩 코드다.
      ccCode: "cc-2",
      // 세 번째 추천팩 이름이다.
      ccName: "집중 보장형",
      // 세 번째 배지다.
      badge: "CC 03",
      // 세 번째 추천팩 계산 기준이다.
      inputObj: buildPresetInput({
        // 일반암은 1500.
        treatyCd1: 1500,
        // 고액암은 1500.
        treatyCd2: 1500,
        // 소액암은 1500.
        treatyCd3: 1500,
        // 뇌혈관은 2000.
        treatyCd4: 2000,
        // 허혈성 심장질환은 1500.
        treatyCd5: 1500,
        // 질병 수술비는 1500.
        treatyCd6: 1500,
        // 간병인 사용은 1000.
        treatyCd7: 1000,
      }),
    },
  ];
}

// 공통 POST 유틸이다.
// 모든 계산 API 호출은 이 함수 하나를 거쳐간다.
async function postJson(path: string, body: Record<string, any>) {
  // fetch 응답을 받는다.
  const response = await fetch(buildApiUrl(path), {
    // 요청 메서드는 POST다.
    method: "POST",
    // JSON body를 보내므로 Content-Type을 지정한다.
    headers: {
      "Content-Type": "application/json",
    },
    // body는 JSON 문자열로 변환해서 보낸다.
    body: JSON.stringify(body || {}),
  });

  // 실패 응답이면 에러를 던진다.
  if (!response.ok) {
    throw new Error(`CC/SF API 호출 실패: ${path}`);
  }

  // 성공하면 JSON을 파싱해서 반환한다.
  return await response.json();
}

// 보험료 계산 API payload를 basInpt에 넣는다.
// 이렇게 해두면 "무슨 payload로 호출했는지"를 항상 반응형 상태에서 볼 수 있다.
function setBasInpt(nextPayload: Record<string, any>) {
  // 안전하게 깊은 복사를 한 뒤 basInpt.value에 넣는다.
  basInpt.value = _.cloneDeep(nextPayload || {});

  // 방금 세팅한 값을 그대로 반환해서 postJson에 바로 넘길 수 있게 한다.
  return basInpt.value;
}

// selectedPackageTab 값은 cc 또는 sf만 허용한다.
function normalizePackageTab(tabLike?: string) {
  // sf가 아니면 전부 cc로 본다.
  return tabLike === "sf" ? "sf" : "cc";
}

// 탭 문자열을 planTabList 인덱스로 바꾼다.
function getPlanIndex(packageTab: string) {
  // cc는 0번, sf는 1번으로 고정한다.
  return normalizePackageTab(packageTab) === "sf" ? 1 : 0;
}

// 추천 카드에 보여줄 요약 문구를 만든다.
function getPresetSummaryText(preset: Record<string, any>) {
  // 일반암 금액을 꺼낸다.
  const generalCancer = Number(_.get(preset, "inputObj.treatyCd1", 0));
  // 고액암 금액을 꺼낸다.
  const majorCancer = Number(_.get(preset, "inputObj.treatyCd2", 0));
  // 소액암 금액을 꺼낸다.
  const smallCancer = Number(_.get(preset, "inputObj.treatyCd3", 0));

  // 카드에 간단히 보여줄 문자열을 반환한다.
  return `일반암 ${generalCancer} / 고액암 ${majorCancer} / 소액암 ${smallCancer}`;
}

// 상단 추천 카드 렌더링용 배열을 만든다.
function buildPackageCards() {
  // 현재 추천 preset 배열을 순회해서 카드용 최소 정보만 뽑아낸다.
  return _.map(ccPresetList.value, (preset: Record<string, any>, index: number) => ({
    // 카드가 참조할 인덱스다.
    ccIndex: index,
    // 카드 제목이다.
    planName: _.get(preset, "ccName", `추천 패키지 ${index + 1}`),
    // 카드 배지다.
    badge: _.get(preset, "badge", "추천"),
    // 카드 하단 요약 문구다.
    summaryText: getPresetSummaryText(preset),
  }));
}

// planTabList 슬롯 세팅 로그에 넣을 한 줄 요약 데이터를 만든다.
function buildPlanSlotLogRow(packageTab: string, reason: string, planLike: Record<string, any> | null, extra?: Record<string, any>) {
  return {
    // 어떤 탭 슬롯인지 보여준다.
    planSlot: normalizePackageTab(packageTab).toUpperCase(),
    // 왜 이 로그가 찍혔는지 보여준다.
    reason,
    // 현재 탭 상태를 같이 남긴다.
    selectedPackageTab: selectedPackageTab.value,
    // 현재 추천 인덱스도 같이 남긴다.
    selectedCcIndex: selectedCcIndex.value,
    // 현재 plan key를 남긴다.
    planKey: _.get(planLike, "planKey", "-"),
    // 현재 plan name을 남긴다.
    planName: _.get(planLike, "planName", "-"),
    // 현재 계산 종류(template/compound/single)를 남긴다.
    calcPlanType: _.get(planLike, "planType", "-"),
    // 월 보험료를 숫자로 남긴다.
    monthlyPremium: Number(_.get(planLike, "premiumSummary.monthlyPremium", 0)),
    // 총 가입금액을 숫자로 남긴다.
    totalJoinAmount: Number(_.get(planLike, "premiumSummary.totalJoinAmount", 0)),
    // 특약 개수도 남긴다.
    treatyCount: _.size(_.get(planLike, "treatyList", [])),
    // extra에서 의미 있는 것만 같이 붙인다.
    ..._.pick(extra || {}, ["timestamp", "sectionKey", "treatyCd", "nextAmount", "enabled", "planType"]),
  };
}

// planTabList 특정 슬롯이 바뀔 때 브라우저 콘솔에 자세히 남긴다.
function logPlanSlotSet(packageTab: string, reason: string, planLike: Record<string, any> | null, extra?: Record<string, any>) {
  // 콘솔이 없는 환경에서는 아무것도 하지 않는다.
  if (typeof console === "undefined") {
    return;
  }

  // 호출 스택도 같이 남겨서 실제 call path를 추적할 수 있게 한다.
  const stack = typeof Error === "function" ? new Error(`[premium-ccsf] ${normalizePackageTab(packageTab).toUpperCase()} slot set :: ${reason}`).stack : "";

  // 특약별 요약 테이블용 row를 만든다.
  const treatyRows = _.map(_.get(planLike, "treatyList", []), (treaty: Record<string, any>) => ({
    // 특약 코드다.
    treatyCd: _.get(treaty, "treatyCd"),
    // 현재 가입금액이다.
    joinAmount: Number(_.get(treaty, "joinAmount", 0)),
    // 속한 그룹명이다.
    groupName: _.get(treaty, "groupName"),
  }));

  // 로그 그룹을 접힌 상태로 연다.
  console.groupCollapsed(`[premium-ccsf] ${normalizePackageTab(packageTab).toUpperCase()} slot set :: ${reason}`);
  // 핵심 요약 한 줄을 표로 찍는다.
  console.table([buildPlanSlotLogRow(packageTab, reason, planLike, extra)]);
  // inputObj 전체를 찍는다.
  console.log("inputObj", _.get(planLike, "inputObj", {}));
  // 특약별 현황을 표로 찍는다.
  console.table(treatyRows);
  // 스택이 있으면 같이 찍는다.
  if (stack) {
    console.log("callStack\n" + stack);
  }
  // 부가정보가 비어있지 않으면 같이 찍는다.
  if (!_.isEmpty(extra)) {
    console.log("extra", extra);
  }
  // 로그 그룹을 닫는다.
  console.groupEnd();
}

// plan 객체에서 특약별 현재 가입금액만 뽑아낸다.
function buildTreatyValueMap(planLike: Record<string, any> | null) {
  // treatyList가 있으면 그 값을 기준으로 map을 만든다.
  const fromTreatyList = _.reduce(
    _.get(planLike, "treatyList", []),
    (result, treaty: Record<string, any>) => {
      // 특약 코드를 문자열로 만든다.
      const treatyCd = String(_.get(treaty, "treatyCd", ""));
      // 코드가 있으면 결과 map에 넣는다.
      if (treatyCd) {
        result[treatyCd] = Number(_.get(treaty, "joinAmount", 0));
      }
      // 누적 결과를 반환한다.
      return result;
    },
    {} as Record<string, any>,
  );

  // treatyList 기반 값이 비어있지 않으면 그 값을 우선 사용한다.
  if (!_.isEmpty(fromTreatyList)) {
    return fromTreatyList;
  }

  // treatyList가 없으면 inputObj에서 특약 코드만 뽑아 map을 만든다.
  return _.reduce(
    TREATY_CODES,
    (result, treatyCd) => {
      // 해당 특약 금액을 result에 넣는다.
      result[treatyCd] = Number(_.get(planLike, ["inputObj", treatyCd], 0));
      // 누적 결과를 반환한다.
      return result;
    },
    {} as Record<string, any>,
  );
}

// 현재 plan이 어떤 추천팩과 같은지 계산한다.
function resolveSelectedCcIndex(planLike: Record<string, any> | null, packageTab: string) {
  // 서버가 명시적으로 selectedCcIndex를 내려줬으면 먼저 본다.
  const explicitIndex = _.get(planLike, "inputObj.selectedCcIndex");

  // 유효한 숫자면 그 값을 바로 사용한다.
  if (_.isNumber(explicitIndex) && explicitIndex >= 0) {
    return Number(explicitIndex);
  }

  // 현재 탭이 CC가 아니면 기존 selectedCcIndex를 유지한다.
  if (packageTab !== "cc") {
    return selectedCcIndex.value;
  }

  // 현재 plan의 특약 금액 map을 만든다.
  const valueMap = buildTreatyValueMap(planLike);

  // 각 추천팩과 모든 특약 금액이 일치하는지 비교한다.
  const matchedIndex = _.findIndex(ccPresetList.value, (preset: Record<string, any>) => _.every(TREATY_CODES, (treatyCd) => {
    // 각 특약 금액이 현재 plan과 preset에서 같은지 본다.
    return Number(_.get(preset, ["inputObj", treatyCd], 0)) === Number(_.get(valueMap, treatyCd, 0));
  }));

  // 하나라도 맞으면 그 index를, 아니면 null을 반환한다.
  return matchedIndex >= 0 ? matchedIndex : null;
}

// 서버 원천 plan을 실제 화면용 tabCustomInfo로 가공한다.
function buildTabCustomInfo(planLike: Record<string, any> | null) {
  // 서버가 내려준 tabCustomInfo가 있으면 복제해서 시작하고, 없으면 빈 구조에서 시작한다.
  const nextTabCustomInfo = _.cloneDeep(_.get(planLike, "tabCustomInfo", createEmptyTabCustomInfo()));

  // 상단 추천 카드 목록을 세팅한다.
  _.set(nextTabCustomInfo, "packages", buildPackageCards());
  // 현재 탭 상태를 packageInfo에 세팅한다.
  _.set(nextTabCustomInfo, "packageInfo.selectedPackageTab", _.get(planLike, "inputObj.selectedPackageTab", selectedPackageTab.value));
  // 현재 추천 인덱스를 packageInfo에 세팅한다.
  _.set(nextTabCustomInfo, "packageInfo.selectedCcIndex", _.get(planLike, "inputObj.selectedCcIndex", selectedCcIndex.value));
  // 카드 목록도 packageInfo 안에 같이 넣는다.
  _.set(nextTabCustomInfo, "packageInfo.packageCards", buildPackageCards());
  // summary에 plan 이름을 넣는다.
  _.set(nextTabCustomInfo, "summary.planName", _.get(planLike, "planName", ""));
  // summary에 현재 탭 상태를 넣는다.
  _.set(nextTabCustomInfo, "summary.selectedPackageTab", _.get(planLike, "inputObj.selectedPackageTab", selectedPackageTab.value));
  // summary에 현재 추천 인덱스를 넣는다.
  _.set(nextTabCustomInfo, "summary.selectedCcIndex", _.get(planLike, "inputObj.selectedCcIndex", selectedCcIndex.value));

  // 완성된 화면용 가공 데이터를 반환한다.
  return nextTabCustomInfo;
}

// 서버 응답 plan에 화면 상태 표식을 덧붙인다.
function decoratePlan(planLike: Record<string, any> | null, packageTab: string, ccIndex: number | null) {
  // 원천 plan이 없으면 null을 그대로 반환한다.
  if (!planLike) {
    return null;
  }

  // 원본 훼손을 막기 위해 깊은 복사본으로 작업한다.
  const plan = _.cloneDeep(planLike);
  // inputObj에 현재 탭 표식을 새긴다.
  _.set(plan, "inputObj.selectedPackageTab", packageTab);
  // inputObj에 현재 추천 인덱스 표식을 새긴다.
  _.set(plan, "inputObj.selectedCcIndex", ccIndex);
  // 현재 상태에 맞는 tabCustomInfo를 다시 만든다.
  _.set(plan, "tabCustomInfo", buildTabCustomInfo(plan));
  // 꾸민 plan을 반환한다.
  return plan;
}

// planTabList의 특정 탭 슬롯에 원천 plan을 저장한다.
function setPlanByTab(packageTab: string, planLike: Record<string, any> | null, reason: string, extra?: Record<string, any>) {
  // 탭 문자열로 저장 인덱스를 계산한다.
  const planIndex = getPlanIndex(packageTab);
  // planTabList는 항상 2칸 배열을 유지해야 하므로 복제본에서 작업한다.
  const nextPlanTabList = _.times(2, (index) => _.cloneDeep(_.get(planTabList.value, index, null)));
  // 해당 슬롯에만 새 plan을 넣는다.
  nextPlanTabList[planIndex] = planLike ? _.cloneDeep(planLike) : null;
  // 완성된 2칸 배열을 다시 저장한다.
  planTabList.value = nextPlanTabList;
  // 어떤 슬롯이 바뀌었는지 로그를 남긴다.
  logPlanSlotSet(packageTab, reason, planLike, {
    planIndex,
    ...extra,
  });
  // 방금 저장한 슬롯 값을 반환한다.
  return _.get(planTabList.value, planIndex, null);
}

// 현재 선택 탭 기준 화면 렌더링 데이터를 다시 만든다.
function refreshCurrentTabCustomInfo() {
  // 현재 선택 탭의 원천 plan을 읽는다.
  const currentPlan = _.get(planTabList.value, getPlanIndex(selectedPackageTab.value), null);
  // 그 plan 기준으로 tabCustomInfo를 다시 만든다.
  tabCustomInfo.value = buildTabCustomInfo(currentPlan);
  // 현재 선택 탭 plan을 반환한다.
  return currentPlan;
}

// synchronize가 파라미터 없이 동작하도록 최근 동기화 상황을 저장한다.
function setSyncContext(reason: string, extra?: Record<string, any>, seedBoth = false) {
  // 동기화 이유를 저장한다.
  syncReason.value = reason;
  // 부가 메타를 깊은 복사해서 저장한다.
  syncExtra.value = _.cloneDeep(extra || {});
  // 첫 계산 응답을 양쪽 캐시에 모두 심을지 여부를 저장한다.
  syncSeedBoth.value = seedBoth;
}

// 계산 API 응답을 현재 선택 탭 슬롯에 넣고 synchronize를 호출한다.
function applyCalculationResponse(response: Record<string, any>, reason: string, extra?: Record<string, any>, seedBoth = false) {
  // 서버가 내려준 amountOptions를 저장한다.
  amountOptions.value = _.get(response, "amountOptions", [0, 500, 1000, 1500, 2000]);
  // 마지막 저장 timestamp를 저장한다.
  ui.value.lastSavedTimestamp = Number(_.get(response, "savedTimestamp", 0)) || null;
  // 응답 첫 plan을 꺼낸다.
  const responsePlan = _.cloneDeep(_.get(response, ["planTabList", 0], null));
  // 응답 plan 기준 현재 선택 탭을 먼저 맞춘다.
  selectedPackageTab.value = normalizePackageTab(_.get(responsePlan, "inputObj.selectedPackageTab", selectedPackageTab.value));
  // 현재 선택 탭 슬롯에 응답 plan을 넣는다.
  setPlanByTab(selectedPackageTab.value, responsePlan, `${reason}:response`, extra);
  // synchronize가 읽을 컨텍스트를 저장한다.
  setSyncContext(reason, extra, seedBoth);
  // 실제 동기화를 실행한다.
  return synchronize();
}

// 현재 화면 원천 데이터 getter다.
function getCurrentPlan() {
  return _.get(planTabList.value, getPlanIndex(selectedPackageTab.value), null);
}

// 서버 재계산 전, 화면에서 즉시 보이게 할 로컬 정규화 함수다.
function normalizePlanLocally(planLike: Record<string, any>) {
  // 원본 훼손을 막기 위해 복제본으로 작업한다.
  const plan = _.cloneDeep(planLike);
  // inputObj도 별도로 복제한다.
  const inputObj = _.cloneDeep(_.get(plan, "inputObj", {}));
  // treatyList를 꺼낸다.
  const treatyList = _.get(plan, "treatyList", []);

  // 모든 특약을 순회한다.
  _.forEach(treatyList, (treaty: Record<string, any>) => {
    // 현재 특약 코드다.
    const treatyCd = _.get(treaty, "treatyCd");
    // 현재 특약의 기본 가입금액이다.
    const defaultJoinAmount = Number(_.get(treaty, "defaultJoinAmount", 0));
    // inputObj에 있으면 그 값을 쓰고, 없으면 기본값을 쓴다.
    let joinAmount = Number(_.get(inputObj, treatyCd, defaultJoinAmount));

    // 허용 옵션 밖의 값이면 가장 가까운 아래쪽 옵션으로 보정한다.
    if (!_.includes(_.get(treaty, "selectableJoinAmounts", []), joinAmount)) {
      joinAmount = Number(_.last(_.filter(_.get(treaty, "selectableJoinAmounts", []), (value) => Number(value) <= joinAmount)) ?? 0);
    }

    // 부모 특약 코드가 있는지 본다.
    const parentTreatyCd = _.get(treaty, "parentTreatyCd");

    // 부모가 0이면 자식도 0으로 강제한다.
    if (parentTreatyCd && Number(_.get(inputObj, parentTreatyCd, 0)) <= 0) {
      joinAmount = 0;
      _.set(inputObj, treatyCd, 0);
    }

    // treatyList 안의 joinAmount를 갱신한다.
    _.set(treaty, "joinAmount", joinAmount);
    // inputObj 안의 금액도 같은 값으로 맞춘다.
    _.set(inputObj, treatyCd, joinAmount);
  });

  // 보정된 inputObj를 다시 plan에 넣는다.
  _.set(plan, "inputObj", inputObj);

  // 섹션별 enabled 상태도 다시 계산한다.
  _.forEach(_.get(plan, "tabCustomInfo.sections", []), (section: Record<string, any>) => {
    // 섹션 내에 양수 가입금액이 하나라도 있는지 추적한다.
    let hasPositive = false;

    // 섹션 안의 모든 아이템을 순회한다.
    _.forEach(_.get(section, "items", []), (item: Record<string, any>) => {
      // 현재 아이템 값은 inputObj에서 다시 읽는다.
      const value = Number(_.get(inputObj, _.get(item, "cd"), 0));
      // 아이템 value를 갱신한다.
      _.set(item, "value", value);
      // 양수 값이 있으면 섹션을 enabled로 본다.
      if (value > 0) {
        hasPositive = true;
      }
    });

    // 섹션 enabled를 갱신한다.
    _.set(section, "enabled", hasPositive);
  });

  // 로컬 보정이 끝난 plan을 반환한다.
  return plan;
}

// 섹션을 끌 때 나중에 복원할 값을 sectionMemory에 저장한다.
function rememberSection(sectionKey: string, items: Array<Record<string, any>>) {
  // 섹션 아이템 배열을 순회해 양수 값만 저장한다.
  const memory = _.reduce(
    items,
    (result, item) => {
      // 아이템 코드다.
      const cd = String(_.get(item, "cd", ""));
      // 아이템 값이다.
      const value = Number(_.get(item, "value", 0));
      // 코드가 있고 값이 양수면 메모에 넣는다.
      if (cd && value > 0) {
        result[cd] = value;
      }
      // 누적 결과를 반환한다.
      return result;
    },
    {} as Record<string, any>,
  );

  // 기존 메모를 보존하면서 해당 섹션 메모만 덮어쓴다.
  sectionMemory.value = {
    ...sectionMemory.value,
    [sectionKey]: memory,
  };
}

// 섹션을 다시 켤 때 복원할 기준값을 찾는다.
function getSourceSectionValues(sectionKey: string) {
  // 먼저 사용자 메모를 본다.
  const memory = _.get(sectionMemory.value, sectionKey, null);

  // 메모가 있으면 그 값을 그대로 반환한다.
  if (!_.isEmpty(memory)) {
    return memory;
  }

  // 메모가 없으면 CC 슬롯(planTabList[0])에 있는 원본 section을 찾는다.
  const sourceSection = _.find(_.get(buildTabCustomInfo(_.get(planTabList.value, 0, null)), "sections", []), (section) => _.get(section, "sectionKey") === sectionKey);

  // sourceSection의 아이템 값을 코드별 map으로 바꾼다.
  return _.reduce(
    _.get(sourceSection, "items", []),
    (result, item) => {
      // 아이템 코드를 꺼낸다.
      const cd = _.get(item, "cd");
      // 코드가 있으면 결과에 넣는다.
      if (cd) {
        result[cd] = Number(_.get(item, "value", 0));
      }
      // 누적 결과를 반환한다.
      return result;
    },
    {} as Record<string, any>,
  );
}

// inputObj를 API 계약용 treatyRequestList로 바꾼다.
function buildTreatyRequestListFromInputObj(inputObj: Record<string, any>) {
  // 고정된 특약 코드 목록 순서대로 id/joinAmount 객체를 만든다.
  return _.map(TREATY_CODES, (treatyCd) => ({
    // API가 기대하는 특약 코드 key다.
    id: treatyCd,
    // 화면은 만원 단위이므로 API 예시에 맞춰 원 단위로 바꾼다.
    joinAmount: Number(_.get(inputObj, treatyCd, 0)) * 10000,
  }));
}

// 현재 plan에서 treatyRequestList를 만드는 얇은 래퍼다.
function buildTreatyRequestListFromPlan(planLike: Record<string, any> | null) {
  // plan의 inputObj를 꺼낸다.
  const inputObj = _.get(planLike, "inputObj", {});
  // inputObj 기반 treatyRequestList를 만든다.
  return buildTreatyRequestListFromInputObj(inputObj);
}

// 이 서비스의 핵심 동기화 함수다.
// 파라미터 없이 현재 ref 상태만 읽어 전체 반응형 상태를 다시 맞춘다.
function synchronize() {
  // 현재 선택 탭 슬롯의 원천 plan을 읽는다.
  const planLike = _.get(planTabList.value, getPlanIndex(selectedPackageTab.value), null);
  // 최근 저장한 sync reason을 읽는다.
  const reason = syncReason.value || "sync";
  // 최근 저장한 sync extra를 읽는다.
  const extra = syncExtra.value || {};
  // seedBoth 플래그를 boolean으로 읽는다.
  const seedBoth = Boolean(syncSeedBoth.value);

  // 원천 plan이 없으면 화면과 가공 데이터를 빈 상태로 정리한다.
  if (!planLike) {
    planTabList.value = [_.get(planTabList.value, 0, null), _.get(planTabList.value, 1, null)];
    tabCustomInfo.value = createEmptyTabCustomInfo();
    return null;
  }

  // 현재 plan inputObj에서 selectedPackageTab을 읽어 보정한다.
  const packageTab = normalizePackageTab(_.get(planLike, "inputObj.selectedPackageTab", selectedPackageTab.value));
  // 현재 plan이 어떤 추천팩과 같은지 계산한다.
  const ccIndex = resolveSelectedCcIndex(planLike, packageTab);

  // 전역 선택 탭 상태를 갱신한다.
  selectedPackageTab.value = packageTab;
  // 전역 선택 추천 인덱스를 갱신한다.
  selectedCcIndex.value = ccIndex;

  // 현재 상태 표식을 새긴 plan을 만든다.
  const currentPlan = decoratePlan(planLike, packageTab, ccIndex);
  // 현재 탭 슬롯에 장식된 plan을 다시 저장한다.
  setPlanByTab(packageTab, currentPlan, reason, extra);

  // 첫 계산처럼 seedBoth가 켜져 있으면 CC/SF 양쪽 캐시에 모두 같은 계산 원천을 심어둔다.
  if (seedBoth) {
    // CC 탭 표식을 단 plan을 만든다.
    const seededCcPlan = decoratePlan(currentPlan, "cc", ccIndex);
    // SF 탭 표식을 단 plan을 만든다.
    const seededSfPlan = decoratePlan(currentPlan, "sf", ccIndex);
    // CC 슬롯에 저장한다.
    setPlanByTab("cc", seededCcPlan, `${reason}:seed-cc`, extra);
    // SF 슬롯에 저장한다.
    setPlanByTab("sf", seededSfPlan, `${reason}:seed-sf`, extra);
  }

  // 마지막에 현재 선택 탭 기준 화면용 가공 데이터를 다시 만든다.
  refreshCurrentTabCustomInfo();

  // 동기화가 끝난 현재 plan을 반환한다.
  return currentPlan;
}

// 뷰에서 바로 읽을 파생 상태들이다.
// 이 값들은 원천 ref를 기반으로 자동 재계산된다.

// 현재 탭이 CC인지 여부다.
const isCcTab = computed(() => selectedPackageTab.value === "cc");

// 현재 화면 plan이다.
const currentPlan = computed(() => _.get(planTabList.value, getPlanIndex(selectedPackageTab.value), null));

// 상단 카드용 파생 배열이다.
const packageCards = computed(() => buildPackageCards());

// 실제 화면에서 호출할 함수 묶음이다.
const tools = {
  // 현재 화면 plan getter를 그대로 노출한다.
  getCurrentPlan,

  // 첫 진입 함수다.
  // timestamp가 있으면 compound, 없으면 template 계산을 호출한다.
  async boot(routeQuery?: Record<string, any>) {
    // 모든 상태를 초기화한다.
    resetState();
    // 로딩을 켠다.
    ui.value.loading = true;
    // 에러를 비운다.
    ui.value.errorMessage = "";
    // 추천팩 목록을 만든다.
    ccPresetList.value = buildCcPresetList();

    try {
      // route query에서 timestamp raw 값을 꺼낸다.
      const rawTimestamp = _.get(routeQuery, "timestamp");
      // 배열일 수도 있어서 first 처리 후 숫자로 변환한다.
      const timestamp = _.isArray(rawTimestamp) ? Number(_.first(rawTimestamp)) : Number(rawTimestamp);
      // 유효한 timestamp인지 여부를 계산한다.
      const hasTimestamp = Number.isFinite(timestamp) && timestamp > 0;

      // 첫 진입 기본 탭은 CC로 잡아둔다.
      selectedPackageTab.value = "cc";
      // 첫 진입 기본 추천 인덱스는 없다.
      selectedCcIndex.value = null;

      // basInpt를 먼저 세팅한 뒤 그 payload로 계산 API를 호출한다.
      const response = await postJson("/api/premium-ccsf/calculate", setBasInpt({
        // timestamp가 있으면 compound다.
        planType: hasTimestamp ? "compound" : "template",
        // timestamp가 없으면 null을 보낸다.
        timestamp: hasTimestamp ? timestamp : null,
        // 현재 선택 탭 상태를 payload에 같이 싣는다.
        selectedPackageTab: selectedPackageTab.value,
        // 현재 추천 인덱스도 payload에 같이 싣는다.
        selectedCcIndex: selectedCcIndex.value,
        // template/compound 첫 진입에서는 treatyRequestList를 비워 보낸다.
        treatyRequestList: [],
      }));

      // 응답을 planTabList에 넣고 synchronize를 돌린다.
      applyCalculationResponse(
        response,
        // reason은 compound 또는 template로 구분한다.
        hasTimestamp ? "boot:compound" : "boot:template",
        {
          // 어떤 timestamp였는지 extra에 남긴다.
          timestamp: hasTimestamp ? timestamp : null,
          // 서버가 내려준 planType도 extra에 남긴다.
          planType: _.get(response, ["planTabList", 0, "planType"]),
        },
        // 첫 계산 응답이므로 CC/SF 양쪽 캐시에 모두 심는다.
        true,
      );
    } catch (error) {
      // 에러가 나면 사용자에게 보여줄 문구를 저장한다.
      ui.value.errorMessage = error instanceof Error ? error.message : "CC/SF 화면을 불러오지 못했습니다.";
    } finally {
      // 로딩은 항상 끈다.
      ui.value.loading = false;
    }
  },

  // 추천 카드 클릭 함수다.
  async selectCcPlan(ccIndex: number) {
    // 이미 같은 CC가 선택돼 있고 CC 슬롯 데이터가 있으면 재호출 없이 화면만 다시 맞춘다.
    if (selectedPackageTab.value === "cc" && selectedCcIndex.value === ccIndex && _.get(planTabList.value, 0, null)) {
      setSyncContext("cc:restore-slot", {
        planIndex: 0,
      });
      synchronize();
      return;
    }

    // 재계산 로딩을 켠다.
    ui.value.recalculating = true;
    // 에러 문구를 비운다.
    ui.value.errorMessage = "";

    try {
      // 선택한 추천팩 preset을 찾는다.
      const preset = _.get(ccPresetList.value, ccIndex, null);
      // preset이 없으면 그냥 끝낸다.
      if (!preset) {
        return;
      }

      // 추천팩을 누른 시점의 현재 선택 탭은 CC다.
      selectedPackageTab.value = "cc";
      // 현재 선택 추천 인덱스를 먼저 상태에 반영한다.
      selectedCcIndex.value = ccIndex;

      // basInpt를 세팅한 뒤 single 계산을 호출한다.
      const response = await postJson("/api/premium-ccsf/calculate", setBasInpt({
        // 추천팩 선택도 결국 single 계산이다.
        planType: "single",
        // 현재 선택 탭 상태를 payload에 같이 싣는다.
        selectedPackageTab: selectedPackageTab.value,
        // 현재 선택 추천 인덱스를 payload에 같이 싣는다.
        selectedCcIndex: selectedCcIndex.value,
        // preset input을 treatyRequestList로 바꿔 보낸다.
        treatyRequestList: buildTreatyRequestListFromInputObj(_.get(preset, "inputObj", {})),
      }));

      // 응답을 현재 상태에 반영한다.
      applyCalculationResponse(response, "cc:select-recalculate", {
        // 어떤 추천 인덱스를 눌렀는지 남긴다.
        selectedCcIndex: ccIndex,
        // 서버가 내려준 planType도 남긴다.
        planType: _.get(response, ["planTabList", 0, "planType"]),
        // 저장 timestamp가 있으면 같이 남긴다.
        timestamp: Number(_.get(response, "savedTimestamp", 0)) || null,
      });
    } catch (error) {
      // 에러가 나면 사용자 문구를 저장한다.
      ui.value.errorMessage = error instanceof Error ? error.message : "CC 선택 계산에 실패했습니다.";
    } finally {
      // 로딩은 항상 끈다.
      ui.value.recalculating = false;
    }
  },

  // 탭 전환 함수다.
  async selectPackageTab(tabKey: string) {
    // 클릭한 값을 cc/sf 중 하나로 정규화한다.
    const packageTab = normalizePackageTab(tabKey);
    // 현재 선택 탭 상태를 먼저 바꾼다.
    selectedPackageTab.value = packageTab;
    // 탭 클릭은 재계산이 아니라 현재 탭 슬롯을 기준으로 화면만 다시 맞춘다.
    setSyncContext(`${packageTab}:restore-slot`, {
      planIndex: getPlanIndex(packageTab),
    });
    synchronize();
  },

  // 가입금액 드롭다운 변경 함수다.
  async changeTreatyAmount(sectionKey: string, treatyCd: string, nextAmount: number) {
    // 현재 화면 원천 plan을 가져온다.
    const plan = tools.getCurrentPlan();
    // plan이 없으면 아무것도 못하므로 종료한다.
    if (!plan) {
      return;
    }

    // 원본 훼손을 막기 위해 복제본으로 작업한다.
    const nextPlan = _.cloneDeep(plan);
    // 셀프 수정이므로 현재 선택 탭 상태를 먼저 SF로 바꾼다.
    selectedPackageTab.value = "sf";
    // 선택한 특약 금액을 새 값으로 바꾼다.
    _.set(nextPlan, ["inputObj", treatyCd], Number(nextAmount));
    // 현재 선택 탭 상태를 inputObj에도 같은 값으로 새긴다.
    _.set(nextPlan, "inputObj.selectedPackageTab", selectedPackageTab.value);
    // 마지막 추천 인덱스는 같이 보존한다.
    _.set(nextPlan, "inputObj.selectedCcIndex", selectedCcIndex.value);

    // 서버 호출 전 화면에서 즉시 보여줄 로컬 SF plan을 만든다.
    const localSfPlan = decoratePlan(normalizePlanLocally(nextPlan), "sf", selectedCcIndex.value);
    // 로컬 plan 생성이 실패하면 종료한다.
    if (!localSfPlan) {
      return;
    }
    // SF 슬롯에 로컬 plan을 먼저 넣는다.
    setPlanByTab("sf", localSfPlan, "sf:local-slot-change", {
      sectionKey,
      treatyCd,
      nextAmount: Number(nextAmount),
    });
    // synchronize가 참고할 context를 저장한다.
    setSyncContext("sf:local-change", {
      // 어떤 섹션에서 발생했는지 저장한다.
      sectionKey,
      // 어떤 특약을 바꿨는지 저장한다.
      treatyCd,
      // 새 가입금액도 저장한다.
      nextAmount: Number(nextAmount),
    });
    // 로컬 상태를 화면에 즉시 반영한다.
    synchronize();

    // 이후 서버 single 계산으로 최종 확정한다.
    await tools.recalculateCurrentPlan("sf:server-recalculate");
  },

  // 섹션 스위치 변경 함수다.
  async toggleSection(sectionKey: string, enabled: boolean) {
    // 현재 화면 plan을 가져온다.
    const plan = tools.getCurrentPlan();
    // plan이 없으면 종료한다.
    if (!plan) {
      return;
    }

    // 원본 훼손을 막기 위해 복제본을 만든다.
    const nextPlan = _.cloneDeep(plan);
    // 해당 section 객체를 찾는다.
    const section = _.find(_.get(nextPlan, "tabCustomInfo.sections", []), (item) => _.get(item, "sectionKey") === sectionKey);
    // section 안의 item 배열을 꺼낸다.
    const items = _.get(section, "items", []);

    // 끄는 경우에는 현재 양수값을 메모하고 모두 0으로 만든다.
    if (!enabled) {
      rememberSection(sectionKey, items);
      _.forEach(items, (item: Record<string, any>) => {
        _.set(nextPlan, ["inputObj", _.get(item, "cd")], 0);
      });
    } else {
      // 켜는 경우에는 메모 또는 CC 원본 기준값으로 복원한다.
      const sourceValues = getSourceSectionValues(sectionKey);
      _.forEach(items, (item: Record<string, any>) => {
        const cd = _.get(item, "cd");
        _.set(nextPlan, ["inputObj", cd], Number(_.get(sourceValues, cd, 0)));
      });
    }

    // 셀프 변경이므로 현재 선택 탭 상태를 먼저 SF로 바꾼다.
    selectedPackageTab.value = "sf";
    // 현재 선택 탭 상태를 inputObj에도 같은 값으로 새긴다.
    _.set(nextPlan, "inputObj.selectedPackageTab", selectedPackageTab.value);
    // 마지막 추천 인덱스도 같이 유지한다.
    _.set(nextPlan, "inputObj.selectedCcIndex", selectedCcIndex.value);

    // 서버 호출 전 화면에 즉시 보여줄 로컬 SF plan을 만든다.
    const localSfPlan = decoratePlan(normalizePlanLocally(nextPlan), "sf", selectedCcIndex.value);
    // plan 생성이 실패하면 종료한다.
    if (!localSfPlan) {
      return;
    }
    // SF 슬롯에 로컬 plan을 먼저 넣는다.
    setPlanByTab("sf", localSfPlan, "sf:local-slot-toggle", {
      sectionKey,
      enabled,
    });
    // synchronize context를 저장한다.
    setSyncContext("sf:local-toggle", {
      // 어떤 섹션에서 토글했는지 남긴다.
      sectionKey,
      // 켠 건지 끈 건지도 남긴다.
      enabled,
    });
    // 로컬 상태를 먼저 화면에 반영한다.
    synchronize();

    // 이후 서버 single 계산으로 확정한다.
    await tools.recalculateCurrentPlan("sf:server-recalculate");
  },

  // 현재 화면 plan 기준으로 single 계산을 다시 요청하는 공통 함수다.
  async recalculateCurrentPlan(reason = "single:recalculate") {
    // 현재 화면 plan을 가져온다.
    const plan = tools.getCurrentPlan();
    // plan이 없으면 종료한다.
    if (!plan) {
      return;
    }

    // 재계산 로딩을 켠다.
    ui.value.recalculating = true;
    // 에러 문구를 비운다.
    ui.value.errorMessage = "";

    try {
      // 현재 화면 plan의 inputObj에도 최신 선택 탭/추천 인덱스를 새겨둔다.
      _.set(plan, "inputObj.selectedPackageTab", selectedPackageTab.value);
      _.set(plan, "inputObj.selectedCcIndex", selectedCcIndex.value);

      // basInpt를 세팅한 뒤 single 계산을 호출한다.
      const response = await postJson("/api/premium-ccsf/calculate", setBasInpt({
        // 재계산은 항상 single이다.
        planType: "single",
        // 현재 선택 탭 상태를 payload에 그대로 싣는다.
        selectedPackageTab: selectedPackageTab.value,
        // 현재 선택 추천 인덱스를 payload에 그대로 싣는다.
        selectedCcIndex: selectedCcIndex.value,
        // 현재 plan의 inputObj를 treatyRequestList로 바꿔 보낸다.
        treatyRequestList: buildTreatyRequestListFromPlan(plan),
      }));

      // 응답을 현재 상태에 반영한다.
      applyCalculationResponse(response, reason, {
        // 저장 timestamp가 있으면 extra에 남긴다.
        timestamp: Number(_.get(response, "savedTimestamp", 0)) || null,
        // 서버 planType도 같이 남긴다.
        planType: _.get(response, ["planTabList", 0, "planType"]),
      });
    } catch (error) {
      // 에러 문구를 저장한다.
      ui.value.errorMessage = error instanceof Error ? error.message : "보험료 재계산에 실패했습니다.";
    } finally {
      // 로딩은 항상 끈다.
      ui.value.recalculating = false;
    }
  },
};

// 뷰에서 바로 읽을 파생값과 ref들을 proxyRefs로 감싼다.
// 이렇게 하면 뷰에서는 svc.selectedPackageTab처럼 .value 없이 쓸 수 있다.
const data = proxyRefs({
  // ui ref를 노출한다.
  ui,
  // 현재 탭 ref를 노출한다.
  selectedPackageTab,
  // 현재 추천 인덱스 ref를 노출한다.
  selectedCcIndex,
  // 추천 preset 목록 ref를 노출한다.
  ccPresetList,
  // 마지막 API payload ref를 노출한다.
  basInpt,
  // 현재 화면 plan ref를 노출한다.
  planTabList,
  // 현재 화면용 가공 데이터 ref를 노출한다.
  tabCustomInfo,
  // 공통 가입금액 선택지 ref를 노출한다.
  amountOptions,
  // 섹션 메모 ref를 노출한다.
  sectionMemory,
  // 현재 탭이 CC인지 여부를 노출한다.
  isCcTab,
  // 현재 화면 plan computed를 노출한다.
  currentPlan,
  // 추천 카드 배열 computed를 노출한다.
  packageCards,
  // 실제 동작 함수 묶음을 노출한다.
  tools,
});

// 외부에서는 항상 getData()를 호출해서 이 서비스 상태를 받는다.
export const premiumCcsfSvc = {
  // getData는 proxyRefs로 감싼 data를 그대로 반환한다.
  getData() {
    return data;
  },
};
