import type {
  FocusType,
  GenderCode,
  PayType,
  RecommendPlanResponse
} from '../types/direct'

interface RecommendSearchInput {
  birth: string
  gender: GenderCode
  payType: PayType
  focusType: FocusType
}

export async function getRecommendPlan(input: RecommendSearchInput) {
  const body = {
    birth: input.birth,
    gender: getApiGender(input.gender),
    payType: input.payType,
    focusType: input.focusType
  }

  const response = await fetch('/recommend-api/api/recommend/plans/search', {
    method: 'POST',
    headers: {
      accept: 'application/json',
      'content-type': 'application/json'
    },
    body: JSON.stringify(body)
  })

  if (!response.ok) {
    const message = await getErrorMessage(response)
    throw new Error(message)
  }

  return await response.json() as RecommendPlanResponse
}

function getApiGender(gender: GenderCode) {
  if (gender === '1') {
    return 'M'
  }

  return 'F'
}

async function getErrorMessage(response: Response) {
  try {
    const data = await response.json()
    const message = data.message || data.error || ''
    if (message) {
      return String(message)
    }
  } catch (error) {
    // 오류 본문이 JSON이 아니어도 기본 메시지로 처리합니다.
  }

  return `추천 데이터 조회에 실패했습니다. HTTP ${response.status}`
}
