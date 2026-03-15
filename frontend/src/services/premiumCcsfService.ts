import { computed, proxyRefs, ref } from "vue";
import _ from "lodash";
import { API_BASE } from "../api";

// API_BASE가 있으면 백엔드 절대경로를 붙이고, 없으면 같은 오리진을 그대로 사용한다.
const buildApiUrl = (path: string) => (API_BASE ? `${API_BASE}${path}` : path);

// 화면/백엔드가 공통으로 아는 특약 코드 목록이다.
// 이 순서대로 treatyRequestList를 만들면 입력과 비교가 항상 같은 규칙으로 움직인다.
const TREATY_CODES = ["treatyCd1", "treatyCd2", "treatyCd3", "treatyCd4", "treatyCd5", "treatyCd6", "treatyCd7", "treatyCd8"];

// 여기부터 이 서비스가 쓰는 반응형 변수를 한 곳에 모아둔다.
// 내부 TS 로직에서는 planTabList.value[0]처럼 직접 읽고 쓰는 방식으로 통일한다.
const ui = ref({
  loading: false,
  recalculating: false,
  errorMessage: "",
  lastSavedTimestamp: null as number | null,
});
const selectedPackageTab = ref("cc");
const selectedCcIndex = ref<number | null>(null);
const ccPresetList = ref<Array<Record<string, any>>>([]);
const basInpt = ref<Record<string, any>>({});
const planTabList = ref<Array<Record<string, any>>>([]);
const ccd = ref<Array<Record<string, any>>>([]);
const sfd = ref<Array<Record<string, any>>>([]);
const tabCustomInfo = ref<Record<string, any>>({});
const syncReason = ref("");
const syncExtra = ref<Record<string, any>>({});
const syncSeedBoth = ref(false);
const amountOptions = ref([0, 500, 1000, 1500, 2000]);
const sectionMemory = ref<Record<string, any>>({});

// 화면에 표시할 tabCustomInfo의 기본 껍데기다.
// planTabList[0]가 아직 없더라도 자식 컴포넌트가 안전하게 렌더링되도록 빈 구조를 반환한다.
function createEmptyTabCustomInfo() {
  return {
    summary: {},
    packages: [],
    packageInfo: {},
    sections: [],
  };
}

// 추천팩을 만들 때 공통으로 사용할 기본 입력값이다.
// 필요한 특약만 override해서 preset을 짧게 정의하려고 별도 함수로 뺐다.
function buildPresetInput(overrides: Record<string, any>) {
  const baseInput = {
    treatyCd1: 1500,
    treatyCd2: 1000,
    treatyCd3: 500,
    treatyCd4: 1500,
    treatyCd5: 1000,
    treatyCd6: 1000,
    treatyCd7: 500,
    treatyCd8: 500,
  };

  return {
    ...baseInput,
    ...overrides,
  };
}

// 상태판을 처음 값으로 되돌린다.
// board 객체를 없앴기 때문에 이제는 각 ref.value를 직접 초기화한다.
function resetState() {
  ui.value = {
    loading: false,
    recalculating: false,
    errorMessage: "",
    lastSavedTimestamp: null,
  };
  selectedPackageTab.value = "cc";
  selectedCcIndex.value = null;
  ccPresetList.value = [];
  basInpt.value = {};
  planTabList.value = [];
  ccd.value = [];
  sfd.value = [];
  tabCustomInfo.value = createEmptyTabCustomInfo();
  syncReason.value = "";
  syncExtra.value = {};
  syncSeedBoth.value = false;
  amountOptions.value = [0, 500, 1000, 1500, 2000];
  sectionMemory.value = {};
}

// CC 추천팩 3종을 화면 기준으로 정의한다.
// 이 값은 추천 카드 표시와 추천 카드 재계산 요청에 모두 사용된다.
function buildCcPresetList() {
  return [
    {
      ccCode: "cc-0",
      ccName: "암 든든형",
      badge: "CC 01",
      inputObj: buildPresetInput({
        treatyCd1: 500,
        treatyCd2: 500,
        treatyCd3: 500,
        treatyCd4: 1000,
      }),
    },
    {
      ccCode: "cc-1",
      ccName: "표준 균형형",
      badge: "CC 02",
      inputObj: buildPresetInput({
        treatyCd1: 1000,
        treatyCd2: 1000,
        treatyCd3: 1000,
      }),
    },
    {
      ccCode: "cc-2",
      ccName: "집중 보장형",
      badge: "CC 03",
      inputObj: buildPresetInput({
        treatyCd1: 1500,
        treatyCd2: 1500,
        treatyCd3: 1500,
        treatyCd4: 2000,
        treatyCd5: 1500,
        treatyCd6: 1500,
        treatyCd7: 1000,
      }),
    },
  ];
}

// 공통 POST 유틸이다.
// CC/SF 계산 API는 모두 JSON body이므로 fetch 설정을 한 군데로 모았다.
async function postJson(path: string, body: Record<string, any>) {
  const response = await fetch(buildApiUrl(path), {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(body || {}),
  });

  if (!response.ok) {
    throw new Error(`CC/SF API 호출 실패: ${path}`);
  }

  return await response.json();
}

// 보험료 계산 API payload를 basInpt에 세팅한다.
// 이후 실제 fetch는 이 basInpt를 그대로 사용한다.
function setBasInpt(nextPayload: Record<string, any>) {
  basInpt.value = _.cloneDeep(nextPayload || {});
  return basInpt.value;
}

// selectedPackageTab 값은 cc 또는 sf만 허용한다.
// 그 외 값은 모두 cc로 보정한다.
function normalizePackageTab(tabLike?: string) {
  return tabLike === "sf" ? "sf" : "cc";
}

// 추천 카드 요약 문구를 만드는 함수다.
// 카드에 최소한의 정보만 보여주려는 목적이다.
function getPresetSummaryText(preset: Record<string, any>) {
  const generalCancer = Number(_.get(preset, "inputObj.treatyCd1", 0));
  const majorCancer = Number(_.get(preset, "inputObj.treatyCd2", 0));
  const smallCancer = Number(_.get(preset, "inputObj.treatyCd3", 0));
  return `일반암 ${generalCancer} / 고액암 ${majorCancer} / 소액암 ${smallCancer}`;
}

// 화면 상단 추천 카드 렌더링용 배열을 만든다.
// 원천은 ccPresetList이고, 카드에서 필요한 필드만 뽑아낸다.
function buildPackageCards() {
  return _.map(ccPresetList.value, (preset: Record<string, any>, index: number) => ({
    ccIndex: index,
    planName: _.get(preset, "ccName", `추천 패키지 ${index + 1}`),
    badge: _.get(preset, "badge", "추천"),
    summaryText: getPresetSummaryText(preset),
  }));
}

// 콘솔 로그에 한 줄짜리 핵심 요약을 남기기 위한 row 데이터다.
function buildBucketLogRow(bucketKey: string, reason: string, planLike: Record<string, any> | null, extra?: Record<string, any>) {
  return {
    bucket: bucketKey.toUpperCase(),
    reason,
    selectedPackageTab: selectedPackageTab.value,
    selectedCcIndex: selectedCcIndex.value,
    planKey: _.get(planLike, "planKey", "-"),
    planName: _.get(planLike, "planName", "-"),
    calcPlanType: _.get(planLike, "planType", "-"),
    monthlyPremium: Number(_.get(planLike, "premiumSummary.monthlyPremium", 0)),
    totalJoinAmount: Number(_.get(planLike, "premiumSummary.totalJoinAmount", 0)),
    treatyCount: _.size(_.get(planLike, "treatyList", [])),
    ..._.pick(extra || {}, ["timestamp", "sectionKey", "treatyCd", "nextAmount", "enabled", "planType"]),
  };
}

// ccd/sfd 세팅 시 콘솔에 가독성 좋은 로그를 남긴다.
// 호출 스택도 함께 찍어서 어떤 이벤트 흐름으로 들어왔는지 바로 추적할 수 있게 한다.
function logBucketSet(bucketKey: string, reason: string, planLike: Record<string, any> | null, extra?: Record<string, any>) {
  if (typeof console === "undefined") {
    return;
  }

  const stack = typeof Error === "function" ? new Error(`[premium-ccsf] ${bucketKey.toUpperCase()} set :: ${reason}`).stack : "";
  const treatyRows = _.map(_.get(planLike, "treatyList", []), (treaty: Record<string, any>) => ({
    treatyCd: _.get(treaty, "treatyCd"),
    joinAmount: Number(_.get(treaty, "joinAmount", 0)),
    groupName: _.get(treaty, "groupName"),
  }));

  console.groupCollapsed(`[premium-ccsf] ${bucketKey.toUpperCase()} set :: ${reason}`);
  console.table([buildBucketLogRow(bucketKey, reason, planLike, extra)]);
  console.log("inputObj", _.get(planLike, "inputObj", {}));
  console.table(treatyRows);
  if (stack) {
    console.log("callStack\n" + stack);
  }
  if (!_.isEmpty(extra)) {
    console.log("extra", extra);
  }
  console.groupEnd();
}

// plan 객체에서 특약코드별 현재 가입금액만 뽑아낸다.
// 추천 preset과 현재 plan이 같은지 비교할 때 사용한다.
function buildTreatyValueMap(planLike: Record<string, any> | null) {
  const fromTreatyList = _.reduce(
    _.get(planLike, "treatyList", []),
    (result, treaty: Record<string, any>) => {
      const treatyCd = String(_.get(treaty, "treatyCd", ""));
      if (treatyCd) {
        result[treatyCd] = Number(_.get(treaty, "joinAmount", 0));
      }
      return result;
    },
    {} as Record<string, any>,
  );

  if (!_.isEmpty(fromTreatyList)) {
    return fromTreatyList;
  }

  return _.reduce(
    TREATY_CODES,
    (result, treatyCd) => {
      result[treatyCd] = Number(_.get(planLike, ["inputObj", treatyCd], 0));
      return result;
    },
    {} as Record<string, any>,
  );
}

// 현재 plan이 몇 번 추천팩과 같은지 계산한다.
// 서버에서 selectedCcIndex를 줬으면 그 값을 우선 믿고,
// 없으면 화면 preset과 특약금액을 비교해서 index를 추론한다.
function resolveSelectedCcIndex(planLike: Record<string, any> | null, packageTab: string) {
  const explicitIndex = _.get(planLike, "inputObj.selectedCcIndex");
  if (_.isNumber(explicitIndex) && explicitIndex >= 0) {
    return Number(explicitIndex);
  }

  if (packageTab !== "cc") {
    return selectedCcIndex.value;
  }

  const valueMap = buildTreatyValueMap(planLike);
  const matchedIndex = _.findIndex(ccPresetList.value, (preset: Record<string, any>) => _.every(TREATY_CODES, (treatyCd) => {
    return Number(_.get(preset, ["inputObj", treatyCd], 0)) === Number(_.get(valueMap, treatyCd, 0));
  }));

  return matchedIndex >= 0 ? matchedIndex : null;
}

// 서버 원천 plan을 실제 화면용 tabCustomInfo로 다듬는다.
// 서버가 내려준 tabCustomInfo를 기본으로 쓰고, 화면이 알아야 하는 선택 상태만 보강한다.
function buildTabCustomInfo(planLike: Record<string, any> | null) {
  const nextTabCustomInfo = _.cloneDeep(_.get(planLike, "tabCustomInfo", createEmptyTabCustomInfo()));

  _.set(nextTabCustomInfo, "packages", buildPackageCards());
  _.set(nextTabCustomInfo, "packageInfo.selectedPackageTab", _.get(planLike, "inputObj.selectedPackageTab", selectedPackageTab.value));
  _.set(nextTabCustomInfo, "packageInfo.selectedCcIndex", _.get(planLike, "inputObj.selectedCcIndex", selectedCcIndex.value));
  _.set(nextTabCustomInfo, "packageInfo.packageCards", buildPackageCards());
  _.set(nextTabCustomInfo, "summary.planName", _.get(planLike, "planName", ""));
  _.set(nextTabCustomInfo, "summary.selectedPackageTab", _.get(planLike, "inputObj.selectedPackageTab", selectedPackageTab.value));
  _.set(nextTabCustomInfo, "summary.selectedCcIndex", _.get(planLike, "inputObj.selectedCcIndex", selectedCcIndex.value));

  return nextTabCustomInfo;
}

// 서버 응답 plan에 화면 상태 표식을 다시 덧붙인다.
// selectedPackageTab과 selectedCcIndex를 inputObj에 강제로 새겨두면 이후 읽기가 훨씬 단순해진다.
function decoratePlan(planLike: Record<string, any> | null, packageTab: string, ccIndex: number | null) {
  if (!planLike) {
    return null;
  }

  const plan = _.cloneDeep(planLike);
  _.set(plan, "inputObj.selectedPackageTab", packageTab);
  _.set(plan, "inputObj.selectedCcIndex", ccIndex);
  _.set(plan, "tabCustomInfo", buildTabCustomInfo(plan));
  return plan;
}

// 현재 화면이 실제로 보는 plan을 세팅한다.
// 이 함수는 planTabList[0]와 tabCustomInfo를 항상 같이 맞춘다.
function setCurrentPlan(planLike: Record<string, any> | null) {
  planTabList.value = planLike ? [_.cloneDeep(planLike)] : [];
  tabCustomInfo.value = buildTabCustomInfo(planLike);
  return _.get(planTabList.value, 0, null);
}

// 추천/셀프 복원용 캐시를 세팅하는 함수다.
// ccd 또는 sfd에 저장한 뒤 보기 좋은 콘솔 로그도 남긴다.
function setBucketPlan(bucketKey: "ccd" | "sfd", planLike: Record<string, any> | null, reason: string, extra?: Record<string, any>) {
  if (bucketKey === "ccd") {
    ccd.value = planLike ? [_.cloneDeep(planLike)] : [];
  } else {
    sfd.value = planLike ? [_.cloneDeep(planLike)] : [];
  }
  logBucketSet(bucketKey, reason, planLike, extra);
  return bucketKey === "ccd" ? _.get(ccd.value, 0, null) : _.get(sfd.value, 0, null);
}

// 동기화 이유와 부가 메타를 ref에 저장한다.
// synchronize를 파라미터 없는 함수로 만들기 위한 상태 저장용 함수다.
function setSyncContext(reason: string, extra?: Record<string, any>, seedBoth = false) {
  syncReason.value = reason;
  syncExtra.value = _.cloneDeep(extra || {});
  syncSeedBoth.value = seedBoth;
}

// 계산 API 응답을 먼저 planTabList에 넣고,
// 그 다음 synchronize가 반응형 상태를 읽어 전체 화면 상태를 맞추게 한다.
function applyCalculationResponse(response: Record<string, any>, reason: string, extra?: Record<string, any>, seedBoth = false) {
  amountOptions.value = _.get(response, "amountOptions", [0, 500, 1000, 1500, 2000]);
  ui.value.lastSavedTimestamp = Number(_.get(response, "savedTimestamp", 0)) || null;
  planTabList.value = _.cloneDeep(_.get(response, "planTabList", []));
  setSyncContext(reason, extra, seedBoth);
  return synchronize();
}

// 탭 전환 시 캐시에 든 원천 데이터를 화면용 원천 데이터로 복원한다.
// planTabList[0]를 캐시로 바꿔 끼운 뒤 synchronize가 나머지를 다시 맞춘다.
function restoreFromBucket(bucketKey: "ccd" | "sfd", reason: string) {
  const bucketPlan = bucketKey === "ccd" ? _.get(ccd.value, 0, null) : _.get(sfd.value, 0, null);
  if (!bucketPlan) {
    return null;
  }

  planTabList.value = [_.cloneDeep(bucketPlan)];
  setSyncContext(reason, { bucketKey });
  return synchronize();
}

// 현재 화면 원천 데이터 getter다.
function getCurrentPlan() {
  return _.get(planTabList.value, 0, null);
}

// 서버 재계산 전, 화면에서 즉시 바뀌어 보이게 하기 위한 로컬 정규화 함수다.
// 허용 가입금액, 부모/자식 특약 관계, 섹션 enabled 상태를 한 번에 정리한다.
function normalizePlanLocally(planLike: Record<string, any>) {
  const plan = _.cloneDeep(planLike);
  const inputObj = _.cloneDeep(_.get(plan, "inputObj", {}));
  const treatyList = _.get(plan, "treatyList", []);

  _.forEach(treatyList, (treaty: Record<string, any>) => {
    const treatyCd = _.get(treaty, "treatyCd");
    const defaultJoinAmount = Number(_.get(treaty, "defaultJoinAmount", 0));
    let joinAmount = Number(_.get(inputObj, treatyCd, defaultJoinAmount));

    if (!_.includes(_.get(treaty, "selectableJoinAmounts", []), joinAmount)) {
      joinAmount = Number(_.last(_.filter(_.get(treaty, "selectableJoinAmounts", []), (value) => Number(value) <= joinAmount)) ?? 0);
    }

    const parentTreatyCd = _.get(treaty, "parentTreatyCd");
    if (parentTreatyCd && Number(_.get(inputObj, parentTreatyCd, 0)) <= 0) {
      joinAmount = 0;
      _.set(inputObj, treatyCd, 0);
    }

    _.set(treaty, "joinAmount", joinAmount);
    _.set(inputObj, treatyCd, joinAmount);
  });

  _.set(plan, "inputObj", inputObj);

  _.forEach(_.get(plan, "tabCustomInfo.sections", []), (section: Record<string, any>) => {
    let hasPositive = false;

    _.forEach(_.get(section, "items", []), (item: Record<string, any>) => {
      const value = Number(_.get(inputObj, _.get(item, "cd"), 0));
      _.set(item, "value", value);
      if (value > 0) {
        hasPositive = true;
      }
    });

    _.set(section, "enabled", hasPositive);
  });

  return plan;
}

// 섹션을 끌 때 나중에 복원할 값을 sectionMemory에 저장한다.
function rememberSection(sectionKey: string, items: Array<Record<string, any>>) {
  const memory = _.reduce(
    items,
    (result, item) => {
      const cd = String(_.get(item, "cd", ""));
      const value = Number(_.get(item, "value", 0));
      if (cd && value > 0) {
        result[cd] = value;
      }
      return result;
    },
    {} as Record<string, any>,
  );

  sectionMemory.value = {
    ...sectionMemory.value,
    [sectionKey]: memory,
  };
}

// 섹션을 다시 켤 때 복원 기준이 되는 값을 찾는다.
// 먼저 사용자가 마지막으로 켰을 때의 메모를 보고, 없으면 CC 원본 값을 본다.
function getSourceSectionValues(sectionKey: string) {
  const memory = _.get(sectionMemory.value, sectionKey, null);
  if (!_.isEmpty(memory)) {
    return memory;
  }

  const sourceSection = _.find(_.get(buildTabCustomInfo(_.get(ccd.value, 0, null)), "sections", []), (section) => _.get(section, "sectionKey") === sectionKey);
  return _.reduce(
    _.get(sourceSection, "items", []),
    (result, item) => {
      const cd = _.get(item, "cd");
      if (cd) {
        result[cd] = Number(_.get(item, "value", 0));
      }
      return result;
    },
    {} as Record<string, any>,
  );
}

// inputObj를 API 계약에 맞는 treatyRequestList로 바꾼다.
// 화면은 만원 단위를 쓰지만 API 입력은 원 단위 예시를 따르므로 10000을 곱해서 보낸다.
function buildTreatyRequestListFromInputObj(inputObj: Record<string, any>) {
  return _.map(TREATY_CODES, (treatyCd) => ({
    id: treatyCd,
    joinAmount: Number(_.get(inputObj, treatyCd, 0)) * 10000,
  }));
}

// 현재 화면 원천 데이터 plan에서 treatyRequestList를 만드는 래퍼 함수다.
function buildTreatyRequestListFromPlan(planLike: Record<string, any> | null) {
  const inputObj = _.get(planLike, "inputObj", {});
  return buildTreatyRequestListFromInputObj(inputObj);
}

// 이 서비스의 핵심 동기화 함수다.
// 파라미터를 받지 않고, 현재 planTabList.value[0]과 sync ref를 읽어서
// 선택 상태, 캐시 상태, 화면 렌더링 상태를 한 번에 다시 맞춘다.
function synchronize() {
  const planLike = _.get(planTabList.value, 0, null);
  const reason = syncReason.value || "sync";
  const extra = syncExtra.value || {};
  const seedBoth = Boolean(syncSeedBoth.value);

  if (!planLike) {
    planTabList.value = [];
    tabCustomInfo.value = createEmptyTabCustomInfo();
    return null;
  }

  const packageTab = normalizePackageTab(_.get(planLike, "inputObj.selectedPackageTab", selectedPackageTab.value));
  const ccIndex = resolveSelectedCcIndex(planLike, packageTab);

  selectedPackageTab.value = packageTab;
  selectedCcIndex.value = ccIndex;

  const currentPlan = decoratePlan(planLike, packageTab, ccIndex);
  setCurrentPlan(currentPlan);

  const bucketKey = packageTab === "sf" ? "sfd" : "ccd";
  setBucketPlan(bucketKey, currentPlan, reason, extra);

  if (seedBoth && packageTab === "cc" && _.isEmpty(sfd.value)) {
    const seededSfPlan = decoratePlan(currentPlan, "sf", ccIndex);
    setBucketPlan("sfd", seededSfPlan, `${reason}:seed-sf`, extra);
  }

  return currentPlan;
}

// 화면에서 바로 읽기 좋은 파생값들이다.
const isCcTab = computed(() => selectedPackageTab.value === "cc");
const currentPlan = computed(() => _.get(planTabList.value, 0, null));
const packageCards = computed(() => buildPackageCards());

// 실제 화면에서 호출할 함수 묶음이다.
// 뷰는 service.tools.* 패턴으로만 접근하면 된다.
const tools = {
  getCurrentPlan,

  // 화면 첫 진입 함수다.
  // timestamp가 있으면 compound, 없으면 template 계산을 호출한다.
  async boot(routeQuery?: Record<string, any>) {
    resetState();
    ui.value.loading = true;
    ui.value.errorMessage = "";
    ccPresetList.value = buildCcPresetList();

    try {
      const rawTimestamp = _.get(routeQuery, "timestamp");
      const timestamp = _.isArray(rawTimestamp) ? Number(_.first(rawTimestamp)) : Number(rawTimestamp);
      const hasTimestamp = Number.isFinite(timestamp) && timestamp > 0;

      const response = await postJson("/api/premium-ccsf/calculate", setBasInpt({
        planType: hasTimestamp ? "compound" : "template",
        timestamp: hasTimestamp ? timestamp : null,
        selectedPackageTab: "cc",
        selectedCcIndex: null,
        treatyRequestList: [],
      }));

      applyCalculationResponse(
        response,
        hasTimestamp ? "boot:compound" : "boot:template",
        {
          timestamp: hasTimestamp ? timestamp : null,
          planType: _.get(response, ["planTabList", 0, "planType"]),
        },
        true,
      );
    } catch (error) {
      ui.value.errorMessage = error instanceof Error ? error.message : "CC/SF 화면을 불러오지 못했습니다.";
    } finally {
      ui.value.loading = false;
    }
  },

  // 추천 카드 클릭 함수다.
  // 같은 CC를 다시 누르면 캐시 복원만 하고, 다른 CC면 single 재계산을 호출한다.
  async selectCcPlan(ccIndex: number) {
    if (selectedPackageTab.value === "cc" && selectedCcIndex.value === ccIndex && !_.isEmpty(ccd.value)) {
      restoreFromBucket("ccd", "cc:restore-cache");
      return;
    }

    ui.value.recalculating = true;
    ui.value.errorMessage = "";

    try {
      const preset = _.get(ccPresetList.value, ccIndex, null);
      if (!preset) {
        return;
      }

      const response = await postJson("/api/premium-ccsf/calculate", setBasInpt({
        planType: "single",
        selectedPackageTab: "cc",
        selectedCcIndex: ccIndex,
        treatyRequestList: buildTreatyRequestListFromInputObj(_.get(preset, "inputObj", {})),
      }));

      applyCalculationResponse(response, "cc:select-recalculate", {
        selectedCcIndex: ccIndex,
        planType: _.get(response, ["planTabList", 0, "planType"]),
        timestamp: Number(_.get(response, "savedTimestamp", 0)) || null,
      });
    } catch (error) {
      ui.value.errorMessage = error instanceof Error ? error.message : "CC 선택 계산에 실패했습니다.";
    } finally {
      ui.value.recalculating = false;
    }
  },

  // 탭 전환 함수다.
  // 탭 전환 자체는 재계산이 아니라 캐시 복원이고,
  // 필요한 캐시가 없을 때만 보조적으로 CC 재계산을 다시 호출한다.
  async selectPackageTab(tabKey: string) {
    const packageTab = normalizePackageTab(tabKey);
    const restored = restoreFromBucket(packageTab === "sf" ? "sfd" : "ccd", `${packageTab}:restore-cache`);

    if (restored) {
      return;
    }

    selectedPackageTab.value = packageTab;
    if (packageTab === "cc" && _.isNumber(selectedCcIndex.value)) {
      await tools.selectCcPlan(Number(selectedCcIndex.value));
    }
  },

  // 가입금액 드롭다운을 바꿀 때의 함수다.
  // 먼저 로컬 SF 상태를 즉시 반영한 뒤, single 계산으로 최종 값을 다시 받는다.
  async changeTreatyAmount(sectionKey: string, treatyCd: string, nextAmount: number) {
    const plan = tools.getCurrentPlan();
    if (!plan) {
      return;
    }

    const nextPlan = _.cloneDeep(plan);
    _.set(nextPlan, ["inputObj", treatyCd], Number(nextAmount));
    _.set(nextPlan, "inputObj.selectedPackageTab", "sf");
    _.set(nextPlan, "inputObj.selectedCcIndex", selectedCcIndex.value);

    const localSfPlan = decoratePlan(normalizePlanLocally(nextPlan), "sf", selectedCcIndex.value);
    if (!localSfPlan) {
      return;
    }
    planTabList.value = [localSfPlan];
    setSyncContext("sf:local-change", {
      sectionKey,
      treatyCd,
      nextAmount: Number(nextAmount),
    });
    synchronize();

    await tools.recalculateCurrentPlan("sf:server-recalculate");
  },

  // 섹션 스위치를 켜고 끄는 함수다.
  // OFF면 해당 섹션 특약을 모두 0으로, ON이면 이전 기억값 또는 CC 원본값으로 되돌린다.
  async toggleSection(sectionKey: string, enabled: boolean) {
    const plan = tools.getCurrentPlan();
    if (!plan) {
      return;
    }

    const nextPlan = _.cloneDeep(plan);
    const section = _.find(_.get(nextPlan, "tabCustomInfo.sections", []), (item) => _.get(item, "sectionKey") === sectionKey);
    const items = _.get(section, "items", []);

    if (!enabled) {
      rememberSection(sectionKey, items);
      _.forEach(items, (item: Record<string, any>) => {
        _.set(nextPlan, ["inputObj", _.get(item, "cd")], 0);
      });
    } else {
      const sourceValues = getSourceSectionValues(sectionKey);
      _.forEach(items, (item: Record<string, any>) => {
        const cd = _.get(item, "cd");
        _.set(nextPlan, ["inputObj", cd], Number(_.get(sourceValues, cd, 0)));
      });
    }

    _.set(nextPlan, "inputObj.selectedPackageTab", "sf");
    _.set(nextPlan, "inputObj.selectedCcIndex", selectedCcIndex.value);

    const localSfPlan = decoratePlan(normalizePlanLocally(nextPlan), "sf", selectedCcIndex.value);
    if (!localSfPlan) {
      return;
    }
    planTabList.value = [localSfPlan];
    setSyncContext("sf:local-toggle", {
      sectionKey,
      enabled,
    });
    synchronize();

    await tools.recalculateCurrentPlan("sf:server-recalculate");
  },

  // 현재 화면의 inputObj로 single 계산을 다시 요청하는 공통 함수다.
  // 드롭다운 변경, 스위치 변경 뒤 최종 확정 계산은 모두 여기로 모인다.
  async recalculateCurrentPlan(reason = "single:recalculate") {
    const plan = tools.getCurrentPlan();
    if (!plan) {
      return;
    }

    ui.value.recalculating = true;
    ui.value.errorMessage = "";

    try {
      const response = await postJson("/api/premium-ccsf/calculate", setBasInpt({
        planType: "single",
        selectedPackageTab: _.get(plan, "inputObj.selectedPackageTab", selectedPackageTab.value),
        selectedCcIndex: _.get(plan, "inputObj.selectedCcIndex", selectedCcIndex.value),
        treatyRequestList: buildTreatyRequestListFromPlan(plan),
      }));

      applyCalculationResponse(response, reason, {
        timestamp: Number(_.get(response, "savedTimestamp", 0)) || null,
        planType: _.get(response, ["planTabList", 0, "planType"]),
      });
    } catch (error) {
      ui.value.errorMessage = error instanceof Error ? error.message : "보험료 재계산에 실패했습니다.";
    } finally {
      ui.value.recalculating = false;
    }
  },
};

// 뷰와 스크립트에서 바로 쓰기 쉽게 proxyRefs로 감싼다.
// 템플릿에서는 svc.planTabList[0], svc.selectedPackageTab 같은 방식으로 읽을 수 있다.
const data = proxyRefs({
  ui,
  selectedPackageTab,
  selectedCcIndex,
  ccPresetList,
  basInpt,
  planTabList,
  ccd,
  sfd,
  tabCustomInfo,
  amountOptions,
  sectionMemory,
  isCcTab,
  currentPlan,
  packageCards,
  tools,
});

export const premiumCcsfSvc = {
  getData() {
    return data;
  },
};
