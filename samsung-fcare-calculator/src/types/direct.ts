export type GenderCode = '1' | '2'
export type FcareProType = '106' | '109'
export type PlanTabCode = 'CC' | 'LT' | 'SF'
export type PayType = 'LOW' | 'MID' | 'HIGH'
export type FocusType = 'CANCER' | 'BRAIN_HEART' | 'CARE' | 'BALANCED'

export interface DirectApiResponse<T> {
  code: string
  message: string
  data: T
}

export interface ProductGroup {
  prdtGrpId: string
  prdtTypCdList: string[]
  menuNm: string
}

export interface ProductScenario {
  fcareYn?: string
  [key: string]: unknown
}

export interface Product {
  prdtId?: string
  drtPrcd?: string
  drtReprPrcd?: string
  drtPrdtNm?: string
  ifmtyDrtPrdtNm?: string
  subTitl?: string
  trtyCd?: string
  prdtTypCd: FcareProType | string
  prdtVcd?: string
  strAge?: string
  endAge?: string
  prdtSc?: ProductScenario
  prdtMstInfoObj?: ProductMasterInfo
}

export interface ProductMasterInfo {
  inputDataByAge?: AgeInputData[]
  [key: string]: unknown
}

export interface AgeInputData {
  staAge: string
  endAge: string
  insTerm?: TermOption[]
  napTerm?: TermOption[]
  defaultData?: {
    insTerm?: number | string
    napTerm?: number | string
    [key: string]: unknown
  }
}

export interface TermOption {
  value: number | string
  insrPrdTypCd: string
  defaultYn?: string
  recommendYn?: string
}

export interface ProductPlan {
  pnId?: string | number
  pnNm?: string
  pnCd?: string
  basInpt?: Record<string, unknown>
}

export interface ProductMaster {
  prdt: Product
  prdtPlanList: ProductPlan[]
  prdtTreatyList?: unknown[]
  promoPfDes?: unknown[]
  queryInfo?: Record<string, unknown>
  tdpdPrdtTypInfo?: {
    calcTitlNm?: string
    calcGudstCntnt?: string
    calcLnkUrl?: string
    calcTypCd?: string | null
  }
}

export interface CalcInput extends Record<string, unknown> {
  contBirth: string
  contGender: GenderCode
  proType: string
  prcdId: string
  prcd: string
  repCd: string
  prdtnm: string
  insCd: string
  prdtVcd: string
  insuPeriod?: string | number
  insrPrdTypCd?: string
  payPeriod?: string | number
  padPrdTypCd?: string
  queryInfo?: Record<string, unknown>
}

export interface CalcResultItem {
  inputObj?: Record<string, unknown>
  planSeq?: string
  premium?: string | number
  packageNm?: string
  totPremium?: string | number
  success?: boolean
  message?: string
  [key: string]: unknown
}

export interface ProductCalcData {
  arryData?: CalcResultItem[]
  [key: string]: unknown
}

export interface ProductPlanTab {
  code: PlanTabCode
  index: number
  title: string
  packageName: string
  premium: number | null
  planSeq: string
  inputObj: Record<string, unknown>
}

export interface TabCustomInfo {
  activeTabIndex: number
  activePackageTab: PlanTabCode
  currentInputObj: Record<string, unknown>
  calculateResultList: CalcResultItem[]
  planTabList: ProductPlanTab[]
}

export interface FcareRecommendation {
  planNo: number
  planName: string
  label: string
  premium: number | null
  pricingMessage: string
  input: CalcInput
  results: CalcResultItem[]
  treatyList: RecommendTreaty[]
  treatyCount: number
}

export interface RecommendTreaty {
  treatyCode: string
  joinAmount: number
}

export interface RecommendPlan {
  planNo: number
  planName?: string
  treatyList?: RecommendTreaty[]
}

export interface RecommendPlanResponse {
  versionNo: string
  productType: FcareProType
  gender: string
  ageFrom: number
  ageTo: number
  payType: PayType
  focusType: FocusType
  planList: RecommendPlan[]
}
