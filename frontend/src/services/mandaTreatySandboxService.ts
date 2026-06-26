import _ from "lodash";
import { API_BASE } from "../api";

// 서버에서 샌드박스 기본 데이터를 가져온다.
export async function loadMandaTreatySandboxSeed() {
  const res = await fetch(`${API_BASE}/api/sandbox/manda-treaty/seed`);

  if (!res.ok) {
    throw new Error("샌드박스 데이터를 불러오지 못했습니다.");
  }

  return res.json();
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

// 특약 값을 활성상태와 가입금액 기준으로 바꾼다.
export function changeTreaty(treatyList: any[], treatyId: number, enabled: any, joinAmount: number) {
  const treaty = findTreatyById(treatyList, treatyId);

  if (_.isEmpty(treaty)) {
    return;
  }

  treaty.enabled = enabled;
  treaty.joinAmount = Number(joinAmount || 0);
}
