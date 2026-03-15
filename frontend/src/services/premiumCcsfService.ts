import { reactive } from "vue";
import _ from "lodash";
import { API_BASE } from "../api";

const buildApiUrl = (path: string) => (API_BASE ? `${API_BASE}${path}` : path);

function createBoard(): Record<string, any> {
  return {
    ui: {
      activeTab: "cc",
      selectedCcIndex: 0,
      loading: false,
      recalculating: false,
      errorMessage: "",
      lastSavedTimestamp: null,
    },
    ccPresetList: [],
    ccPlanTabList: [],
    sfPlan: null,
    current: {
      plan: null,
      tabCustomInfo: {
        summary: {},
        packages: [],
        sections: [],
      },
    },
    meta: {
      amountOptions: [0, 500, 1000, 1500, 2000],
      sectionMemory: {},
    },
  };
}

const board = reactive<Record<string, any>>(createBoard());

const view = reactive({
  get isCcTab() {
    return _.get(board, "ui.activeTab") === "cc";
  },
  get packageCards() {
    return _.map(_.get(board, "ccPlanTabList", []), (plan: Record<string, any>, index: number) => ({
      ccIndex: index,
      planName: _.get(plan, "planName", `추천 패키지 ${index + 1}`),
      monthlyPremium: Number(_.get(plan, "premiumSummary.monthlyPremium", 0)),
      totalJoinAmount: Number(_.get(plan, "premiumSummary.totalJoinAmount", 0)),
      badge: _.get(board, ["ccPresetList", index, "badge"], "추천"),
    }));
  },
});

function replaceBoard(nextBoard: Record<string, any>) {
  const fresh = createBoard();
  Object.keys(board).forEach((key) => {
    delete board[key];
  });
  Object.assign(board, fresh, _.cloneDeep(nextBoard || {}));
}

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

function getPlanByActiveTab(tabKey?: string) {
  const activeTab = tabKey || _.get(board, "ui.activeTab", "cc");
  if (activeTab === "sf") {
    return _.get(board, "sfPlan", null);
  }
  const index = Number(_.get(board, "ui.selectedCcIndex", 0));
  return _.get(board, ["ccPlanTabList", index], null);
}

function decoratePlan(planLike: Record<string, any> | null) {
  if (!planLike) {
    return {
      summary: {},
      packages: view.packageCards,
      sections: [],
    };
  }
  const plan = _.cloneDeep(planLike);
  _.set(plan, "tabCustomInfo.packages", view.packageCards);
  _.set(plan, "tabCustomInfo.summary.activeTab", _.get(board, "ui.activeTab"));
  _.set(plan, "tabCustomInfo.summary.planName", _.get(plan, "planName", ""));
  return plan;
}

function syncCurrentPlan(planLike: Record<string, any> | null) {
  const decorated = decoratePlan(planLike);
  _.set(board, "current.plan", decorated);
  _.set(board, "current.tabCustomInfo", _.get(decorated, "tabCustomInfo", { summary: {}, packages: [], sections: [] }));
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

  const sections = _.get(plan, "tabCustomInfo.sections", []);
  _.forEach(sections, (section: Record<string, any>) => {
    let hasPositive = false;
    _.forEach(_.get(section, "items", []), (item: Record<string, any>) => {
      const cd = _.get(item, "cd");
      const value = Number(_.get(inputObj, cd, 0));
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
  const selectedCcIndex = Number(_.get(board, "ui.selectedCcIndex", 0));
  const sourcePlan = _.get(board, ["ccPlanTabList", selectedCcIndex], {});
  const sourceSection = _.find(_.get(sourcePlan, "tabCustomInfo.sections", []), (section) => _.get(section, "sectionKey") === sectionKey);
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

const tools = {
  getCurrentPlan() {
    return _.get(board, "current.plan", null);
  },
  syncCurrentPlan,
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
        ccPlanTabList: _.get(response, "ccPlanTabList", []),
        sfPlan: _.get(response, "sfPlan", null),
        meta: {
          amountOptions: _.get(response, "amountOptions", [0, 500, 1000, 1500, 2000]),
          sectionMemory: {},
        },
        ui: {
          activeTab: _.get(response, "activeTab", "cc"),
          selectedCcIndex: Number(_.get(response, "selectedCcIndex", 0)),
          loading: false,
          recalculating: false,
          errorMessage: "",
          lastSavedTimestamp: null,
        },
        current: {
          plan: null,
          tabCustomInfo: {},
        },
      });
      tools.syncCurrentPlan(getPlanByActiveTab());
    } catch (error) {
      _.set(board, "ui.errorMessage", error instanceof Error ? error.message : "CC/SF 화면을 불러오지 못했습니다.");
    } finally {
      _.set(board, "ui.loading", false);
    }
  },
  async selectCcPlan(ccIndex: number) {
    _.set(board, "ui.selectedCcIndex", ccIndex);
    _.set(board, "ui.activeTab", "cc");
    tools.syncCurrentPlan(_.get(board, ["ccPlanTabList", ccIndex], null));
    try {
      await postJson("/api/premium-ccsf/cc/select", {
        selectedCcIndex: ccIndex,
      });
    } catch (error) {
      _.set(board, "ui.errorMessage", error instanceof Error ? error.message : "CC 선택 저장에 실패했습니다.");
    }
  },
  selectPackageTab(tabKey: string) {
    _.set(board, "ui.activeTab", tabKey === "sf" ? "sf" : "cc");
    tools.syncCurrentPlan(getPlanByActiveTab(tabKey));
  },
  async changeTreatyAmount(sectionKey: string, treatyCd: string, nextAmount: number) {
    const plan = tools.getCurrentPlan();
    if (!plan) {
      return;
    }
    const nextPlan = _.cloneDeep(plan);
    _.set(nextPlan, ["inputObj", treatyCd], Number(nextAmount));
    _.set(board, "ui.activeTab", "sf");
    tools.syncCurrentPlan(normalizePlanLocally(nextPlan));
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
    _.set(board, "ui.activeTab", "sf");
    tools.syncCurrentPlan(normalizePlanLocally(nextPlan));
    await tools.recalculateSf();
  },
  async recalculateSf() {
    const currentPlan = tools.getCurrentPlan();
    if (!currentPlan) {
      return;
    }
    _.set(board, "ui.recalculating", true);
    _.set(board, "ui.errorMessage", "");
    try {
      const response = await postJson("/api/premium-ccsf/sf/recalculate", {
        sourceCcIndex: Number(_.get(board, "ui.selectedCcIndex", 0)),
        inputObj: _.get(currentPlan, "inputObj", {}),
        ccPresetList: _.get(board, "ccPresetList", []),
      });
      _.set(board, "ui.activeTab", "sf");
      _.set(board, "ui.selectedCcIndex", Number(_.get(response, "selectedCcIndex", 0)));
      _.set(board, "ui.lastSavedTimestamp", Number(_.get(response, "savedTimestamp", 0)));
      _.set(board, "sfPlan", _.get(response, "sfPlan", null));
      tools.syncCurrentPlan(_.get(board, "sfPlan", null));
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
