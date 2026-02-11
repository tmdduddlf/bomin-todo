import { defineStore } from "pinia";
import { computed, ref } from "vue";
import { calculateOrders } from "../orderCalculator";

export type ManualOrderForm = {
  symbol: string;
  avgPrice: number;
  basePrice: number;
  basePriceType: "current" | "close";
  budgetMode: "total" | "perBuy";
  totalAmount: number;
  perBuyAmount: number;
  splitCount: number;
  ratioA: number;
  ratioB: number;
  downsidePct: number;
  addPct: number;
  profitPct: number;
  orderType: "LIMIT" | "LOC";
  validity: "DAY";
  rounding: "floor" | "fractional";
  sellQtyMode: "calculated" | "holding";
  holdingQty: number;
};

export const useManualOrderStore = defineStore("manualOrder", () => {
  const form = ref<ManualOrderForm>({
    symbol: "TQQQ",
    avgPrice: 40,
    basePrice: 38,
    basePriceType: "current",
    budgetMode: "total",
    totalAmount: 1000,
    perBuyAmount: 100,
    splitCount: 10,
    ratioA: 0.5,
    ratioB: 0.5,
    downsidePct: 0,
    addPct: 0.1,
    profitPct: 0.1,
    orderType: "LIMIT",
    validity: "DAY",
    rounding: "floor",
    sellQtyMode: "calculated",
    holdingQty: 0,
  });

  const calculation = computed(() => {
    const current = form.value;
    return calculateOrders({
      symbol: current.symbol,
      avgPrice: current.avgPrice,
      basePrice: current.basePrice,
      basePriceType: current.basePriceType,
      totalAmount: current.budgetMode === "total" ? current.totalAmount : undefined,
      perBuyAmount: current.budgetMode === "perBuy" ? current.perBuyAmount : undefined,
      splitCount: current.budgetMode === "perBuy" ? current.splitCount : undefined,
      ratioA: current.ratioA,
      ratioB: current.ratioB,
      downsidePct: current.downsidePct,
      addPct: current.addPct,
      profitPct: current.profitPct,
      orderType: current.orderType,
      validity: current.validity,
      rounding: current.rounding,
      sellQtyMode: current.sellQtyMode,
      holdingQty: current.sellQtyMode === "holding" ? current.holdingQty : undefined,
    });
  });

  const updateField = <K extends keyof ManualOrderForm>(field: K, value: ManualOrderForm[K]) => {
    form.value[field] = value;
  };

  return {
    form,
    calculation,
    updateField,
  };
});
