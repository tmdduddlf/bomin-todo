import _ from 'lodash'
import { extractPremium } from './productFcareService'
import type {
  CalcInput,
  CalcResultItem,
  FcareRecommendation,
  RecommendPlan,
  RecommendPlanResponse,
  RecommendTreaty
} from '../types/direct'

export function createPlanDrafts(
  seedResult: CalcResultItem,
  response: RecommendPlanResponse
): FcareRecommendation[] {
  checkResponse(response)

  const plans = response.planList
  const list: FcareRecommendation[] = []

  for (const plan of plans) {
    const draft = createDraft(seedResult, plan)
    list.push(draft)
  }

  return list
}

export function fillPlanPrice(
  plan: FcareRecommendation,
  results: CalcResultItem[]
): FcareRecommendation {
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

function createDraft(seedResult: CalcResultItem, plan: RecommendPlan) {
  const planNo = Number(_.get(plan, 'planNo', 0))
  const planName = getPlanName(plan)
  const treatyList = getTreatyList(plan)
  const input = createInput(seedResult, planNo, treatyList)

  return {
    planNo,
    planName,
    label: planName,
    premium: null,
    pricingMessage: '운영 API single 재계산 대기',
    input,
    results: [],
    treatyList,
    treatyCount: treatyList.length
  }
}

function createInput(
  seedResult: CalcResultItem,
  planNo: number,
  treatyList: RecommendTreaty[]
): CalcInput {
  const seedInput = _.get(seedResult, 'inputObj', {}) as CalcInput
  const input = copyData(seedInput)
  const seedTreatyList = listSeedTreaty(input)

  input.planType = 'single'
  input.selectedPackageTab = 'SF'
  input.selectedCcPackageIndex = '2'
  input.planIndex = '2'
  input.calculateTargetList = [0]
  input.packageNm = getPlanNameByNo(planNo)
  input.recommendPlanNo = planNo
  input.treatyList = copyData(_.get(input, 'treatyList', []))
  input.treatyRequestList = createReqList(planNo, seedTreatyList, treatyList)

  return input
}

function createReqList(
  planNo: number,
  seedTreatyList: Record<string, unknown>[],
  treatyList: RecommendTreaty[]
) {
  const list: Record<string, unknown>[] = []

  for (const treaty of treatyList) {
    const seedTreaty = findSeedTreaty(seedTreatyList, treaty.treatyCode)

    if (_.isNil(seedTreaty)) {
      const message = `추천설계 ${planNo} 특약 매칭 실패: ${treaty.treatyCode}`
      throw new Error(message)
    }

    const title = _.get(seedTreaty, 'trtyNm')
    const id = _.get(seedTreaty, 'id')
    const joinAmount = String(treaty.joinAmount)

    list.push({
      title,
      id,
      joinAmount
    })
  }

  return list
}

function findSeedTreaty(seedTreatyList: Record<string, unknown>[], treatyCode: string) {
  for (const item of seedTreatyList) {
    const seedCode = getSeedTreatyCode(item)

    if (seedCode === treatyCode) {
      return item
    }
  }

  return null
}

function getSeedTreatyCode(item: Record<string, unknown>) {
  const trtyCd = _.get(item, 'trtyCd')
  if (!_.isNil(trtyCd) && String(trtyCd)) {
    return String(trtyCd)
  }

  const treatyCode = _.get(item, 'treatyCode')
  if (!_.isNil(treatyCode) && String(treatyCode)) {
    return String(treatyCode)
  }

  return ''
}

function checkResponse(response: RecommendPlanResponse) {
  const planList = _.get(response, 'planList', [])

  if (_.isEmpty(planList)) {
    throw new Error('추천 데이터가 없습니다.')
  }

  const seen: Record<string, boolean> = {}
  let hasPlan1 = false
  let hasPlan2 = false

  for (const plan of planList) {
    const planNo = Number(_.get(plan, 'planNo', 0))

    if (seen[String(planNo)]) {
      throw new Error(`추천설계 ${planNo}이 중복되었습니다.`)
    }

    seen[String(planNo)] = true

    if (planNo === 1) {
      hasPlan1 = true
    }

    if (planNo === 2) {
      hasPlan2 = true
    }

    const treatyList = _.get(plan, 'treatyList', [])
    if (_.isEmpty(treatyList)) {
      throw new Error(`추천설계 ${planNo} 특약 데이터가 없습니다.`)
    }
  }

  if (!hasPlan1) {
    throw new Error('추천설계 1 데이터가 없습니다.')
  }

  if (!hasPlan2) {
    throw new Error('추천설계 2 데이터가 없습니다.')
  }
}

function getTreatyList(plan: RecommendPlan) {
  const source = _.get(plan, 'treatyList', [])
  const list: RecommendTreaty[] = []

  for (const item of source) {
    const treatyCode = String(_.get(item, 'treatyCode', ''))
    const joinAmount = Number(_.get(item, 'joinAmount', 0))

    list.push({
      treatyCode,
      joinAmount
    })
  }

  return list
}

function getPlanName(plan: RecommendPlan) {
  const planName = String(_.get(plan, 'planName', ''))

  if (planName) {
    return planName
  }

  const planNo = Number(_.get(plan, 'planNo', 0))
  return getPlanNameByNo(planNo)
}

function getPlanNameByNo(planNo: number) {
  if (planNo === 1) {
    return '설계 1'
  }

  if (planNo === 2) {
    return '설계 2'
  }

  return `설계 ${planNo}`
}

function listSeedTreaty(input: CalcInput) {
  const list = _.get(input, 'treatyOverviewDtoList', [])

  if (_.isEmpty(list) || !Array.isArray(list)) {
    throw new Error('LT seed 특약 목록이 없습니다.')
  }

  return copyData(list as Record<string, unknown>[])
}

function copyData<T>(value: T): T {
  const json = JSON.stringify(value)
  return JSON.parse(json) as T
}
