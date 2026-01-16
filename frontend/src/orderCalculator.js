const isNumber = (value) => typeof value === "number" && Number.isFinite(value);
const isPositive = (value) => isNumber(value) && value > 0;
const isNonNegative = (value) => isNumber(value) && value >= 0;

const roundTo = (value, digits) => Number(value.toFixed(digits));

const normalizeRatio = (value) => (isNumber(value) ? value : NaN);

const buildError = (code, message) => ({ code, message });
const buildWarning = (code, message) => ({ code, message });

export const calculateOrders = (input) => {
  const errors = [];
  const warnings = [];

  const symbol = (input.symbol ?? "").trim();
  if (!symbol) {
    errors.push(buildError("symbol", "종목을 입력하세요."));
  }

  const avgPrice = input.avgPrice;
  if (!isPositive(avgPrice)) {
    errors.push(buildError("avg_price", "평단은 0보다 커야 합니다."));
  }

  const basePrice = input.basePrice;
  if (!isPositive(basePrice)) {
    errors.push(buildError("base_price", "기준가는 0보다 커야 합니다."));
  }

  const totalAmount = input.totalAmount;
  const perBuyAmount = input.perBuyAmount;
  const splitCount = input.splitCount;

  let budget = NaN;
  if (isPositive(totalAmount)) {
    budget = totalAmount;
  } else if (isPositive(perBuyAmount) && isPositive(splitCount)) {
    budget = perBuyAmount * splitCount;
  } else {
    errors.push(buildError("budget", "총투입금 또는 1회차 매수금/분할횟수를 입력하세요."));
  }

  const ratioA = normalizeRatio(input.ratioA);
  const ratioB = normalizeRatio(input.ratioB);

  if (!isPositive(ratioA) || !isPositive(ratioB)) {
    errors.push(buildError("ratio", "매수 분할비율은 0보다 커야 합니다."));
  } else {
    const ratioSum = ratioA + ratioB;
    if (Math.abs(ratioSum - 1) > 0.001) {
      errors.push(buildError("ratio_sum", "매수 분할비율 합계가 1이 되어야 합니다."));
    }
  }

  const downsidePct = input.downsidePct ?? 0;
  if (!isNonNegative(downsidePct) || downsidePct >= 1) {
    errors.push(buildError("downside", "하방%는 0 이상 1 미만이어야 합니다."));
  }

  const addPct = input.addPct ?? 0;
  if (!isNonNegative(addPct)) {
    errors.push(buildError("add_pct", "상단 가산율은 0 이상이어야 합니다."));
  }

  const profitPct = input.profitPct ?? 0;
  if (!isNonNegative(profitPct)) {
    errors.push(buildError("profit_pct", "익절률은 0 이상이어야 합니다."));
  }

  const orderType = input.orderType || "LIMIT";
  const validity = input.validity || "DAY";
  const rounding = input.rounding || "floor";

  const roundQty = (value) => {
    if (!isNumber(value)) return 0;
    if (rounding === "floor") return Math.floor(value);
    return roundTo(value, 4);
  };

  const derived = {};

  if (isNumber(budget)) {
    derived.budget = roundTo(budget, 2);
    if (isNumber(ratioA)) derived.amountA = roundTo(budget * ratioA, 2);
    if (isNumber(ratioB)) derived.amountB = roundTo(budget * ratioB, 2);
  }

  if (errors.length > 0) {
    return { orders: [], errors, warnings, derived };
  }

  const amountA = budget * ratioA;
  const amountB = budget * ratioB;

  const price1 = roundTo(avgPrice * (1 - downsidePct), 2);
  const price2 = roundTo(basePrice * (1 + addPct), 2);
  const price3 = roundTo(avgPrice * (1 + profitPct), 2);

  if (price1 <= 0 || price2 <= 0 || price3 <= 0) {
    errors.push(buildError("price", "계산된 가격이 0 이하입니다."));
    return { orders: [], errors, warnings, derived };
  }

  const rawQty1 = amountA / price1;
  const rawQty2 = amountB / price2;

  const qty1 = roundQty(rawQty1);
  const qty2 = roundQty(rawQty2);

  if (qty1 <= 0) {
    warnings.push(buildWarning("qty_zero", "평단이하 매수 수량이 0이 됩니다."));
  }
  if (qty2 <= 0) {
    warnings.push(buildWarning("qty_zero", "체결 유도용 매수 수량이 0이 됩니다."));
  }

  let sellQty = roundQty(qty1 + qty2);
  if (input.sellQtyMode === "holding") {
    const holdingQty = input.holdingQty;
    if (!isPositive(holdingQty)) {
      errors.push(buildError("holding_qty", "보유수량을 입력하세요."));
      return { orders: [], errors, warnings, derived };
    }
    sellQty = roundQty(holdingQty);
  }

  if (sellQty <= 0) {
    warnings.push(buildWarning("sell_qty", "익절 매도 수량이 0이 됩니다."));
  }

  const orders = [
    {
      id: "buy-below",
      name: "평단이하 매수",
      price: price1,
      qty: qty1,
      amount: roundTo(amountA, 2),
      orderType,
      validity,
    },
    {
      id: "buy-chase",
      name: "체결 유도용 매수",
      price: price2,
      qty: qty2,
      amount: roundTo(amountB, 2),
      orderType,
      validity,
    },
    {
      id: "take-profit",
      name: "익절 매도",
      price: price3,
      qty: sellQty,
      amount: roundTo(price3 * sellQty, 2),
      orderType,
      validity,
    },
  ];

  return { orders, errors, warnings, derived };
};
