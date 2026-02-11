import { defineStore } from "pinia";
import { computed, ref } from "vue";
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

export const useInsurancePremiumStore = defineStore("insurancePremium", () => {
  const premium = ref("₩120,000");
  const selected = ref<PaymentPeriodItem | null>(null);
  const sheetOpen = ref(false);
  const sheet = ref<SheetState>({
    status: "idle",
    items: [],
    errorMessage: "",
  });
  const form = ref({
    label: "",
    value: "",
  });
  const formErrors = ref({
    label: "",
    value: "",
  });
  const formNote = ref("");

  const selectedLabel = computed(() => selected.value?.label ?? "선택 없음");

  const openSheet = () => {
    sheetOpen.value = true;
  };

  const closeSheet = () => {
    sheetOpen.value = false;
  };

  const updateForm = (field: "label" | "value", value: string) => {
    form.value[field] = value;
    formNote.value = "";
    if (formErrors.value[field]) {
      formErrors.value[field] = "";
    }
  };

  const loadPeriods = async (force = false) => {
    if (!force && sheet.value.status === "success" && sheet.value.items.length > 0) {
      return;
    }
    sheet.value.status = "loading";
    sheet.value.items = [];
    sheet.value.errorMessage = "";

    try {
      const res = await fetch(buildApiUrl("/api/mock/payment-periods"));
      if (!res.ok) {
        throw new Error("mock API 응답 오류");
      }
      const data = (await res.json()) as PaymentPeriodItem[];
      const normalized = normalizePeriodItems(data);
      if (normalized.length === 0) {
        sheet.value.status = "empty";
        return;
      }
      sheet.value.items = normalized;
      sheet.value.status = "success";
    } catch (err) {
      sheet.value.status = "error";
      sheet.value.errorMessage =
        err instanceof Error ? err.message : "알 수 없는 오류";
    }
  };

  const selectPeriod = (item: PaymentPeriodItem) => {
    selected.value = item;
    formNote.value = `${item.label}이(가) 선택되었습니다.`;
    closeSheet();
  };

  const addCustomPeriod = () => {
    const result = validatePeriodForm(form.value, sheet.value.items);
    formErrors.value = result.errors;
    if (!result.isValid) {
      return false;
    }
    const newItem = {
      label: result.normalized.label,
      value: result.normalized.value,
    };
    sheet.value.items = [newItem, ...sheet.value.items];
    sheet.value.status = "success";
    selected.value = newItem;
    form.value = { label: "", value: "" };
    formNote.value = `${newItem.label}이(가) 추가되었습니다.`;
    return true;
  };

  return {
    premium,
    selected,
    sheetOpen,
    sheet,
    form,
    formErrors,
    formNote,
    selectedLabel,
    openSheet,
    closeSheet,
    updateForm,
    loadPeriods,
    selectPeriod,
    addCustomPeriod,
  };
});
