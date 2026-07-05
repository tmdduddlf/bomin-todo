import _ from 'lodash'

export function changeTabInfo(tabInfo: Record<string, any>, option: Record<string, any>) {
  // 원본 ref를 직접 훼손하지 않도록 복사본에서만 변경합니다.
  const next = _.cloneDeep(tabInfo)
  const tab = String(_.get(option, 'tab', 'SF'))
  const mode = String(_.get(option, 'mode', 'custom'))

  setTab(next, tab)

  if (mode === 'cheap') {
    const keepCategoryCodes = _.get(option, 'keepCategoryCodes', ['main', 'cancerDiagnosis', 'bheartDiagnosis'])
    setCheap(next, keepCategoryCodes)
  }

  if (mode === 'expensive') {
    const highTreatyIds = _.get(option, 'highTreatyIds', [])
    setExpensive(next, highTreatyIds)
  }

  const changes = _.get(option, 'changes', [])
  if (Array.isArray(changes)) {
    for (const change of changes) {
      setTreaty(next, change)
    }
  }

  setUiMode(next, tab)

  return {
    tabInfoCustom: next,
    treatyRequestList: listReq(next)
  }
}

export function changeMixToggle(tabInfo: Record<string, any>, event: Record<string, any>) {
  // mixed toggle 변경 이벤트를 tabInfoCustom 조작 옵션으로 바꿉니다.
  const item = _.get(event, 'item', {})
  const category = _.get(event, 'category', {})
  const categoryCd = _.get(event, 'categoryCd', _.get(category, 'categoryCd'))
  const title = _.get(event, 'title', _.get(item, 'title'))
  const value = _.get(event, 'value', _.get(item, 'value', '0'))
  const option = {
    tab: 'SF',
    changes: [
      {
        categoryCd,
        title,
        value
      }
    ]
  }

  return changeTabInfo(tabInfo, option)
}

function setTab(tabInfo: Record<string, any>, tab: string) {
  // 패키지 탭 코드를 운영 index 값과 맞춥니다.
  const index = getTabIndex(tab)

  _.set(tabInfo, 'title', getTabName(tab))
  _.set(tabInfo, 'inputObj.packageNm', getTabName(tab))
  _.set(tabInfo, 'inputObj.selectedPackageTab', tab)
  _.set(tabInfo, 'inputObj.selectedCcPackageIndex', String(index))
  _.set(tabInfo, 'inputObj.planIndex', String(index))
  _.set(tabInfo, 'inputObj.planType', tab === 'SF' ? 'single' : _.get(tabInfo, 'inputObj.planType', 'template'))
}

function setCheap(tabInfo: Record<string, any>, keepCategoryCodes: any[]) {
  // 유지 대상 카테고리 외 특약은 미가입 index인 0으로 바꿉니다.
  const categoryMain = listCategory(tabInfo)

  for (const category of categoryMain) {
    const categoryCd = String(_.get(category, 'categoryCd', ''))
    if (keepCategoryCodes.includes(categoryCd)) {
      continue
    }

    const dropList = listDrop(category)
    for (const drop of dropList) {
      setDrop(category, drop, '0')
    }
  }
}

function setExpensive(tabInfo: Record<string, any>, highTreatyIds: any[]) {
  // 지정한 특약 id가 속한 드롭다운을 가장 큰 선택 index로 바꿉니다.
  const categoryMain = listCategory(tabInfo)

  for (const category of categoryMain) {
    const treatyList = listTreaty(category)

    for (const treaty of treatyList) {
      const id = Number(_.get(treaty, 'id'))
      if (!highTreatyIds.includes(id)) {
        continue
      }

      const title = String(_.get(treaty, 'trtySimpNm', ''))
      const drop = findDrop(category, title)
      if (_.isNil(drop)) {
        continue
      }

      setDrop(category, drop, getMaxIndex(drop))
    }
  }
}

function setTreaty(tabInfo: Record<string, any>, change: Record<string, any>) {
  // categoryCd/title/id 중 아는 값으로 변경 대상 드롭다운을 찾습니다.
  const categoryMain = listCategory(tabInfo)
  const categoryCd = _.get(change, 'categoryCd')
  const title = _.get(change, 'title')
  const id = _.get(change, 'id')
  const value = String(_.get(change, 'value', _.get(change, 'valueIndex', '0')))

  for (const category of categoryMain) {
    if (!_.isNil(categoryCd) && _.get(category, 'categoryCd') !== categoryCd) {
      continue
    }

    let drop = null
    if (!_.isNil(title)) {
      drop = findDrop(category, String(title))
    }

    if (_.isNil(drop) && !_.isNil(id)) {
      const treaty = findTreaty(category, Number(id))
      const treatyTitle = String(_.get(treaty, 'trtySimpNm', ''))
      drop = findDrop(category, treatyTitle)
    }

    if (!_.isNil(drop)) {
      setDrop(category, drop, value)
      return
    }
  }
}

function setDrop(category: Record<string, any>, drop: Record<string, any>, value: string) {
  // 드롭다운 선택 index와 연결된 categoryTrtyList.joinAmount를 같이 바꿉니다.
  const selected = findValue(drop, value)
  const title = String(_.get(drop, 'title', ''))

  _.set(drop, 'value', value)
  _.set(drop, 'text', _.get(selected, 'text', value === '0' ? '미가입' : String(value)))

  if (value === '0') {
    _.unset(drop, 'drpBest')
  } else {
    _.set(drop, 'drpBest', value)
  }

  const treatyList = listTreaty(category)
  for (const treaty of treatyList) {
    if (_.get(treaty, 'trtySimpNm') !== title) {
      continue
    }

    const items = _.get(treaty, 'items', [])
    const joinAmount = Array.isArray(items) ? items[Number(value)] : 0
    _.set(treaty, 'joinAmount', String(joinAmount || 0))
  }

  setGroup(category, title, value, String(_.get(drop, 'text', '미가입')))
}

function setGroup(category: Record<string, any>, title: string, value: string, text: string) {
  // 드롭다운과 같은 제목의 요약 데이터도 같은 index 기준으로 맞춥니다.
  const list = _.get(category, 'groupData', [])
  if (!Array.isArray(list)) {
    return
  }

  for (const group of list) {
    if (_.get(group, 'title') !== title) {
      continue
    }

    const amountList = _.get(group, 'amountList', [])
    const amount = Array.isArray(amountList) ? Number(amountList[Number(value)] || 0) : 0

    _.set(group, 'amt', amount)
    _.set(group, 'text', amount > 0 ? text : '미가입')
    return
  }
}

function setUiMode(tabInfo: Record<string, any>, tab: string) {
  // 셀프탭에서만 변경 버튼과 월 보험료 설명을 보여주도록 맞춥니다.
  const categoryMain = listCategory(tabInfo)

  for (const category of categoryMain) {
    const dropList = listDrop(category)

    for (const drop of dropList) {
      if (tab !== 'SF') {
        _.set(drop, 'btnYn', 'N')
        _.set(drop, 'desciption', '')
        continue
      }

      const title = String(_.get(drop, 'title', ''))
      const treaty = findTreatyByTitle(category, title)
      const group = findGroup(category, title)
      const premium = Number(_.get(group, 'premium', 0))

      _.set(drop, 'btnYn', _.isNil(treaty) || Number(_.get(treaty, 'id', 0)) === 0 ? 'N' : 'Y')

      if (premium > 0) {
        _.set(drop, 'desciption', `월 ${formatMoney(premium)}원`)
      } else {
        _.set(drop, 'desciption', '')
      }
    }
  }
}

function listReq(tabInfo: Record<string, any>) {
  // 재계산 API에 넘기기 쉬운 treatyRequestList 형태로 변환합니다.
  const list: Record<string, any>[] = []
  const categoryMain = listCategory(tabInfo)

  for (const category of categoryMain) {
    const treatyList = listTreaty(category)

    for (const treaty of treatyList) {
      const joinAmount = String(_.get(treaty, 'joinAmount', '0'))
      if (Number(joinAmount) <= 0) {
        continue
      }

      list.push({
        id: _.get(treaty, 'id'),
        trtyCd: _.get(treaty, 'trtyCd', ''),
        trtyNm: _.get(treaty, 'trtyNm', ''),
        trtySimpNm: _.get(treaty, 'trtySimpNm', ''),
        joinAmount
      })
    }
  }

  return list
}

function listCategory(tabInfo: Record<string, any>) {
  const list = _.get(tabInfo, 'categoryMain', [])
  return Array.isArray(list) ? list : []
}

function listTreaty(category: Record<string, any>) {
  const list = _.get(category, 'categoryTrtyList', [])
  return Array.isArray(list) ? list : []
}

function listDrop(category: Record<string, any>) {
  const list = _.get(category, 'uiDropDownList', [])
  return Array.isArray(list) ? list : []
}

function findDrop(category: Record<string, any>, title: string) {
  const list = listDrop(category)

  for (const item of list) {
    if (_.get(item, 'title') === title) {
      return item
    }
  }

  return null
}

function findTreaty(category: Record<string, any>, id: number) {
  const list = listTreaty(category)

  for (const item of list) {
    if (Number(_.get(item, 'id')) === id) {
      return item
    }
  }

  return null
}

function findTreatyByTitle(category: Record<string, any>, title: string) {
  const list = listTreaty(category)

  for (const item of list) {
    if (_.get(item, 'trtySimpNm') === title) {
      return item
    }
  }

  return null
}

function findGroup(category: Record<string, any>, title: string) {
  const list = _.get(category, 'groupData', [])
  if (!Array.isArray(list)) {
    return null
  }

  for (const item of list) {
    if (_.get(item, 'title') === title) {
      return item
    }
  }

  return null
}

function findValue(drop: Record<string, any>, value: string) {
  const values = _.get(drop, 'values', [])
  if (!Array.isArray(values)) {
    return null
  }

  for (const item of values) {
    if (String(_.get(item, 'value')) === value) {
      return item
    }
  }

  return null
}

function getMaxIndex(drop: Record<string, any>) {
  const values = _.get(drop, 'values', [])
  let maxIndex = 0
  let maxAmount = -1

  if (!Array.isArray(values)) {
    return '0'
  }

  for (const item of values) {
    const text = String(_.get(item, 'text', ''))
    const amount = Number(text.replace(/[^0-9]/g, ''))
    if (amount > maxAmount) {
      maxAmount = amount
      maxIndex = Number(_.get(item, 'value', 0))
    }
  }

  return String(maxIndex)
}

function getTabIndex(tab: string) {
  if (tab === 'CC') {
    return 0
  }

  if (tab === 'LT') {
    return 1
  }

  return 2
}

function getTabName(tab: string) {
  if (tab === 'CC') {
    return '인기 HOT'
  }

  if (tab === 'LT') {
    return '인기 LITE'
  }

  return '셀프'
}

function formatMoney(value: number) {
  return String(value).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}
