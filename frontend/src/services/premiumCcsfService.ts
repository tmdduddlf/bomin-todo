import { reactive } from "vue";
import _ from "lodash";
import { API_BASE } from "../api";

const buildApiUrl = (path: string) => (API_BASE ? `${API_BASE}${path}` : path);

function createEmptyTabCustomInfo() {
  return {
    summary: {},
    packages: [],
    packageInfo: {},
    sections: [],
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
      inputObj: {
        treatyCd1: 500,
        treatyCd2: 500,
        treatyCd3: 500,
        treatyCd4: 1000,
        treatyCd6: 1000,
      },
    },
    {
      ccCode: "cc-1",
      ccName: "표준 균형형",
      badge: "CC 02",
      inputObj: {
        treatyCd1: 1000,
        treatyCd2: 1000,
        treatyCd3: 1000,
        treatyCd4: 1500,
        treatyCd5: 1000,
        treatyCd6: 1000,
        treatyCd7: 500,
      },
    },
    {
      ccCode: "cc-2",
      ccName: "집중 보장형",
      badge: "CC 03",
      inputObj: {
        treatyCd1: 1500,
        treatyCd2: 1500,
        treatyCd3: 1500,
        treatyCd4: 2000,
        treatyCd5: 1500,
        treatyCd6: 1500,
        treatyCd7: 1000,
        treatyCd8: 500,
      },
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

function getPresetSummaryText(preset: Record<string, any>) {
  const generalCancer = Number(_.get(preset, "inputObj.treatyCd1", 0));
  const majorCancer = Number(_.get(preset, "inputObj.treatyCd2", 0));
  return `일반암 ${generalCancer} / 고액암 ${majorCancer}`;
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
    monthlyPremium: Number(_.get(planLike, "premiumSummary.monthlyPremium", 0)),
    totalJoinAmount: Number(_.get(planLike, "premiumSummary.totalJoinAmount", 0)),
    treatyCount: _.size(_.get(planLike, "treatyList", [])),
    ..._.pick(extra || {}, ["timestamp", "sectionKey", "treatyCd", "nextAmount", "enabled"]),
  };
}

function logBucketSet(bucketKey: string, reason: string, planLike: Record<string, any> | null, extra?: Record<string, any>) {
  if (typeof console === "undefined") {
    return;
  }
  const treatyRows = _.map(_.get(planLike, "treatyList", []), (treaty: Record<string, any>) => ({
    treatyCd: _.get(treaty, "treatyCd"),
    joinAmount: Number(_.get(treaty, "joinAmount", 0)),
    groupName: _.get(treaty, "groupName"),
  }));

  console.groupCollapsed(`[premium-ccsf] ${bucketKey.toUpperCase()} set :: ${reason}`);
  console.table([buildBucketLogRow(bucketKey, reason, planLike, extra)]);
  console.log("inputObj", _.get(planLike, "inputObj", {}));
  console.table(treatyRows);
  if (!_.isEmpty(extra)) {
    console.log("extra", extra);
  }
  console.groupEnd();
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

function tagPlan(planLike: Record<string, any> | null, selectedPackageTab: string, selectedCcIndex: number | null) {
  if (!planLike) {
    return null;
  }
  const plan = _.cloneDeep(planLike);
  _.set(plan, "inputObj.selectedPackageTab", selectedPackageTab === "sf" ? "sf" : "cc");
  _.set(plan, "inputObj.selectedCcIndex", selectedCcIndex == null ? null : selectedCcIndex);
  _.set(plan, "tabCustomInfo", buildTabCustomInfo(plan));
  return plan;
}

function getBucketKeyByPackageTab(selectedPackageTab?: string) {
  return selectedPackageTab === "sf" ? "sfd" : "ccd";
}

function getBucketPlan(bucketKey: "ccd" | "sfd") {
  return _.get(board, [bucketKey, 0], null);
}

function setBucketPlan(bucketKey: "ccd" | "sfd", planLike: Record<string, any> | null, reason: string, extra?: Record<string, any>) {
  const taggedPlan = tagPlan(planLike, bucketKey === "sfd" ? "sf" : "cc", _.get(board, "selectedCcIndex", null));
  _.set(board, bucketKey, taggedPlan ? [taggedPlan] : []);
  logBucketSet(bucketKey, reason, taggedPlan, extra);
  return taggedPlan;
}

function setCurrentPlan(planLike: Record<string, any> | null) {
  const taggedPlan = tagPlan(planLike, _.get(board, "selectedPackageTab", "cc"), _.get(board, "selectedCcIndex", null));
  _.set(board, "planTabList", taggedPlan ? [taggedPlan] : []);
  _.set(board, "tabCustomInfo", buildTabCustomInfo(taggedPlan));
  return taggedPlan;
}

function syncCurrentPlanFromSelectedPackageTab() {
  const bucketKey = getBucketKeyByPackageTab(_.get(board, "selectedPackageTab", "cc")) as "ccd" | "sfd";
  return setCurrentPlan(getBucketPlan(bucketKey));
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
  const sourceSection = _.find(_.get(buildTabCustomInfo(getBucketPlan("ccd")), "sections", []), (section) => _.get(section, "sectionKey") === sectionKey);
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
    _.set(board, "ccPresetList", buildCcPresetList());
    _.set(board, "meta.sectionMemory", {});

    try {
      const rawTimestamp = _.get(routeQuery, "timestamp");
      const timestamp = _.isArray(rawTimestamp) ? Number(_.first(rawTimestamp)) : Number(rawTimestamp);
      const response = await postJson("/api/premium-ccsf/boot", {
        timestamp: Number.isFinite(timestamp) && timestamp > 0 ? timestamp : null,
        ccPresetList: _.get(board, "ccPresetList", []),
      });

      replaceBoard({
        ...createBoard(),
        ccPresetList: _.get(board, "ccPresetList", []),
        meta: {
          amountOptions: _.get(response, "amountOptions", [0, 500, 1000, 1500, 2000]),
          sectionMemory: {},
        },
      });

      _.set(board, "selectedPackageTab", _.get(response, "activeTab", "cc"));
      _.set(board, "selectedCcIndex", _.isNumber(_.get(response, "selectedCcIndex")) ? Number(_.get(response, "selectedCcIndex")) : null);
      _.set(board, "ui.loading", false);

      setBucketPlan("ccd", _.get(response, ["ccd", 0], null), timestamp ? "boot:timestamp-restore" : "boot:default-calc", {
        timestamp: timestamp || null,
      });
      setBucketPlan("sfd", _.get(response, ["sfd", 0], null), timestamp ? "boot:timestamp-restore" : "boot:default-calc", {
        timestamp: timestamp || null,
      });
      syncCurrentPlanFromSelectedPackageTab();
    } catch (error) {
      _.set(board, "ui.errorMessage", error instanceof Error ? error.message : "CC/SF 화면을 불러오지 못했습니다.");
    } finally {
      _.set(board, "ui.loading", false);
    }
  },
  async selectCcPlan(ccIndex: number) {
    if (_.get(board, "selectedCcIndex") === ccIndex && _.get(board, ["ccd", 0], null)) {
      _.set(board, "selectedPackageTab", "cc");
      syncCurrentPlanFromSelectedPackageTab();
      return;
    }

    _.set(board, "ui.recalculating", true);
    _.set(board, "ui.errorMessage", "");

    try {
      _.set(board, "selectedPackageTab", "cc");
      _.set(board, "selectedCcIndex", ccIndex);

      const response = await postJson("/api/premium-ccsf/cc/select", {
        selectedCcIndex: ccIndex,
        ccPresetList: _.get(board, "ccPresetList", []),
      });

      _.set(board, "selectedPackageTab", "cc");
      _.set(board, "selectedCcIndex", _.isNumber(_.get(response, "selectedCcIndex")) ? Number(_.get(response, "selectedCcIndex")) : ccIndex);
      setBucketPlan("ccd", _.get(response, ["ccd", 0], null), "cc:select-recalculate", {
        selectedCcIndex: ccIndex,
      });
      if (_.has(response, "sfd[0]")) {
        setBucketPlan("sfd", _.get(response, ["sfd", 0], null), "cc:select-keep-sf");
      }
      syncCurrentPlanFromSelectedPackageTab();
    } catch (error) {
      _.set(board, "ui.errorMessage", error instanceof Error ? error.message : "CC 선택 계산에 실패했습니다.");
    } finally {
      _.set(board, "ui.recalculating", false);
    }
  },
  selectPackageTab(tabKey: string) {
    _.set(board, "selectedPackageTab", tabKey === "sf" ? "sf" : "cc");
    syncCurrentPlanFromSelectedPackageTab();
  },
  async changeTreatyAmount(sectionKey: string, treatyCd: string, nextAmount: number) {
    const plan = tools.getCurrentPlan();
    if (!plan) {
      return;
    }
    const nextPlan = _.cloneDeep(plan);
    _.set(nextPlan, ["inputObj", treatyCd], Number(nextAmount));
    _.set(board, "selectedPackageTab", "sf");
    setBucketPlan("sfd", normalizePlanLocally(nextPlan), "sf:local-change", {
      sectionKey,
      treatyCd,
      nextAmount: Number(nextAmount),
    });
    syncCurrentPlanFromSelectedPackageTab();
    await tools.recalculateSf();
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
    _.set(board, "selectedPackageTab", "sf");
    setBucketPlan("sfd", normalizePlanLocally(nextPlan), "sf:local-toggle", {
      sectionKey,
      enabled,
    });
    syncCurrentPlanFromSelectedPackageTab();
    await tools.recalculateSf();
  },
  async recalculateSf() {
    const currentPlan = getBucketPlan("sfd") || tools.getCurrentPlan();
    if (!currentPlan) {
      return;
    }

    _.set(board, "ui.recalculating", true);
    _.set(board, "ui.errorMessage", "");

    try {
      const response = await postJson("/api/premium-ccsf/sf/recalculate", {
        sourceCcIndex: _.get(board, "selectedCcIndex"),
        inputObj: _.get(currentPlan, "inputObj", {}),
        ccPresetList: _.get(board, "ccPresetList", []),
      });

      _.set(board, "selectedPackageTab", "sf");
      _.set(board, "selectedCcIndex", _.isNumber(_.get(response, "selectedCcIndex")) ? Number(_.get(response, "selectedCcIndex")) : _.get(board, "selectedCcIndex", null));
      _.set(board, "ui.lastSavedTimestamp", Number(_.get(response, "savedTimestamp", 0)));
      setBucketPlan("sfd", _.get(response, ["sfd", 0], null), "sf:server-recalculate", {
        timestamp: Number(_.get(response, "savedTimestamp", 0)),
      });
      syncCurrentPlanFromSelectedPackageTab();
    } catch (error) {
      _.set(board, "ui.errorMessage", error instanceof Error ? error.message : "SF 재계산에 실패했습니다.");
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
