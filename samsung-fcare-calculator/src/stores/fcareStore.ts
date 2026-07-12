import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import _ from 'lodash'
import { getProductGroup, getProductMaster } from '../services/directApi'
import {
  buildFcareCalcInput,
  checkJoinAge,
  getBirthError,
  getInsuranceAge
} from '../services/fcareCalculator'
import {
  createPlanDrafts,
  fillPlanPrice
} from '../services/fcareRecommendationService'
import { getRecommendPlan } from '../services/recommendApi'
import {
  calculateFcareBasicPlan,
  calculateFcareRecommendationPlan,
  createPlanTabList,
  createTabCustomInfo,
  mergeSelfResult,
  pickSelfResult
} from '../services/productFcareService'
import type {
  CalcInput,
  CalcResultItem,
  FcareRecommendation,
  FcareProType,
  FocusType,
  GenderCode,
  PayType,
  ProductPlanTab,
  ProductGroup,
  ProductMaster,
  TabCustomInfo
} from '../types/direct'

export const useFcareStore = defineStore('fcare', function createStore() {
  // 상품 화면, 추천 모달, 결과 화면이 함께 쓰는 최소 상태값입니다.
  const productGroup = ref<ProductGroup | null>(null)
  const product = ref<ProductMaster | null>(null)
  const proType = ref<FcareProType>('106')
  const birth = ref('')
  const gender = ref<GenderCode>('1')
  const payType = ref<PayType>('MID')
  const focusType = ref<FocusType>('BALANCED')
  const calcInput = ref<CalcInput | null>(null)
  const calcResults = ref<CalcResultItem[]>([])
  const baseResults = ref<CalcResultItem[]>([])
  const planTabList = ref<ProductPlanTab[]>([])
  const tabCustomInfo = ref<TabCustomInfo | null>(null)
  const tabIndex = ref(0)
  const plans = ref<FcareRecommendation[]>([])
  const isRecoOpen = ref(false)
  const selectedPlan = ref<FcareRecommendation | null>(null)
  const loading = ref(false)
  const errorMessage = ref('')
  const currentView = ref<'product' | 'result'>('product')

  // 생년월일 8자리가 입력되면 화면 표시와 추천 데이터판 선택에 쓸 보험나이를 계산합니다.
  const insuranceAge = computed(getAge)

  const productName = computed(getName)

  const mainPrice = computed(getPrice)

  function getAge() {
    if (birth.value.length !== 8) return null
    const age = getInsuranceAge(birth.value)
    return Number.isFinite(age) ? age : null
  }

  function getName() {
    const name = _.get(product.value, 'prdt.ifmtyDrtPrdtNm', '')
    return name
      ? `${name}보험`
      : '삼성 팩 건강보험'
  }

  function getPrice() {
    const result = calcResults.value[tabIndex.value] ?? calcResults.value[0]
    const raw = _.get(result, 'premium')
      ?? _.get(result, 'totPremium')
      ?? _.get(result, 'inputObj.premium')
    const rawText = String(raw ?? '')
    const cleanText = rawText.replace(/,/g, '')
    const numeric = Number(cleanText)

    return Number.isFinite(numeric) && numeric > 0 ? numeric : null
  }

  async function initialize() {
    // 상품 페이지 최초 진입 시 기본 상품 정보만 미리 조회합니다.
    loading.value = true
    errorMessage.value = ''
    try {
      productGroup.value = await getProductGroup()
      product.value = await getProductMaster('106')
    } catch (error) {
      const message = getMessage(error)
      errorMessage.value = message
    } finally {
      loading.value = false
    }
  }

  async function calculate() {
    // 보험료 확인하기 버튼에서 호출되는 진입점입니다.
    const result = await calcReco()
    return result
  }

  async function calcReco() {
    // 생년월일 형식을 먼저 막아 API를 불필요하게 호출하지 않습니다.
    const birthError = getBirthError(birth.value)
    if (birthError) {
      errorMessage.value = birthError
      return false
    }

    loading.value = true
    errorMessage.value = ''

    try {
      // 고객 선택값으로 DB 추천 데이터판을 먼저 조회합니다.
      const birthValue = birth.value
      const genderValue = gender.value
      const payTypeValue = payType.value
      const focusTypeValue = focusType.value
      const recommend = await getRecommendPlan({
        birth: birthValue,
        gender: genderValue,
        payType: payTypeValue,
        focusType: focusTypeValue
      })
      const nextProType = recommend.productType
      const nextProduct = await getProductMaster(nextProType, birthValue)

      proType.value = nextProType
      product.value = nextProduct

      // 운영 상품 마스터 기준 가입 가능 나이를 확인합니다.
      const ageCheck = checkJoinAge(nextProduct, birthValue)
      if (!ageCheck.ok) {
        errorMessage.value = `가입 가능한 나이는 ${ageCheck.minAge}세~${ageCheck.maxAge}세입니다. 현재 보험나이는 ${ageCheck.age}세입니다.`
        return false
      }

      // 기존 운영 계산 API가 받을 기본 입력을 만듭니다.
      const input = buildFcareCalcInput(nextProduct, birthValue, genderValue)
      calcInput.value = input

      // 먼저 템플릿 계산을 1회 호출해 종합형/종합형(라이트) 기준 결과를 받습니다.
      const data = await calculateFcareBasicPlan(nextProType, input)
      const dataList = _.get(data, 'arryData', [])
      baseResults.value = dataList

      if (_.isEmpty(baseResults.value)) {
        errorMessage.value = '계산 결과가 비어 있습니다.'
        return false
      }

      // 추천설계는 LT 결과를 seed로 삼아 DB 추천 single 입력 2건을 만듭니다.
      const seed = findSeed(baseResults.value)
      const drafts = createPlanDrafts(
        seed,
        recommend
      )
      const list = await calcPlans(drafts)

      plans.value = list

      if (_.isEmpty(plans.value)) {
        errorMessage.value = '추천 가능한 API 계산 결과가 없습니다.'
        return false
      }

      // 추천 선택 전에는 기존 템플릿 탭 기준으로 계산기 상태를 세팅합니다.
      calcResults.value = baseResults.value
      const nextPlanTabList = createPlanTabList(baseResults.value, nextProduct)
      const nextTabInfo = createTabCustomInfo(baseResults.value, nextPlanTabList, 0)

      planTabList.value = nextPlanTabList
      tabCustomInfo.value = nextTabInfo
      isRecoOpen.value = true
      return true
    } catch (error) {
      const message = getMessage(error)
      errorMessage.value = message
      return false
    } finally {
      loading.value = false
    }
  }

  async function calcPlans(drafts: FcareRecommendation[]) {
    // 추천설계 2건은 서로 의존하지 않으므로 동시에 계산합니다.
    const jobs: Promise<FcareRecommendation>[] = []

    for (const draft of drafts) {
      jobs.push(calcPlan(draft))
    }

    const list = await Promise.all(jobs)
    return list
  }

  async function calcPlan(draft: FcareRecommendation) {
    // 추천 입력 1건을 운영 single 재계산 API로 계산합니다.
    const currentProType = proType.value
    const input = draft.input
    const apiData = await calculateFcareRecommendationPlan(currentProType, input)
    const apiResults = _.get(apiData, 'arryData', [])
    const plan = fillPlanPrice(draft, apiResults)

    if (_.isEmpty(plan.results) || _.isNil(plan.premium)) {
      const message = `${plan.label} 추천 설계의 API 계산 결과가 없습니다.`
      throw new Error(message)
    }

    return plan
  }

  function resetToProduct() {
    // 결과 화면에서 상품 입력 화면으로 돌아갈 때 모달 상태를 닫습니다.
    currentView.value = 'product'
    isRecoOpen.value = false
  }

  function setBirth(value: string) {
    // 생년월일은 숫자만 8자리까지 보관합니다.
    const numberText = value.replace(/\D/g, '')
    birth.value = numberText.slice(0, 8)
  }

  function setGender(value: GenderCode) {
    // 성별 라디오 변경값을 추천 계산 입력에 반영합니다.
    gender.value = value
  }

  function setPayType(value: PayType) {
    // 보험료 구간 선택값을 DB 추천 조회 조건에 반영합니다.
    payType.value = value
  }

  function setFocusType(value: FocusType) {
    // 집중 보장 선택값을 DB 추천 조회 조건에 반영합니다.
    focusType.value = value
  }

  function closeReco() {
    // 추천 모달 닫기 버튼과 dim 영역 클릭에서 호출합니다.
    isRecoOpen.value = false
  }

  function selectPlan(plan: FcareRecommendation) {
    // 고객이 고른 추천 single 결과를 셀프 탭에 붙입니다.
    const selfResult = pickSelfResult(plan.results)
    if (!selfResult) {
      errorMessage.value = '선택한 추천 설계의 계산 결과가 없습니다.'
      return
    }

    selectedPlan.value = plan
    isRecoOpen.value = false
    tabIndex.value = 2
    calcInput.value = plan.input
    // 기존 템플릿 결과 2건 뒤에 선택한 single 결과를 붙여 셀프 탭을 만듭니다.
    const nextResults = mergeSelfResult(baseResults.value, selfResult)
    const nextPlanTabList = createPlanTabList(nextResults, product.value)
    const nextTabInfo = createTabCustomInfo(
      nextResults,
      nextPlanTabList,
      tabIndex.value
    )

    calcResults.value = nextResults
    planTabList.value = nextPlanTabList
    tabCustomInfo.value = nextTabInfo
    currentView.value = 'result'
  }

  function setActivePlanTab(index: number) {
    // 결과 화면 탭 클릭 시 현재 탭 기준으로 tabCustomInfo를 다시 계산합니다.
    const nextTabInfo = createTabCustomInfo(calcResults.value, planTabList.value, index)

    tabIndex.value = index
    tabCustomInfo.value = nextTabInfo
  }

  return {
    tabIndex,
    birth,
    baseResults,
    calcInput,
    calcResults,
    calculate,
    closeReco,
    currentView,
    errorMessage,
    gender,
    initialize,
    insuranceAge,
    focusType,
    loading,
    payType,
    planTabList,
    productGroup,
    product,
    productName,
    isRecoOpen,
    plans,
    mainPrice,
    resetToProduct,
    proType,
    selectedPlan,
    selectPlan,
    setActivePlanTab,
    setBirth,
    setFocusType,
    setGender,
    setPayType,
    tabCustomInfo
  }
})

function getMessage(error: unknown) {
  // catch에서 받은 값을 화면에 보여줄 문자열로 단순 변환합니다.
  return error instanceof Error ? error.message : '서비스 처리 중 오류가 발생했습니다.'
}

function findSeed(results: CalcResultItem[]) {
  // 운영 템플릿 결과 중 종합형(라이트)인 LT를 추천설계 기준으로 우선 선택합니다.
  for (const result of results) {
    if (String(_.get(result, 'inputObj.packs', '')) === 'LT') return result
  }

  return results[results.length - 1] ?? results[0]
}
