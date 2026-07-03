import type {
  CalcInput,
  DirectApiResponse,
  FcareProType,
  ProductCalcData,
  ProductGroup,
  ProductMaster
} from '../types/direct'

const DIRECT_PATH = '/fcare.eds'

async function directPost<T>(path: string, payload: Record<string, unknown>) {
  const body = {
    ...payload,
    baseHeaderVo: {
      useChnlScCd: 'PC',
      reqSrnUrl: DIRECT_PATH,
      ...(payload.baseHeaderVo as Record<string, unknown> | undefined)
    }
  }

  const response = await fetch(`/api${path}`, {
    method: 'POST',
    headers: {
      accept: 'application/json',
      'content-type': 'application/json'
    },
    body: JSON.stringify(body)
  })

  if (!response.ok) {
    throw new Error(`HTTP ${response.status}`)
  }

  const result = (await response.json()) as DirectApiResponse<T>
  if (!result.code?.startsWith('S')) {
    throw new Error(result.message || result.code || 'API error')
  }

  return result.data
}

export function getProductGroup() {
  return directPost<ProductGroup>('/pd/pn/getGrpIdNPrdtTypCdsByUrl', {
    urlPath: DIRECT_PATH
  })
}

export function getProductMaster(proType: FcareProType, birthDay?: string) {
  return directPost<ProductMaster>('/pd/pn/getPrdtMst', {
    proType,
    queryInfo: {},
    birthDay
  })
}

export function productCalc(proType: FcareProType, input: CalcInput) {
  return directPost<ProductCalcData>('/pd/pn/productCalc', {
    ...input,
    proType
  })
}

export function updateFcarePlanSimpleInput(input: CalcInput) {
  return directPost<unknown>('/pd/pn/updateFcarePlanSimpleInput', input)
}
