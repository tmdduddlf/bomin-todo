<template>
  <section class="page sel-page">
    <header class="sel-hero">
      <div class="sel-hero-copy">
        <div class="eyebrow">SELECT LAB</div>
        <h1>셀렉트 박스 패턴 샘플</h1>
        <p>
          부모가 5개 셀렉트의 아이템과 선택값을 모두 관리하고,
          자식은 표시와 변경 이벤트 전달만 담당합니다.
        </p>
      </div>

      <div class="sel-hero-side">
        <div class="hero-chip">src {{ ui.src }}</div>
        <div class="hero-chip" :class="{ 'is-live': ui.loading }">
          {{ ui.loading ? "API 진행중" : "API 대기중" }}
        </div>
        <button class="button-ghost" type="button" @click="goDash">대시보드</button>
      </div>
    </header>

    <section class="sel-layout">
      <section class="sel-panel">
        <div class="panel-head">
          <div>
            <div class="panel-kicker">Pattern</div>
            <h2>셀렉트 박스 목록</h2>
          </div>
          <span class="panel-badge">{{ boxConfigList.length }} items</span>
        </div>

        <div class="sel-body">
          <article
            v-for="boxConfig in boxConfigList"
            :key="boxConfig.boxId"
            class="sel-box"
          >
            <div class="sel-meta">
              <div>
                <label class="sel-label" :for="boxConfig.boxId">{{ _.get(boxConfig, "label", "") }}</label>
                <p class="sel-desc">{{ _.get(boxConfig, "desc", "") }}</p>
              </div>
              <span class="sel-mode">{{ String(_.get(boxConfig, "boxId", "")).toUpperCase() }}</span>
            </div>

            <BaseSelectBox
              :box-id="String(_.get(boxConfig, 'boxId', ''))"
              :items="_.get(itemMap, _.get(boxConfig, 'boxId', ''), [])"
              :model-value="String(_.get(selected, _.get(boxConfig, 'boxId', ''), ''))"
              :change-fn="onSelectChange"
            />

            <div class="sel-foot">
              <span>현재값 {{ String(_.get(selected, _.get(boxConfig, "boxId", ""), "")) }}</span>
              <span>아이템수 {{ _.get(_.get(itemMap, _.get(boxConfig, "boxId", ""), []), "length", 0) }}</span>
            </div>
          </article>
        </div>
      </section>

      <aside class="sel-side">
        <section class="sel-note">
          <div class="panel-kicker">Flow</div>
          <h3>현재 상태</h3>
          <p>{{ ui.msg }}</p>
        </section>

        <section class="sel-guide">
          <div class="panel-kicker">Mode</div>
          <h3>동작 규칙</h3>

          <article
            v-for="guide in guideList"
            :key="guide.mode"
            class="guide-card"
          >
            <strong>{{ guide.title }}</strong>
            <span>{{ guide.text }}</span>
          </article>
        </section>
      </aside>
    </section>
  </section>
</template>

<script setup lang="ts">
import _ from "lodash";
import { ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import BaseSelectBox from "../components/common/BaseSelectBox.vue";

const route = useRoute();
const router = useRouter();

const boxConfigList = [
  {
    boxId: "planType",
    label: "플랜 유형",
    desc: "PREMIUM 선택 시 다른 셀렉트 아이템도 함께 바뀝니다.",
  },
  {
    boxId: "payMethod",
    label: "납입 방법",
    desc: "YEARLY 선택 시 납입기간이 다시 계산됩니다.",
  },
  {
    boxId: "napTerm",
    label: "납입 기간",
    desc: "다른 셀렉트 규칙에 의해 목록과 선택값이 보정됩니다.",
  },
  {
    boxId: "joinAmount",
    label: "가입 금액",
    desc: "최종 가입금액이 3,000만원을 넘으면 전체 상태를 원복합니다.",
  },
  {
    boxId: "riderYn",
    label: "특약 가입 여부",
    desc: "특약 가입 여부에 따라 가입금액 목록이 달라집니다.",
  },
];

const baseItemMap = {
  planType: [
    { label: "기본형", value: "BASIC" },
    { label: "표준형", value: "STANDARD" },
    { label: "프리미엄형", value: "PREMIUM" },
  ],
  payMethod: [
    { label: "월납", value: "MONTHLY" },
    { label: "연납", value: "YEARLY" },
  ],
  napTerm: [
    { label: "10년납", value: "10" },
    { label: "20년납", value: "20" },
    { label: "30년납", value: "30" },
  ],
  joinAmount: [
    { label: "1,000만원", value: "10000000" },
    { label: "2,000만원", value: "20000000" },
    { label: "3,000만원", value: "30000000" },
    { label: "4,000만원", value: "40000000" },
  ],
  riderYn: [
    { label: "가입", value: "Y" },
    { label: "미가입", value: "N" },
  ],
};

const guideList = [
  {
    mode: "premium",
    title: "PREMIUM",
    text: "프리미엄형이면 납입기간, 가입금액, 특약가입여부 목록이 다시 만들어집니다.",
  },
  {
    mode: "yearly",
    title: "YEARLY",
    text: "연납이면 납입기간이 20년납만 남도록 다시 만들어집니다.",
  },
  {
    mode: "rider",
    title: "RIDER",
    text: "특약 가입이면 가입금액이 1천/2천만원만 가능하도록 다시 만들어집니다.",
  },
  {
    mode: "reject",
    title: "REJECT",
    text: "최종 가입금액이 3,000만원을 넘으면 alert 후 변경 전 selected와 itemMap 전체를 원복합니다.",
  },
];

const ui = ref<any>({
  loading: false,
  msg: "셀렉트 샘플을 불러왔습니다.",
  src: "direct",
});

const selected = ref<any>({
  planType: "STANDARD",
  payMethod: "MONTHLY",
  napTerm: "20",
  joinAmount: "20000000",
  riderYn: "Y",
});

const itemMap = ref<any>({});

watch(
  function () {
    return route.query.src;
  },
  function (src) {
    ui.value.src = String(src || "direct");
  },
  {
    immediate: true,
  },
);

// 선택값을 기준으로 5개 셀렉트 아이템 목록을 다시 만든다.
function buildItemMap(curSelected: any) {
  const nextItemMap = _.cloneDeep(baseItemMap);
  const workSelected = _.cloneDeep(curSelected);

  if (_.eq(_.get(workSelected, "planType", ""), "PREMIUM")) {
    nextItemMap.napTerm = [
      { label: "20년납", value: "20" },
      { label: "30년납", value: "30" },
    ];
    nextItemMap.joinAmount = [
      { label: "2,000만원", value: "20000000" },
      { label: "3,000만원", value: "30000000" },
      { label: "4,000만원", value: "40000000" },
    ];
    nextItemMap.riderYn = [
      { label: "미가입", value: "N" },
    ];

    if (_.isEmpty(nextItemMap.riderYn) === false) {
      workSelected.riderYn = String(_.get(nextItemMap, "riderYn[0].value", ""));
    }
  }

  if (_.eq(_.get(workSelected, "payMethod", ""), "YEARLY")) {
    nextItemMap.napTerm = [
      { label: "20년납", value: "20" },
    ];
  }

  if (_.eq(_.get(workSelected, "riderYn", ""), "Y")) {
    nextItemMap.joinAmount = [
      { label: "1,000만원", value: "10000000" },
      { label: "2,000만원", value: "20000000" },
    ];
  }

  return nextItemMap;
}

// 새 아이템 목록에 없는 선택값은 첫 번째 값으로 보정한다.
function normalizeSelected(curSelected: any, curItemMap: any) {
  const nextSelected = _.cloneDeep(curSelected);
  let items = [];
  let item = {};
  let hasValue = false;
  let boxId = "";
  let j = 0;

  for (const boxConfig of boxConfigList) {
    boxId = String(_.get(boxConfig, "boxId", ""));
    items = _.get(curItemMap, boxId, []);

    if (_.isEmpty(items)) {
      nextSelected[boxId] = "";
      continue;
    }

    hasValue = false;

    for (j = 0; j < items.length; j += 1) {
      item = _.get(items, j, {});

      if (_.eq(String(_.get(item, "value", "")), String(_.get(nextSelected, boxId, "")))) {
        hasValue = true;
        break;
      }
    }

    if (hasValue === false) {
      nextSelected[boxId] = String(_.get(items, "[0].value", ""));
    }
  }

  return nextSelected;
}

// 최종 상태가 업무적으로 허용되지 않는지 검사한다.
function isRejectState(curSelected: any) {
  return Number(_.get(curSelected, "joinAmount", 0)) > 30000000;
}

// selected 와 itemMap 을 한 번에 반영한다.
function setState(nextSelected: any, nextItemMap: any) {
  let boxId = "";

  for (const boxConfig of boxConfigList) {
    boxId = String(_.get(boxConfig, "boxId", ""));
    selected.value[boxId] = String(_.get(nextSelected, boxId, ""));
    itemMap.value[boxId] = _.get(nextItemMap, boxId, []);
  }
}

function onSelectChange(payload: any) {
  const prevSelected = _.cloneDeep(selected.value);
  const prevItemMap = _.cloneDeep(itemMap.value);
  const draftSelected = _.cloneDeep(selected.value);
  let nextItemMap = {};
  let nextSelected = {};

  if (_.eq(String(_.get(payload, "prevValue", "")), String(_.get(payload, "nextValue", "")))) {
    return true;
  }

  draftSelected[String(_.get(payload, "boxId", ""))] = String(_.get(payload, "nextValue", ""));

  nextItemMap = buildItemMap(draftSelected);
  nextSelected = normalizeSelected(draftSelected, nextItemMap);

  if (isRejectState(nextSelected)) {
    window.alert("가입금액은 최대 3,000만원까지 선택할 수 있습니다.");
    setState(prevSelected, prevItemMap);
    ui.value.loading = false;
    ui.value.msg = `${findBoxLabel(_.get(payload, "boxId", ""))} 변경이 취소되어 이전 상태로 복원되었습니다.`;
    return false;
  }

  setState(nextSelected, nextItemMap);
  ui.value.loading = false;
  ui.value.msg = `${findBoxLabel(_.get(payload, "boxId", ""))} 변경을 반영했습니다.`;
  return true;
}

function findBoxLabel(boxId: string) {
  const boxConfig = _.find(boxConfigList, function (item: any) {
    return _.eq(String(_.get(item, "boxId", "")), String(boxId || ""));
  });

  return String(_.get(boxConfig, "label", ""));
}

function initState() {
  const nextItemMap = buildItemMap(selected.value);
  const nextSelected = normalizeSelected(selected.value, nextItemMap);

  setState(nextSelected, nextItemMap);
}

function goDash() {
  router.push("/");
}

initState();

watch(
    () => _.cloneDeep(itemMap.value),
    (newVal, oldVal) => {
        const isChanged = !_.isEqual(oldVal, newVal)

        if (!isChanged) {
            console.log("변경없음")
        } else {
            console.log("변경됨")
        }

        console.log('[itemMap 변경]', { oldVal, newVal })
        console.trace('[itemMap 변경 추적]')

        // const diffs = diffAny(oldVal, newVal)
        //
        // if (_.isEmpty(diffs)) {
        //     console.log('[변경 감지] 값 차이 없음')
        //     return
        // }
        //
        // console.log('[변경 감지] 달라진 값')
        // console.table(diffs)
    },
    { deep: true },
)

function diffAny(oldVal: any, newVal: any): any[] {
    const oldFlat = flattenAny(oldVal)
    const newFlat = flattenAny(newVal)

    const keys = _.union(_.keys(oldFlat), _.keys(newFlat))
    const diffs: any[] = []

    for (let i = 0; i < keys.length; i++) {
        const key = keys[i]

        if (_.isEqual(oldFlat[key], newFlat[key])) {
            continue
        }

        diffs.push({
            path: key,
            oldValue: oldFlat[key],
            newValue: newFlat[key],
        })
    }

    return diffs
}

function flattenAny(value: any, prefix = 'root'): any {
    const result: any = {}

    if (_.isArray(value)) {
        for (let i = 0; i < value.length; i++) {
            _.assign(result, flattenAny(value[i], `${prefix}[${i}]`))
        }

        if (_.isEmpty(value)) {
            result[prefix] = []
        }

        return result
    }

    if (_.isPlainObject(value)) {
        const keys = _.keys(value)

        for (let i = 0; i < keys.length; i++) {
            const key = keys[i]
            _.assign(result, flattenAny(value[key], `${prefix}.${key}`))
        }

        if (_.isEmpty(value)) {
            result[prefix] = {}
        }

        return result
    }

    result[prefix] = value
    return result
}
</script>

<style scoped>
.sel-page {
  display: grid;
  gap: 20px;
  padding-bottom: 80px;
  width: 100%;
}

.sel-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(260px, 0.6fr);
  gap: 18px;
  padding: 28px;
  border: 3px solid #102216;
  border-radius: 32px;
  background:
    radial-gradient(circle at top left, rgba(255, 214, 125, 0.82), transparent 28%),
    linear-gradient(135deg, #fff7df 0%, #ffffff 52%, #e8f3e3 100%);
  box-shadow: 10px 10px 0 rgba(16, 34, 22, 0.18);
}

.sel-hero-copy {
  display: grid;
  gap: 8px;
}

.sel-hero-copy h1 {
  margin: 2px 0 4px;
  font-size: clamp(34px, 5vw, 54px);
  line-height: 0.98;
  letter-spacing: -0.03em;
}

.sel-hero-copy p {
  margin: 0;
  max-width: 620px;
  color: #415246;
  line-height: 1.6;
}

.eyebrow {
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.14em;
}

.sel-hero-side {
  display: grid;
  gap: 12px;
  align-content: start;
  justify-items: stretch;
  max-width: 320px;
  margin-left: auto;
}

.hero-chip {
  padding: 12px 14px;
  border: 3px solid #102216;
  border-radius: 18px;
  background: #fffef7;
  font-size: 13px;
  font-weight: 900;
}

.hero-chip.is-live {
  background: #102216;
  color: #fffef7;
}

.sel-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(300px, 0.75fr);
  gap: 20px;
}

.sel-panel,
.sel-note,
.sel-guide {
  padding: 20px;
  border: 3px solid #102216;
  border-radius: 28px;
  background: #fff;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.14);
}

.sel-side {
  display: grid;
  gap: 18px;
  align-content: start;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  align-items: flex-start;
  margin-bottom: 18px;
}

.panel-head h2,
.sel-note h3,
.sel-guide h3 {
  margin: 4px 0 0;
}

.panel-kicker {
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #526359;
}

.panel-badge {
  padding: 8px 10px;
  border: 3px solid #102216;
  border-radius: 999px;
  background: #102216;
  color: #fffef7;
  font-size: 12px;
  font-weight: 900;
}

.sel-body {
  display: grid;
  gap: 18px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.sel-box {
  display: grid;
  gap: 12px;
  padding: 18px;
  border: 3px solid #102216;
  border-radius: 24px;
  background:
    radial-gradient(circle at top left, rgba(255, 210, 117, 0.45), transparent 36%),
    #fffef7;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.14);
}

.sel-meta {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.sel-label {
  font-size: 13px;
  font-weight: 900;
  display: block;
}

.sel-desc {
  margin: 6px 0 0;
  color: #4b5e52;
  font-size: 13px;
  line-height: 1.45;
}

.sel-mode {
  flex: none;
  padding: 8px 10px;
  border: 3px solid #102216;
  border-radius: 999px;
  background: #102216;
  color: #fffef7;
  font-size: 11px;
  font-weight: 900;
}

.sel-note {
  display: grid;
  gap: 8px;
}

.sel-note p {
  margin: 0;
  color: #3d4f44;
  line-height: 1.55;
}

.sel-guide {
  display: grid;
  gap: 12px;
}

.guide-card {
  display: grid;
  gap: 6px;
  padding: 14px;
  border: 3px solid #102216;
  border-radius: 20px;
  background: #fff9ea;
}

.guide-card strong {
  font-size: 13px;
}

.guide-card span {
  color: #45564a;
  font-size: 13px;
  line-height: 1.45;
}

.sel-foot {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  color: #5b6b61;
  font-size: 12px;
  font-weight: 700;
}

@media (max-width: 1040px) {
  .sel-layout {
    grid-template-columns: minmax(0, 1fr);
  }

  .sel-side {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 860px) {
  .sel-hero,
  .sel-body,
  .sel-side {
    grid-template-columns: minmax(0, 1fr);
  }

  .sel-hero-side {
    max-width: none;
    margin-left: 0;
  }
}

@media (max-width: 640px) {
  .sel-hero,
  .sel-panel,
  .sel-note,
  .sel-guide {
    padding: 18px;
    border-radius: 24px;
  }

  .sel-hero-copy h1 {
    font-size: 34px;
  }
}

@media (max-width: 720px) {
  .sel-meta,
  .sel-foot {
    display: grid;
  }
}
</style>
