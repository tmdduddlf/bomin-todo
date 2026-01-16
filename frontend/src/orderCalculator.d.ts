export type OrderCalculationInput = {
  symbol: string;
  avgPrice: number;
  basePrice: number;
  basePriceType: "current" | "close";
  totalAmount?: number;
  perBuyAmount?: number;
  splitCount?: number;
  ratioA: number;
  ratioB: number;
  downsidePct?: number;
  addPct?: number;
  profitPct?: number;
  orderType: "LIMIT" | "LOC";
  validity: "DAY";
  rounding: "floor" | "fractional";
  sellQtyMode: "calculated" | "holding";
  holdingQty?: number;
};

export type OrderCalculationIssue = {
  code: string;
  message: string;
};

export type OrderCalculationOrder = {
  id: string;
  name: string;
  price: number;
  qty: number;
  amount: number;
  orderType: string;
  validity: string;
};

export type OrderCalculationDerived = {
  budget?: number;
  amountA?: number;
  amountB?: number;
};

export type OrderCalculationResult = {
  orders: OrderCalculationOrder[];
  errors: OrderCalculationIssue[];
  warnings: OrderCalculationIssue[];
  derived: OrderCalculationDerived;
};

export function calculateOrders(input: OrderCalculationInput): OrderCalculationResult;
