import _ from "lodash";

const sandboxSeed = {
  mandaTreatyMap: {
    "1": [2],
    "2": [1],
    "62": [63],
    "63": [62],
  },
  treatyList: [
    { treatyId: 1, treatyName: "상해입원", activeYn: "Y", joinAmount: 1000 },
    { treatyId: 2, treatyName: "상해수술", activeYn: "Y", joinAmount: 1000 },
    { treatyId: 62, treatyName: "암진단", activeYn: "N", joinAmount: 0 },
    { treatyId: 63, treatyName: "암수술", activeYn: "N", joinAmount: 0 },
  ],
  userChangedTreatyList: [
    { treatyId: 1, activeYn: "N", joinAmount: 0 },
    { treatyId: 62, activeYn: "Y", joinAmount: 3000 },
  ],
};

// 화면에서 쓸 하드코딩 샌드박스 데이터를 복사해서 준다.
export function loadMandaTreatySandboxSeed() {
  return _.cloneDeep(sandboxSeed);
}

// 특약 아이디로 현재 특약을 찾는다.
export function findTreatyById(treatyList: any[], treatyId: number) {
  for (let i = 0; i < treatyList.length; i += 1) {
    const treaty = _.get(treatyList, i, {});

    if (_.eq(Number(_.get(treaty, "treatyId", 0)), Number(treatyId || 0))) {
      return treaty;
    }
  }

  return {};
}

// 특약 값을 활성여부와 가입금액 기준으로 바꾼다.
export function changeTreaty(treatyList: any[], treatyId: number, activeYn: string, joinAmount: number) {
  const treaty = findTreatyById(treatyList, treatyId);

  if (_.isEmpty(treaty)) {
    return;
  }

  treaty.activeYn = String(activeYn || "N");
  treaty.joinAmount = Number(joinAmount || 0);
}
