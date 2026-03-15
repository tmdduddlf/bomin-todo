import { reactive } from "vue";
import _ from "lodash";
import { API_BASE } from "../api";

const buildApiUrl = (path: string) => (API_BASE ? `${API_BASE}${path}` : path);
const TREATY_CODES = ["treatyCd1", "treatyCd2", "treatyCd3", "treatyCd4", "treatyCd5", "treatyCd6", "treatyCd7", "treatyCd8"];

function createEmptyTabCustomInfo() {
  return {
    summary: {},
    packages: [],
    packageInfo: {},
    sections: [],
  };
}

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

function createBoard(): Record<string, any> {
  return {
    ui: {
      loading: false,
      recalculating: false,
      errorMessage: "",
      lastSavedTimestamp: null,
    },
    selectedPackageTab: "cc",
    selectedCcIndex: null,
    ccPresetList: [],
    planTabList: [],
    ccd: [],
    sfd: [],
    tabCustomInfo: createEmptyTabCustomInfo(),
    meta: {
      amountOptions: [0, 500, 1000, 1500, 2000],
      sectionMemory: {},
    },
  };
}

const board = reactive<Record<string, any>>(createBoard());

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

function replaceBoard(nextBoard: Record<string, any>) {
  const fresh = createBoard();
  Object.keys(board).forEach((key) => {
    delete board[key];
  });
  Object.assign(board, fresh, _.cloneDeep(nextBoard || {}));
}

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

function normalizePackageTab(tabLike?: string) {
  return tabLike === "sf" ? "sf" : "cc";
}

function getPresetSummaryText(preset: Record<string, any>) {
  const generalCancer = Number(_.get(preset, "inputObj.treatyCd1", 0));
  const majorCancer = Number(_.get(preset, "inputObj.treatyCd2", 0));
  const smallCancer = Number(_.get(preset, "inputObj.treatyCd3", 0));
  return `일반암 ${generalCancer} / 고액암 ${majorCancer} / 소액암 ${smallCancer}`;
}

function buildPackageCards() {
  return _.map(_.get(board, "ccPresetList", []), (preset: Record<string, any>, index: number) => ({
    ccIndex: index,
    planName: _.get(preset, "ccName", `추천 패키지 ${index + 1}`),
    badge: _.get(preset, "badge", "추천"),
    summaryText: getPresetSummaryText(preset),
  }));
}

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

function setCurrentPlan(planLike: Record<string, any> | null) {
  _.set(board, "planTabList", planLike ? [_.cloneDeep(planLike)] : []);
  _.set(board, "tabCustomInfo", buildTabCustomInfo(planLike));
  return _.get(board, ["planTabList", 0], null);
}

function setBucketPlan(bucketKey: "ccd" | "sfd", planLike: Record<string, any> | null, reason: string, extra?: Record<string, any>) {
  _.set(board, bucketKey, planLike ? [_.cloneDeep(planLike)] : []);
  logBucketSet(bucketKey, reason, planLike, extra);
  return _.get(board, [bucketKey, 0], null);
}

function restoreFromBucket(bucketKey: "ccd" | "sfd") {
  const selectedPackageTab = bucketKey === "sfd" ? "sf" : "cc";
  const bucketPlan = _.get(board, [bucketKey, 0], null);
  if (!bucketPlan) {
    return null;
  }
  _.set(board, "selectedPackageTab", selectedPackageTab);
  if (bucketKey === "ccd") {
    _.set(board, "selectedCcIndex", resolveSelectedCcIndex(bucketPlan, "cc"));
  }
  const restoredPlan = decoratePlan(bucketPlan, selectedPackageTab, _.get(board, "selectedCcIndex", null));
  return setCurrentPlan(restoredPlan);
}

function getCurrentPlan() {
  return _.get(board, ["planTabList", 0], null);
}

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

function buildTreatyRequestListFromInputObj(inputObj: Record<string, any>) {
  return _.map(TREATY_CODES, (treatyCd) => ({
    id: treatyCd,
    joinAmount: Number(_.get(inputObj, treatyCd, 0)) * 10000,
  }));
}

function buildTreatyRequestListFromPlan(planLike: Record<string, any> | null) {
  const inputObj = _.get(planLike, "inputObj", {});
  return buildTreatyRequestListFromInputObj(inputObj);
}

function synchronize(planLike: Record<string, any> | null, reason: string, extra?: Record<string, any>, options?: Record<string, any>) {
  if (!planLike) {
    _.set(board, "planTabList", []);
    _.set(board, "tabCustomInfo", createEmptyTabCustomInfo());
    return null;
  }

  const selectedPackageTab = normalizePackageTab(_.get(planLike, "inputObj.selectedPackageTab", _.get(options, "selectedPackageTab", _.get(board, "selectedPackageTab", "cc"))));
  const selectedCcIndex = resolveSelectedCcIndex(planLike, selectedPackageTab);
  _.set(board, "selectedPackageTab", selectedPackageTab);
  _.set(board, "selectedCcIndex", selectedCcIndex);

  const currentPlan = decoratePlan(planLike, selectedPackageTab, selectedCcIndex);
  setCurrentPlan(currentPlan);

  const bucketKey = selectedPackageTab === "sf" ? "sfd" : "ccd";
  setBucketPlan(bucketKey, currentPlan, reason, extra);

  if (_.get(options, "seedBoth") && selectedPackageTab === "cc" && !_.get(board, ["sfd", 0], null)) {
    const seededSfPlan = decoratePlan(currentPlan, "sf", selectedCcIndex);
    setBucketPlan("sfd", seededSfPlan, `${reason}:seed-sf`, extra);
  }

  return currentPlan;
}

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

const tools = {
  getCurrentPlan,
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
      const response = await postJson("/api/premium-ccsf/calculate", {
        planType: Number.isFinite(timestamp) && timestamp > 0 ? "compound" : "template",
        timestamp: Number.isFinite(timestamp) && timestamp > 0 ? timestamp : null,
        selectedPackageTab: "cc",
        selectedCcIndex: null,
        treatyRequestList: [],
      });

      _.set(board, ["meta", "amountOptions"], _.get(response, "amountOptions", [0, 500, 1000, 1500, 2000]));
      _.set(board, "ui.lastSavedTimestamp", Number(_.get(response, "savedTimestamp", 0)) || null);
      synchronize(_.get(response, ["planTabList", 0], null), Number.isFinite(timestamp) && timestamp > 0 ? "boot:compound" : "boot:template", {
        timestamp: Number.isFinite(timestamp) && timestamp > 0 ? timestamp : null,
        planType: _.get(response, ["planTabList", 0, "planType"]),
      }, {
        seedBoth: true,
      });
    } catch (error) {
      _.set(board, "ui.errorMessage", error instanceof Error ? error.message : "CC/SF 화면을 불러오지 못했습니다.");
    } finally {
      _.set(board, "ui.loading", false);
    }
  },
  async selectCcPlan(ccIndex: number) {
    if (_.get(board, "selectedPackageTab") === "cc" && _.get(board, "selectedCcIndex") === ccIndex && _.get(board, ["ccd", 0], null)) {
      restoreFromBucket("ccd");
      return;
    }

    _.set(board, "ui.recalculating", true);
    _.set(board, "ui.errorMessage", "");

    try {
      const preset = _.get(board, ["ccPresetList", ccIndex], null);
      if (!preset) {
        return;
      }

      const response = await postJson("/api/premium-ccsf/calculate", {
        planType: "single",
        selectedPackageTab: "cc",
        selectedCcIndex: ccIndex,
        treatyRequestList: buildTreatyRequestListFromInputObj(_.get(preset, "inputObj", {})),
      });

      _.set(board, "ui.lastSavedTimestamp", Number(_.get(response, "savedTimestamp", 0)) || null);
      synchronize(_.get(response, ["planTabList", 0], null), "cc:select-recalculate", {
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
  async selectPackageTab(tabKey: string) {
    const selectedPackageTab = normalizePackageTab(tabKey);
    _.set(board, "selectedPackageTab", selectedPackageTab);

    const restored = restoreFromBucket(selectedPackageTab === "sf" ? "sfd" : "ccd");
    if (restored) {
      return;
    }

    if (selectedPackageTab === "cc" && _.isNumber(_.get(board, "selectedCcIndex"))) {
      await tools.selectCcPlan(Number(_.get(board, "selectedCcIndex", 0)));
    }
  },
  async changeTreatyAmount(sectionKey: string, treatyCd: string, nextAmount: number) {
    const plan = tools.getCurrentPlan();
    if (!plan) {
      return;
    }

    const nextPlan = _.cloneDeep(plan);
    _.set(nextPlan, ["inputObj", treatyCd], Number(nextAmount));
    _.set(nextPlan, "inputObj.selectedPackageTab", "sf");
    _.set(nextPlan, "inputObj.selectedCcIndex", _.get(board, "selectedCcIndex", null));

    _.set(board, "selectedPackageTab", "sf");
    const localSfPlan = decoratePlan(normalizePlanLocally(nextPlan), "sf", _.get(board, "selectedCcIndex", null));
    setBucketPlan("sfd", localSfPlan, "sf:local-change", {
      sectionKey,
      treatyCd,
      nextAmount: Number(nextAmount),
    });
    setCurrentPlan(localSfPlan);
    await tools.recalculateCurrentPlan("sf:server-recalculate");
  },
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
    _.set(board, "selectedPackageTab", "sf");

    const localSfPlan = decoratePlan(normalizePlanLocally(nextPlan), "sf", _.get(board, "selectedCcIndex", null));
    setBucketPlan("sfd", localSfPlan, "sf:local-toggle", {
      sectionKey,
      enabled,
    });
    setCurrentPlan(localSfPlan);
    await tools.recalculateCurrentPlan("sf:server-recalculate");
  },
  async recalculateCurrentPlan(reason = "single:recalculate") {
    const currentPlan = tools.getCurrentPlan();
    if (!currentPlan) {
      return;
    }

    _.set(board, "ui.recalculating", true);
    _.set(board, "ui.errorMessage", "");

    try {
      const response = await postJson("/api/premium-ccsf/calculate", {
        planType: "single",
        selectedPackageTab: _.get(currentPlan, "inputObj.selectedPackageTab", _.get(board, "selectedPackageTab", "sf")),
        selectedCcIndex: _.get(currentPlan, "inputObj.selectedCcIndex", _.get(board, "selectedCcIndex", null)),
        treatyRequestList: buildTreatyRequestListFromPlan(currentPlan),
      });

      _.set(board, "ui.lastSavedTimestamp", Number(_.get(response, "savedTimestamp", 0)) || null);
      synchronize(_.get(response, ["planTabList", 0], null), reason, {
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
