import { productCalc, updateFcarePlanSimpleInput } from './directApi'
import type {
  CalcInput,
  CalcResultItem,
  FcareProType,
  ProductCalcData,
  ProductMaster,
  ProductPlanTab,
  TabCustomInfo,
  PlanTabCode
} from '../types/direct'

const PACKAGE_TAB_CODES: PlanTabCode[] = ['CC', 'LT', 'SF']
const FALLBACK_PLAN_NAMES = ['인기 HOT', '인기 LITE', '셀프']

export function calculateFcareBasicPlan(proType: FcareProType, input: CalcInput) {
  return productCalc(proType, {
    ...input,
    calculateType: input.calculateType ?? 'CALCULATE_TYPE_ALL'
  })
}

export function calculateFcareRecommendationPlan(proType: FcareProType, input: CalcInput) {
  return productCalc(proType, input)
}

export function recalculateFcareSelfPlan(proType: FcareProType, input: CalcInput) {
  return productCalc(proType, {
    ...input,
    planType: 'single',
    calculateType: 'CALCULATE_TYPE_ALL',
    selectedPackageTab: 'SF',
    packs: 'SF',
    packageNm: '셀프'
  })
}

export function saveFcareSimpleInput(input: CalcInput) {
  return updateFcarePlanSimpleInput({
    ...input,
    selectedPackageTab: 'SF'
  })
}

export function createPlanTabList(
  calcResults: CalcResultItem[],
  productMaster: ProductMaster | null
): ProductPlanTab[] {
  return PACKAGE_TAB_CODES.map((code, index) => {
    const result = calcResults[index] ?? calcResults[calcResults.length - 1]
    const inputObj = clonePlain((result?.inputObj ?? {}) as Record<string, unknown>)
    const planName = resolvePlanName(productMaster, result, index)

    return {
      code,
      index,
      title: `${planName}${formatPremiumSuffix(extractPremium(result))}`,
      packageName: planName,
      premium: extractPremium(result),
      planSeq: String(inputObj.planSeq ?? result?.planSeq ?? '-'),
      inputObj
    }
  })
}

export function createTabCustomInfo(
  calcResults: CalcResultItem[],
  planTabList: ProductPlanTab[],
  activeTabIndex: number
): TabCustomInfo {
  const activeTab = planTabList[activeTabIndex] ?? planTabList[0]
  const activeResult = calcResults[activeTab?.index ?? 0] ?? calcResults[0]

  return {
    activeTabIndex: activeTab?.index ?? 0,
    activePackageTab: activeTab?.code ?? 'CC',
    currentInputObj: clonePlain(
      (activeResult?.inputObj ?? activeTab?.inputObj ?? {}) as Record<string, unknown>
    ),
    calculateResultList: clonePlain(calcResults),
    planTabList: clonePlain(planTabList)
  }
}

export function pickSelfResult(results: CalcResultItem[]) {
  return (
    results.find((item) => String(item.packageNm ?? item.inputObj?.packageNm ?? '').includes('셀프')) ??
    results[2] ??
    results[0]
  )
}

export function mergeSelfResult(baseResults: CalcResultItem[], selfResult: CalcResultItem) {
  const merged = clonePlain(baseResults)

  while (merged.length < 3) {
    merged.push(clonePlain(merged[merged.length - 1] ?? selfResult))
  }

  merged[2] = {
    ...clonePlain(selfResult),
    packageNm: '셀프',
    inputObj: {
      ...(selfResult.inputObj ?? {}),
      packageNm: '셀프',
      selectedPackageTab: 'SF'
    }
  }

  return merged.slice(0, 3)
}

export function extractPremium(result: CalcResultItem | undefined) {
  const raw = result?.premium ?? result?.totPremium ?? result?.inputObj?.premium
  const numeric = Number(String(raw ?? '').replace(/,/g, ''))
  return Number.isFinite(numeric) && numeric > 0 ? numeric : null
}

function resolvePlanName(
  productMaster: ProductMaster | null,
  result: CalcResultItem | undefined,
  index: number
) {
  const resultName = result?.packageNm ?? result?.inputObj?.packageNm
  const resultPlanId = result?.inputObj?.pnId ?? result?.inputObj?.planId
  const planName = findPlanNameById(productMaster, resultPlanId) ?? productMaster?.prdtPlanList?.[index]?.pnNm
  return String(resultName ?? planName ?? FALLBACK_PLAN_NAMES[index]).replace('플랜', '')
}

function findPlanNameById(productMaster: ProductMaster | null, planId: unknown) {
  if (!productMaster || !planId) return null

  for (const plan of productMaster.prdtPlanList ?? []) {
    if (String(plan.pnId) === String(planId)) return plan.pnNm ?? null
  }

  return null
}

function formatPremiumSuffix(value: number | null) {
  return value ? ` ${value.toLocaleString('ko-KR')}원` : ''
}

function clonePlain<T>(value: T): T {
  return JSON.parse(JSON.stringify(value)) as T
}
