import { proxyRefs, ref } from "vue";
import _ from "lodash";

const ui = ref({
  loading: false,
  msg: "",
  src: "direct",
});

const boxList = ref<any[]>([]);
const guideList = ref<any[]>([]);

function mkOpt(list: any[]) {
  return _.map(list || [], function (it: any) {
    return {
      label: _.get(it, "label", ""),
      value: _.get(it, "value", ""),
    };
  });
}

function mkGuide(mode: string, title: string, text: string) {
  return {
    mode: mode,
    title: title,
    text: text,
  };
}

function mkBox(id: string, label: string, items: any[], value: any, mode?: string, desc?: string) {
  return {
    id: id,
    label: label,
    itemList: mkOpt(items),
    val: value,
    prvVal: value,
    mode: mode || "free",
    desc: desc || "",
  };
}

function rst() {
  ui.value = {
    loading: false,
    msg: "",
    src: "direct",
  };

  boxList.value = [];
  guideList.value = [];
}

function getBox(id: string) {
  return _.find(boxList.value, function (it: any) {
    return _.get(it, "id") === id;
  }) || null;
}

function setItm(id: string, items: any[], nextVal?: any) {
  var box = getBox(id);

  if (!box) {
    return;
  }

  _.set(box, "itemList", mkOpt(items));

  if (!_.isNil(nextVal)) {
    _.set(box, "val", nextVal);
    _.set(box, "prvVal", nextVal);
  }
}

function setVal(id: string, val: any) {
  var box = getBox(id);

  if (!box) {
    return;
  }

  _.set(box, "val", val);
}

function rstVal(id: string) {
  var box = getBox(id);

  if (!box) {
    return;
  }

  _.set(box, "val", _.get(box, "prvVal"));
}

async function callApi(payload: any) {
  ui.value.loading = true;
  ui.value.msg = "API 호출 준비중";
  console.log("[select-page] api", payload);

  return new Promise(function (resolve) {
    window.setTimeout(function () {
      ui.value.loading = false;
      ui.value.msg = "API 호출 완료";
      resolve({
        ok: true,
      });
    }, 180);
  });
}

async function chg(id: string, nextVal: any) {
  var box = getBox(id);

  if (!box) {
    return;
  }

  var curVal = _.get(box, "val");
  var prvVal = _.get(box, "prvVal");
  var mode = _.get(box, "mode", "free");

  if (String(curVal) === String(nextVal)) {
    return;
  }

  _.set(box, "prvVal", curVal);
  _.set(box, "val", nextVal);
  ui.value.msg = `${_.get(box, "label")} 항목을 ${String(nextVal)} 로 변경했습니다.`;

  if (mode === "back") {
    window.alert("이 항목은 변경할 수 없어 이전 선택값으로 복원합니다.");
    _.set(box, "val", prvVal);
    ui.value.msg = `${_.get(box, "label")} 항목은 이전 선택값으로 복원되었습니다.`;
    return;
  }

  if (mode === "back-api") {
    window.alert("안내 후 이전 선택값으로 되돌리고 API를 호출합니다.");
    _.set(box, "val", prvVal);
    ui.value.msg = `${_.get(box, "label")} 항목은 이전 선택값으로 복원되고 API를 호출했습니다.`;

    await callApi({
      src: ui.value.src,
      boxId: id,
      curVal: curVal,
      reqVal: nextVal,
      act: "restore",
    });

    return;
  }

  _.set(box, "prvVal", nextVal);
  ui.value.msg = `${_.get(box, "label")} 항목이 ${String(nextVal)} 로 확정되었습니다.`;

  await callApi({
    src: ui.value.src,
    boxId: id,
    curVal: curVal,
    reqVal: nextVal,
    act: "change",
  });
}

function boot(qry?: Record<string, any>) {
  rst();

  ui.value.src = String(_.get(qry, "src", "direct"));
  ui.value.msg = "셀렉트 샘플을 불러왔습니다.";

  guideList.value = [
    mkGuide("free", "FREE", "변경을 그대로 유지하고 API를 호출합니다."),
    mkGuide("back", "BACK", "안내 후 이전에 선택했던 값으로 복원합니다."),
    mkGuide("back-api", "BACK + API", "안내 후 복원하고 별도 API 호출도 함께 수행합니다."),
  ];

  boxList.value = [
    mkBox(
      "job",
      "직업",
      [
        { label: "사무직", value: "office" },
        { label: "현장직", value: "field" },
        { label: "운전직", value: "drive" },
      ],
      "office",
      "free",
      "가장 일반적인 동작입니다. 선택을 바꾸면 새 값이 그대로 유지됩니다.",
    ),
    mkBox(
      "pay",
      "납입방법",
      [
        { label: "월납", value: "month" },
        { label: "연납", value: "year" },
      ],
      "month",
      "back",
      "변경 시 허용되지 않는 케이스를 가정한 예시입니다. 이전 값으로 바로 복원됩니다.",
    ),
    mkBox(
      "plan",
      "플랜",
      [
        { label: "기본형", value: "basic" },
        { label: "표준형", value: "std" },
        { label: "고급형", value: "high" },
      ],
      "std",
      "back-api",
      "복원과 함께 후처리 API를 호출하는 케이스를 표현합니다.",
    ),
  ];
}

const data = proxyRefs({
  ui: ui,
  boxList: boxList,
  guideList: guideList,
  tools: {
    boot: boot,
    chg: chg,
    setItm: setItm,
    setVal: setVal,
    rstVal: rstVal,
    getBox: getBox,
  },
});

export const selectPageSvc = {
  getData: function () {
    return data;
  },
};
