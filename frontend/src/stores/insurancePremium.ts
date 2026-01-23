import { defineStore } from "pinia";
import { API_BASE } from "../api";
import {
  normalizePeriodItems,
  validatePeriodForm,
} from "../insurance/validation.js";

export type PaymentPeriodItem = { label: string; value: string };
export type SheetStatus = "idle" | "loading" | "success" | "empty" | "error";
export type SheetState = {
  status: SheetStatus;
  items: PaymentPeriodItem[];
  errorMessage: string;
};

const buildApiUrl = (path: string) => (API_BASE ? `${API_BASE}${path}` : path);

export const useInsurancePremiumStore = defineStore("insurancePremium", {
  state: () => ({
    premium: "₩120,000",
    selected: null as PaymentPeriodItem | null,
    sheetOpen: false,
    sheet: {
      status: "idle",
      items: [] as PaymentPeriodItem[],
      errorMessage: "",
    } as SheetState,
    form: {
      label: "",
      value: "",
    },
    formErrors: {
      label: "",
      value: "",
    },
    formNote: "",
  }),
  getters: {
    selectedLabel: (state) => state.selected?.label ?? "선택 없음",
  },
  actions: {
    openSheet() {
      this.sheetOpen = true;
    },
    closeSheet() {
      this.sheetOpen = false;
    },
    updateForm(field: "label" | "value", value: string) {
      this.form[field] = value;
      this.formNote = "";
      if (this.formErrors[field]) {
        this.formErrors[field] = "";
      }
    },
    async loadPeriods(force = false) {
      if (!force && this.sheet.status === "success" && this.sheet.items.length > 0) {
        return;
      }
      this.sheet.status = "loading";
      this.sheet.items = [];
      this.sheet.errorMessage = "";

      try {
        const res = await fetch(buildApiUrl("/api/mock/payment-periods"));
        if (!res.ok) {
          throw new Error("mock API 응답 오류");
        }
        const data = (await res.json()) as PaymentPeriodItem[];
        const normalized = normalizePeriodItems(data);
        if (normalized.length === 0) {
          this.sheet.status = "empty";
          return;
        }
        this.sheet.items = normalized;
        this.sheet.status = "success";
      } catch (error) {
        this.sheet.status = "error";
        this.sheet.errorMessage =
          error instanceof Error ? error.message : "알 수 없는 오류";
      }
    },
    selectPeriod(item: PaymentPeriodItem) {
      this.selected = item;
      this.formNote = `${item.label}이(가) 선택되었습니다.`;
      this.closeSheet();
    },
    addCustomPeriod() {
      const result = validatePeriodForm(this.form, this.sheet.items);
      this.formErrors = result.errors;
      if (!result.isValid) {
        return false;
      }
      const newItem = {
        label: result.normalized.label,
        value: result.normalized.value,
      };
      this.sheet.items = [newItem, ...this.sheet.items];
      this.sheet.status = "success";
      this.selected = newItem;
      this.form = { label: "", value: "" };
      this.formNote = `${newItem.label}이(가) 추가되었습니다.`;
      return true;
    },
  },
});
