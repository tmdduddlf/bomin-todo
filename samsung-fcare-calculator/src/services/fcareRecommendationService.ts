import _ from 'lodash'
import { extractPremium } from './productFcareService'
import type {
  CalcInput,
  CalcResultItem,
  FcareRecommendation,
  GenderCode,
  RecommendationTier
} from '../types/direct'

// 비쌈 설계에서 선택 가능한 가입금액 중 최대값으로 올릴 특약 id 목록입니다.
const HIGH_JOIN_AMOUNT_IDS = [1, 13, 14, 17, 21, 22, 36, 42, 56]

// 저렴 설계에서 기존 가입금액을 유지할 핵심 카테고리 목록입니다.
const LOW_KEEP_CATEGORY_CODES = ['main', 'cancerDiagnosis', 'bheartDiagnosis']

// 연령대별로 추천 카드 문구와 가입금액 변경 방식을 정의한 데이터판입니다.
const RULES: Record<string, any>[] = [
  {
    ageBand: '20-39',
    minAge: 20,
    maxAge: 39,
    gender: 'ALL',
    tiers: {
      low: { label: '저렴', summary: '핵심 진단 중심', amountFactor: 0.7, mode: 'low' },
      standard: { label: '보통', summary: '종합형 라이트 기준', amountFactor: 1, mode: 'standard' },
      high: { label: '비쌈', summary: '진단/치료 보강형', amountFactor: 1.3, mode: 'high' }
    }
  },
  {
    ageBand: '40-59',
    minAge: 40,
    maxAge: 59,
    gender: 'ALL',
    tiers: {
      low: { label: '저렴', summary: '월 보험료 방어형', amountFactor: 0.7, mode: 'low' },
      standard: { label: '보통', summary: '암/뇌/심 균형형', amountFactor: 1, mode: 'standard' },
      high: { label: '비쌈', summary: '주요 치료 보강형', amountFactor: 1.3, mode: 'high' }
    }
  },
  {
    ageBand: '60-80',
    minAge: 60,
    maxAge: 80,
    gender: 'ALL',
    tiers: {
      low: { label: '저렴', summary: '가입 가능성 우선형', amountFactor: 0.7, mode: 'low' },
      standard: { label: '보통', summary: '주요 치료 균형형', amountFactor: 1, mode: 'standard' },
      high: { label: '비쌈', summary: '고액 담보 보강형', amountFactor: 1.3, mode: 'high' }
    }
  }
]

export function createPlanDrafts(
  seedResult: CalcResultItem,
  insuranceAge: number,
  gender: GenderCode
): FcareRecommendation[] {
  // 고객 나이/성별에 맞는 추천 데이터판을 고릅니다.
  const rule = findRule(insuranceAge, gender)
  const tiers: RecommendationTier[] = ['low', 'standard', 'high']
  const list: FcareRecommendation[] = []

  for (const tier of tiers) {
    const tierList = _.get(rule, 'tiers', {})
    const tierInfo = _.get(tierList, tier, {})
    const label = String(_.get(tierInfo, 'label', ''))
    const summary = String(_.get(tierInfo, 'summary', ''))
    const amountFactor = Number(_.get(tierInfo, 'amountFactor', 1))
    const ageBand = String(_.get(rule, 'ageBand', ''))

    // LT seed 결과를 복사해 추천 등급별 single 재계산 입력으로 바꿉니다.
    const input = createInput(seedResult, tier, tierInfo)

    list.push({
      tier,
      label,
      summary,
      amountFactor,
      premium: null,
      pricingMessage: '운영 API single 재계산 대기',
      ageBand,
      gender,
      input,
      results: []
    })
  }

  return list
}

export function fillPlanPrice(
  plan: FcareRecommendation,
  results: CalcResultItem[]
): FcareRecommendation {
  // single 재계산은 응답 1건이 정상이라 첫 번째 결과만 추천 카드에 연결합니다.
  const result = results[0]

  if (_.isNil(result)) {
    return {
      ...plan,
      premium: null,
      pricingMessage: '운영 API single 결과 없음',
      results: []
    }
  }

  const premium = extractPremium(result)
  const copiedResult = copyData(result)

  return {
    ...plan,
    premium,
    pricingMessage: '운영 API single 계산값',
    results: [copiedResult]
  }
}

function findRule(insuranceAge: number, gender: GenderCode) {
  // 현재 고객이 속한 연령대와 성별 조건에 맞는 추천 규칙을 찾습니다.
  for (const rule of RULES) {
    const minAge = Number(_.get(rule, 'minAge', 0))
    const maxAge = Number(_.get(rule, 'maxAge', 0))
    const ruleGender = String(_.get(rule, 'gender', 'ALL'))
    const isAgeMatched = insuranceAge >= minAge && insuranceAge <= maxAge
    const isGenderMatched = ruleGender === 'ALL' || ruleGender === gender

    if (isAgeMatched && isGenderMatched) {
      return rule
    }
  }

  return RULES[1]
}

function createInput(
  seedResult: CalcResultItem,
  tier: RecommendationTier,
  tierInfo: Record<string, any>
): CalcInput {
  // 운영 API 입력 원본이 망가지지 않도록 seed inputObj를 깊은 복사합니다.
  const seedInput = _.get(seedResult, 'inputObj', {}) as CalcInput
  const input = copyData(seedInput)
  const treatyList = listTreaty(input)
  const amountFactor = Number(_.get(tierInfo, 'amountFactor', 1))
  const mode = String(_.get(tierInfo, 'mode', 'standard'))
  const originTreatyList = _.get(input, 'treatyList', []) as unknown[]
  const copiedTreatyList = copyData(originTreatyList)

  // 추천설계는 템플릿이 아니라 셀프 탭 single 재계산으로 호출합니다.
  input.planType = 'single'
  input.selectedPackageTab = 'SF'
  input.selectedCcPackageIndex = '2'
  input.planIndex = '2'
  input.calculateTargetList = [0]
  input.packageNm = '셀프'
  input.recommendationTier = tier
  input.recommendationAmountFactor = amountFactor
  input.treatyList = copiedTreatyList
  // 특약별 가입금액 변경 규칙을 적용해 API에 보낼 treatyRequestList를 만듭니다.
  input.treatyRequestList = createReqList(treatyList, mode)

  return input
}

function createReqList(items: Record<string, unknown>[], mode: string) {
  // 운영 API가 받는 최소 형태인 title, id, joinAmount 배열로 변환합니다.
  const list: Record<string, unknown>[] = []

  for (const item of items) {
    const title = _.get(item, 'trtyNm')
    const id = _.get(item, 'id')
    const joinAmount = getJoinAmt(item, mode)

    list.push({
      title,
      id,
      joinAmount
    })
  }

  return list
}

function getJoinAmt(item: Record<string, unknown>, mode: string) {
  // 저렴은 핵심 카테고리 외 특약을 0원으로 낮춥니다.
  const category = String(_.get(item, 'categoryCd', ''))
  const rawId = _.get(item, 'id')
  const id = Number(rawId)
  const joinAmount = _.get(item, 'joinAmount', '0')

  if (mode === 'low' && !LOW_KEEP_CATEGORY_CODES.includes(category)) {
    return '0'
  }

  // 비쌈은 지정한 특약 id만 선택 가능한 최대 가입금액으로 올립니다.
  if (mode === 'high' && HIGH_JOIN_AMOUNT_IDS.includes(id)) {
    return getMaxAmt(item)
  }

  return String(joinAmount)
}

function getMaxAmt(item: Record<string, unknown>) {
  // selectableJoinAmounts 안에서 숫자로 비교 가능한 가장 큰 가입금액을 찾습니다.
  const values = _.get(item, 'selectableJoinAmounts', [])
  const joinAmount = _.get(item, 'joinAmount', 0)
  let max = Number(joinAmount)

  if (!Array.isArray(values)) {
    return String(max)
  }

  for (const value of values) {
    const numericValue = Number(value)
    if (Number.isFinite(numericValue) && numericValue > max) {
      max = numericValue
    }
  }

  return String(max)
}

function listTreaty(input: CalcInput) {
  // seed 결과 안의 특약 목록이 없으면 추천 입력을 만들 수 없으므로 빈 배열로 방어합니다.
  const list = _.get(input, 'treatyOverviewDtoList', [])

  if (_.isEmpty(list) || !Array.isArray(list)) {
    return []
  }

  const treatyList = list as Record<string, unknown>[]
  return copyData(treatyList)
}

function copyData<T>(value: T): T {
  // API 응답 객체를 직접 수정하지 않기 위해 JSON 기반으로 단순 깊은 복사합니다.
  const json = JSON.stringify(value)
  return JSON.parse(json) as T
}
