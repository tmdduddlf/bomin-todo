import { defineStore } from "pinia";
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

export const useManualOrderStore = defineStore("manualOrder", {
  state: (): { form: ManualOrderForm } => ({
    form: {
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
    },
  }),
  getters: {
    calculation(state) {
      return calculateOrders({
        symbol: state.form.symbol,
        avgPrice: state.form.avgPrice,
        basePrice: state.form.basePrice,
        basePriceType: state.form.basePriceType,
        totalAmount: state.form.budgetMode === "total" ? state.form.totalAmount : undefined,
        perBuyAmount: state.form.budgetMode === "perBuy" ? state.form.perBuyAmount : undefined,
        splitCount: state.form.budgetMode === "perBuy" ? state.form.splitCount : undefined,
        ratioA: state.form.ratioA,
        ratioB: state.form.ratioB,
        downsidePct: state.form.downsidePct,
        addPct: state.form.addPct,
        profitPct: state.form.profitPct,
        orderType: state.form.orderType,
        validity: state.form.validity,
        rounding: state.form.rounding,
        sellQtyMode: state.form.sellQtyMode,
        holdingQty: state.form.sellQtyMode === "holding" ? state.form.holdingQty : undefined,
      });
    },
  },
  actions: {
    updateField<K extends keyof ManualOrderForm>(field: K, value: ManualOrderForm[K]) {
      this.form[field] = value;
    },
  },
});
