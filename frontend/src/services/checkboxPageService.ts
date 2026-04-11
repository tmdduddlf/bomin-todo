import { ref } from "vue";
import _ from "lodash";

export const ui = ref({
  loading: false,
  msg: "",
  src: "direct",
});

export const boxList = ref<any[]>([]);
export const guideList = ref<any[]>([]);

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

function mkBox(id: string, label: string, items: any[], value: any[], mode?: string, desc?: string) {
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

function getBox(id: string) {
  return _.find(boxList.value, function (it: any) {
    return _.get(it, "id") === id;
  }) || null;
}

async function callApi(payload: any) {
  ui.value.loading = true;
  ui.value.msg = "API 호출 준비중";
  console.log("[checkbox-page] api", payload);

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

export async function chg(id: string, nextVal: string[]) {
  var box = getBox(id);

  if (!box) {
    return;
  }

  var curVal = _.get(box, "val", []);
  var prvVal = _.get(box, "prvVal", []);
  var mode = _.get(box, "mode", "free");

  // Check if values are actually different
  if (_.isEqual(curVal, nextVal)) {
    return;
  }

  _.set(box, "prvVal", curVal);
  _.set(box, "val", nextVal);
  ui.value.msg = `${_.get(box, "label")} 항목을 ${nextVal.join(", ")} 로 변경했습니다.`;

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
  ui.value.msg = `${_.get(box, "label")} 항목이 ${nextVal.join(", ")} 로 확정되었습니다.`;

  await callApi({
    src: ui.value.src,
    boxId: id,
    curVal: curVal,
    reqVal: nextVal,
    act: "change",
  });
}

function seed() {
  guideList.value = [
    mkGuide("free", "FREE", "변경을 그대로 유지하고 API를 호출합니다."),
    mkGuide("back", "BACK", "안내 후 이전에 선택했던 값으로 복원합니다."),
    mkGuide("back-api", "BACK + API", "안내 후 복원하고 별도 API 호출도 함께 수행합니다."),
  ];

  boxList.value = [
    mkBox(
      "interests",
      "관심사",
      [
        { label: "기술", value: "tech" },
        { label: "디자인", value: "design" },
        { label: "비즈니스", value: "business" },
        { label: "마케팅", value: "marketing" },
      ],
      [],
      "free",
      "가장 일반적인 동작입니다. 여러 항목을 선택/해제할 수 있습니다.",
    ),
    mkBox(
      "notification-types",
      "알림 유형",
      [
        { label: "이메일", value: "email" },
        { label: "SMS", value: "sms" },
        { label: "푸시", value: "push" },
      ],
      ["email", "push"],
      "back",
      "변경 시 허용되지 않는 케이스를 가정한 예시입니다. 이전 값으로 바로 복원됩니다.",
    ),
    mkBox(
      "preferred-days",
      "선호 요일",
      [
        { label: "월요일", value: "mon" },
        { label: "화요일", value: "tue" },
        { label: "수요일", value: "wed" },
        { label: "목요일", value: "thu" },
        { label: "금요일", value: "fri" },
      ],
      ["mon", "wed", "fri"],
      "back-api",
      "복원과 함께 후처리 API를 호출하는 케이스를 표현합니다.",
    ),
  ];
}

export function setSrc(src?: any) {
  ui.value.loading = false;
  ui.value.src = String(src || "direct");
  ui.value.msg = "체크박스 샘플을 불러왔습니다.";
}

seed();
