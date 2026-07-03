import type {
  AgeInputData,
  CalcInput,
  FcareProType,
  GenderCode,
  ProductMaster,
  TermOption
} from '../types/direct'

export function validateBirth(value: string) {
  if (!/^\d{8}$/.test(value)) return false
  const year = Number(value.slice(0, 4))
  const month = Number(value.slice(4, 6))
  const day = Number(value.slice(6, 8))
  const date = new Date(year, month - 1, day)

  return (
    date.getFullYear() === year &&
    date.getMonth() === month - 1 &&
    date.getDate() === day
  )
}

export function getInsuranceAge(birthYmd: string, today = new Date()) {
  if (!validateBirth(birthYmd)) return NaN

  let year = today.getFullYear()
  let month = today.getMonth() + 1
  const day = today.getDate()
  const birthYear = Number(birthYmd.slice(0, 4))
  const birthMonth = Number(birthYmd.slice(4, 6))
  const birthDay = Number(birthYmd.slice(6, 8))
  const isMonthEnd =
    ([1, 3, 5, 7, 8, 10, 12].includes(month) && day === 31) ||
    ([4, 6, 9, 11].includes(month) && day === 30) ||
    (month === 2 && (day === 28 || day === 29))

  if (day - birthDay < 0 && !isMonthEnd) {
    month -= 1
  }

  let monthDiff = month - birthMonth
  if (monthDiff < 0) {
    year -= 1
    monthDiff += 12
  }

  let age = year - birthYear
  if (monthDiff > 5) age += 1
  return age
}

export function resolveFcareProType(birthYmd: string): FcareProType {
  return getInsuranceAge(birthYmd) < 41 ? '106' : '109'
}

export function getBirthError(birth: string) {
  if (!birth) return '생년월일을 입력해주세요.'
  if (!validateBirth(birth)) return '생년월일을 다시 확인해주세요.'
  return ''
}

export function checkJoinAge(master: ProductMaster, birth: string) {
  const age = getInsuranceAge(birth)
  const minAge = Number(master.prdt.strAge)
  const maxAge = Number(master.prdt.endAge)

  if (!Number.isFinite(age) || !Number.isFinite(minAge) || !Number.isFinite(maxAge)) {
    return { ok: false, age, minAge, maxAge }
  }

  return { ok: age >= minAge && age <= maxAge, age, minAge, maxAge }
}

export function buildFcareCalcInput(
  master: ProductMaster,
  birth: string,
  gender: GenderCode
): CalcInput {
  const product = master.prdt
  const source = master.prdtPlanList?.[0]?.basInpt ?? {}
  const age = getInsuranceAge(birth).toString()
  const ageInput = findAgeInput(master.prdt.prdtMstInfoObj?.inputDataByAge, age)
  const defaultData = ageInput?.defaultData ?? {}
  const insTerm = findTerm(ageInput?.insTerm, defaultData.insTerm)
  const napTerm = findTerm(ageInput?.napTerm, defaultData.napTerm)

  const input: CalcInput = {
    ...clonePlain(source),
    ...defaultData,
    contBirth: birth,
    contGender: gender,
    proType: product.prdtTypCd,
    prcdId: product.prdtId ?? '',
    prcd: product.drtPrcd ?? '',
    repCd: product.drtReprPrcd ?? '',
    prdtnm: product.drtPrdtNm ?? '',
    insCd: product.trtyCd ?? '',
    prdtVcd: product.prdtVcd ?? '',
    queryInfo: master.queryInfo ?? {}
  }

  if (insTerm) {
    input.insuPeriod = insTerm.value
    input.insrPrdTypCd = insTerm.insrPrdTypCd
  }

  if (napTerm) {
    input.payPeriod = napTerm.value
    input.padPrdTypCd = napTerm.insrPrdTypCd
  }

  return input
}

function findAgeInput(items: AgeInputData[] | undefined, age: string) {
  const numericAge = Number(age)
  return items?.find((item) => {
    return numericAge >= Number(item.staAge) && numericAge <= Number(item.endAge)
  })
}

function findTerm(items: TermOption[] | undefined, value: unknown) {
  return items?.find((item) => String(item.value) === String(value))
}

function clonePlain<T>(value: T): T {
  return JSON.parse(JSON.stringify(value)) as T
}
