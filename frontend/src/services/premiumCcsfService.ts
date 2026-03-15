import { reactive } from "vue";
import _ from "lodash";
import { API_BASE } from "../api";

// API_BASE가 있으면 백엔드 절대경로를 붙이고, 없으면 같은 오리진을 그대로 사용한다.
const buildApiUrl = (path: string) => (API_BASE ? `${API_BASE}${path}` : path);

// 화면/백엔드가 공통으로 아는 특약 코드 목록이다.
// 이 순서대로 treatyRequestList를 만들면 입력과 비교가 항상 같은 규칙으로 움직인다.
const TREATY_CODES = ["treatyCd1", "treatyCd2", "treatyCd3", "treatyCd4", "treatyCd5", "treatyCd6", "treatyCd7", "treatyCd8"];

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

// 이 서비스의 반응형 상태판이다.
// 화면은 이 board를 읽고, 함수는 이 board만 수정한다.
function createBoard(): Record<string, any> {
  return {
    ui: {
      loading: false,
      recalculating: false,
      errorMessage: "",
      lastSavedTimestamp: null,
    },

    // 현재 화면이 CC 가설인지 SF 가설인지 나타내는 반응형 상태다.
    selectedPackageTab: "cc",

    // 현재 선택된 추천팩 인덱스다.
    // 추천팩과 정확히 일치하지 않으면 null이 될 수 있다.
    selectedCcIndex: null,

    // 추천팩 정의는 화면 서비스 상수로 관리한다.
    ccPresetList: [],

    // 보험료 계산 API 호출 직전에 최종 payload를 담아두는 반응형 변수다.
    // 어떤 입력으로 계산을 요청했는지 화면과 콘솔에서 바로 확인하기 좋다.
    basInpt: {},

    // 현재 화면이 보는 서버 원천 계산결과다.
    // 항상 planTabList[0]만 사용한다.
    planTabList: [],

    // 추천 탭 복원용 원천 결과다.
    ccd: [],

    // 셀프 탭 복원용 원천 결과다.
    sfd: [],

    // 실제 렌더링은 이 가공 데이터를 사용한다.
    // planTabList[0]가 바뀌면 이 값도 같이 다시 만든다.
    tabCustomInfo: createEmptyTabCustomInfo(),

    // synchronize가 파라미터 없이 동작하도록,
    // 최근 동기화 이유와 부가정보를 반응형 상태 안에 둔다.
    sync: {
      reason: "",
      extra: {},
      seedBoth: false,
    },

    meta: {
      amountOptions: [0, 500, 1000, 1500, 2000],
      sectionMemory: {},
    },
  };
}

// 실제 앱 전체에서 공유하는 반응형 상태판이다.
const board = reactive<Record<string, any>>(createBoard());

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

// board 전체를 새로 갈아끼울 때 사용하는 함수다.
// 기존 key를 지운 뒤 fresh state와 next state를 합쳐서 반응형 참조를 유지한다.
function replaceBoard(nextBoard: Record<string, any>) {
  const fresh = createBoard();

  Object.keys(board).forEach((key) => {
    delete board[key];
  });

  Object.assign(board, fresh, _.cloneDeep(nextBoard || {}));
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
  _.set(board, "basInpt", _.cloneDeep(nextPayload || {}));
  return _.get(board, "basInpt", {});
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
  return _.map(_.get(board, "ccPresetList", []), (preset: Record<string, any>, index: number) => ({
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
    selectedPackageTab: _.get(board, "selectedPackageTab"),
    selectedCcIndex: _.get(board, "selectedCcIndex"),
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
function resolveSelectedCcIndex(planLike: Record<string, any> | null, selectedPackageTab: string) {
  const explicitIndex = _.get(planLike, "inputObj.selectedCcIndex");
  if (_.isNumber(explicitIndex) && explicitIndex >= 0) {
    return Number(explicitIndex);
  }

  if (selectedPackageTab !== "cc") {
    const existingSfIndex = _.get(board, "selectedCcIndex");
    return _.isNumber(existingSfIndex) && existingSfIndex >= 0 ? Number(existingSfIndex) : null;
  }

  const valueMap = buildTreatyValueMap(planLike);
  const matchedIndex = _.findIndex(_.get(board, "ccPresetList", []), (preset: Record<string, any>) => _.every(TREATY_CODES, (treatyCd) => {
    return Number(_.get(preset, ["inputObj", treatyCd], 0)) === Number(_.get(valueMap, treatyCd, 0));
  }));

  return matchedIndex >= 0 ? matchedIndex : null;
}

// 서버 원천 plan을 실제 화면용 tabCustomInfo로 다듬는다.
// 서버가 내려준 tabCustomInfo를 기본으로 쓰고, 화면이 알아야 하는 선택 상태만 보강한다.
function buildTabCustomInfo(planLike: Record<string, any> | null) {
  const tabCustomInfo = _.cloneDeep(_.get(planLike, "tabCustomInfo", createEmptyTabCustomInfo()));

  _.set(tabCustomInfo, "packages", buildPackageCards());
  _.set(tabCustomInfo, "packageInfo.selectedPackageTab", _.get(planLike, "inputObj.selectedPackageTab", _.get(board, "selectedPackageTab", "cc")));
  _.set(tabCustomInfo, "packageInfo.selectedCcIndex", _.get(planLike, "inputObj.selectedCcIndex", _.get(board, "selectedCcIndex", null)));
  _.set(tabCustomInfo, "packageInfo.packageCards", buildPackageCards());
  _.set(tabCustomInfo, "summary.planName", _.get(planLike, "planName", ""));
  _.set(tabCustomInfo, "summary.selectedPackageTab", _.get(planLike, "inputObj.selectedPackageTab", _.get(board, "selectedPackageTab", "cc")));
  _.set(tabCustomInfo, "summary.selectedCcIndex", _.get(planLike, "inputObj.selectedCcIndex", _.get(board, "selectedCcIndex", null)));

  return tabCustomInfo;
}

// 서버 응답 plan에 화면 상태 표식을 다시 덧붙인다.
// selectedPackageTab과 selectedCcIndex를 inputObj에 강제로 새겨두면 이후 읽기가 훨씬 단순해진다.
function decoratePlan(planLike: Record<string, any> | null, selectedPackageTab: string, selectedCcIndex: number | null) {
  if (!planLike) {
    return null;
  }

  const plan = _.cloneDeep(planLike);
  _.set(plan, "inputObj.selectedPackageTab", selectedPackageTab);
  _.set(plan, "inputObj.selectedCcIndex", selectedCcIndex);
  _.set(plan, "tabCustomInfo", buildTabCustomInfo(plan));
  return plan;
}

// 현재 화면이 실제로 보는 plan을 세팅한다.
// 이 함수는 planTabList[0]와 tabCustomInfo를 항상 같이 맞춘다.
function setCurrentPlan(planLike: Record<string, any> | null) {
  _.set(board, "planTabList", planLike ? [_.cloneDeep(planLike)] : []);
  _.set(board, "tabCustomInfo", buildTabCustomInfo(planLike));
  return _.get(board, ["planTabList", 0], null);
}

// 추천/셀프 복원용 캐시를 세팅하는 함수다.
// ccd 또는 sfd에 저장한 뒤 보기 좋은 콘솔 로그도 남긴다.
function setBucketPlan(bucketKey: "ccd" | "sfd", planLike: Record<string, any> | null, reason: string, extra?: Record<string, any>) {
  _.set(board, bucketKey, planLike ? [_.cloneDeep(planLike)] : []);
  logBucketSet(bucketKey, reason, planLike, extra);
  return _.get(board, [bucketKey, 0], null);
}

// 동기화 이유와 부가 메타를 board 안에 저장한다.
// synchronize를 파라미터 없는 함수로 만들기 위한 상태 저장용 함수다.
function setSyncContext(reason: string, extra?: Record<string, any>, seedBoth = false) {
  _.set(board, "sync.reason", reason);
  _.set(board, "sync.extra", _.cloneDeep(extra || {}));
  _.set(board, "sync.seedBoth", seedBoth);
}

// 계산 API 응답을 먼저 board.planTabList에 넣고,
// 그 다음 synchronize가 반응형 상태를 읽어 전체 화면 상태를 맞추게 한다.
function applyCalculationResponse(response: Record<string, any>, reason: string, extra?: Record<string, any>, seedBoth = false) {
  _.set(board, ["meta", "amountOptions"], _.get(response, "amountOptions", [0, 500, 1000, 1500, 2000]));
  _.set(board, "ui.lastSavedTimestamp", Number(_.get(response, "savedTimestamp", 0)) || null);
  _.set(board, "planTabList", _.cloneDeep(_.get(response, "planTabList", [])));
  setSyncContext(reason, extra, seedBoth);
  return synchronize();
}

// 탭 전환 시 캐시에 든 원천 데이터를 화면용 원천 데이터로 복원한다.
// planTabList[0]를 캐시로 바꿔 끼운 뒤 synchronize가 나머지를 다시 맞춘다.
function restoreFromBucket(bucketKey: "ccd" | "sfd", reason: string) {
  const bucketPlan = _.get(board, [bucketKey, 0], null);
  if (!bucketPlan) {
    return null;
  }

  _.set(board, "planTabList", [_.cloneDeep(bucketPlan)]);
  setSyncContext(reason, {
    bucketKey,
  });
  return synchronize();
}

// 현재 화면 원천 데이터 getter다.
function getCurrentPlan() {
  return _.get(board, ["planTabList", 0], null);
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

  _.set(board, ["meta", "sectionMemory", sectionKey], memory);
}

// 섹션을 다시 켤 때 복원 기준이 되는 값을 찾는다.
// 먼저 사용자가 마지막으로 켰을 때의 메모를 보고, 없으면 CC 원본 값을 본다.
function getSourceSectionValues(sectionKey: string) {
  const memory = _.get(board, ["meta", "sectionMemory", sectionKey], null);
  if (!_.isEmpty(memory)) {
    return memory;
  }

  const sourceSection = _.find(_.get(buildTabCustomInfo(_.get(board, ["ccd", 0], null)), "sections", []), (section) => _.get(section, "sectionKey") === sectionKey);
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
// 파라미터를 받지 않고, 현재 board.planTabList[0]와 board.sync 정보를 읽어서
// 선택 상태, 캐시 상태, 화면 렌더링 상태를 한 번에 다시 맞춘다.
function synchronize() {
  const planLike = _.get(board, ["planTabList", 0], null);
  const reason = _.get(board, "sync.reason", "sync");
  const extra = _.get(board, "sync.extra", {});
  const seedBoth = Boolean(_.get(board, "sync.seedBoth", false));

  if (!planLike) {
    _.set(board, "planTabList", []);
    _.set(board, "tabCustomInfo", createEmptyTabCustomInfo());
    return null;
  }

  const selectedPackageTab = normalizePackageTab(_.get(planLike, "inputObj.selectedPackageTab", _.get(board, "selectedPackageTab", "cc")));
  const selectedCcIndex = resolveSelectedCcIndex(planLike, selectedPackageTab);

  _.set(board, "selectedPackageTab", selectedPackageTab);
  _.set(board, "selectedCcIndex", selectedCcIndex);

  const currentPlan = decoratePlan(planLike, selectedPackageTab, selectedCcIndex);
  setCurrentPlan(currentPlan);

  const bucketKey = selectedPackageTab === "sf" ? "sfd" : "ccd";
  setBucketPlan(bucketKey, currentPlan, reason, extra);

  if (seedBoth && selectedPackageTab === "cc" && !_.get(board, ["sfd", 0], null)) {
    const seededSfPlan = decoratePlan(currentPlan, "sf", selectedCcIndex);
    setBucketPlan("sfd", seededSfPlan, `${reason}:seed-sf`, extra);
  }

  return currentPlan;
}

// 뷰에서 바로 읽기 좋은 computed-like getter 묶음이다.
const view = reactive({
  get isCcTab() {
    return _.get(board, "selectedPackageTab") === "cc";
  },
  get currentPlan() {
    return _.get(board, ["planTabList", 0], null);
  },
  get packageCards() {
    return buildPackageCards();
  },
});

// 실제 화면에서 호출할 함수 묶음이다.
// 뷰는 service.tools.* 패턴으로만 접근하면 된다.
const tools = {
  getCurrentPlan,

  // 화면 첫 진입 함수다.
  // timestamp가 있으면 compound, 없으면 template 계산을 호출한다.
  async boot(routeQuery?: Record<string, any>) {
    _.set(board, "ui.loading", true);
    _.set(board, "ui.errorMessage", "");

    const ccPresetList = buildCcPresetList();
    replaceBoard({
      ...createBoard(),
      ccPresetList,
    });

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
      _.set(board, "ui.errorMessage", error instanceof Error ? error.message : "CC/SF 화면을 불러오지 못했습니다.");
    } finally {
      _.set(board, "ui.loading", false);
    }
  },

  // 추천 카드 클릭 함수다.
  // 같은 CC를 다시 누르면 캐시 복원만 하고, 다른 CC면 single 재계산을 호출한다.
  async selectCcPlan(ccIndex: number) {
    if (_.get(board, "selectedPackageTab") === "cc" && _.get(board, "selectedCcIndex") === ccIndex && _.get(board, ["ccd", 0], null)) {
      restoreFromBucket("ccd", "cc:restore-cache");
      return;
    }

    _.set(board, "ui.recalculating", true);
    _.set(board, "ui.errorMessage", "");

    try {
      const preset = _.get(board, ["ccPresetList", ccIndex], null);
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
      _.set(board, "ui.errorMessage", error instanceof Error ? error.message : "CC 선택 계산에 실패했습니다.");
    } finally {
      _.set(board, "ui.recalculating", false);
    }
  },

  // 탭 전환 함수다.
  // 탭 전환 자체는 재계산이 아니라 캐시 복원이고,
  // 필요한 캐시가 없을 때만 보조적으로 CC 재계산을 다시 호출한다.
  async selectPackageTab(tabKey: string) {
    const selectedPackageTab = normalizePackageTab(tabKey);
    const restored = restoreFromBucket(selectedPackageTab === "sf" ? "sfd" : "ccd", `${selectedPackageTab}:restore-cache`);

    if (restored) {
      return;
    }

    _.set(board, "selectedPackageTab", selectedPackageTab);
    if (selectedPackageTab === "cc" && _.isNumber(_.get(board, "selectedCcIndex"))) {
      await tools.selectCcPlan(Number(_.get(board, "selectedCcIndex", 0)));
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
    _.set(nextPlan, "inputObj.selectedCcIndex", _.get(board, "selectedCcIndex", null));

    const localSfPlan = decoratePlan(normalizePlanLocally(nextPlan), "sf", _.get(board, "selectedCcIndex", null));
    _.set(board, "planTabList", [localSfPlan]);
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
    _.set(nextPlan, "inputObj.selectedCcIndex", _.get(board, "selectedCcIndex", null));

    const localSfPlan = decoratePlan(normalizePlanLocally(nextPlan), "sf", _.get(board, "selectedCcIndex", null));
    _.set(board, "planTabList", [localSfPlan]);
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
    const currentPlan = tools.getCurrentPlan();
    if (!currentPlan) {
      return;
    }

    _.set(board, "ui.recalculating", true);
    _.set(board, "ui.errorMessage", "");

    try {
      const response = await postJson("/api/premium-ccsf/calculate", setBasInpt({
        planType: "single",
        selectedPackageTab: _.get(currentPlan, "inputObj.selectedPackageTab", _.get(board, "selectedPackageTab", "sf")),
        selectedCcIndex: _.get(currentPlan, "inputObj.selectedCcIndex", _.get(board, "selectedCcIndex", null)),
        treatyRequestList: buildTreatyRequestListFromPlan(currentPlan),
      }));

      applyCalculationResponse(response, reason, {
        timestamp: Number(_.get(response, "savedTimestamp", 0)) || null,
        planType: _.get(response, ["planTabList", 0, "planType"]),
      });
    } catch (error) {
      _.set(board, "ui.errorMessage", error instanceof Error ? error.message : "보험료 재계산에 실패했습니다.");
    } finally {
      _.set(board, "ui.recalculating", false);
    }
  },
};

// 뷰에서는 getData()만 호출하면 board, view, tools를 한 번에 받을 수 있다.
const data = {
  board,
  view,
  tools,
};

export const premiumCcsfSvc = {
  getData() {
    return data;
  },
};
