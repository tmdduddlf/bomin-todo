import { defineStore } from "pinia";
import { ref } from "vue";

export type UwTransferResult = {
  scenarioId: string;
  processName: string;
  nextPagePath: string;
  nextProductCode: string;
  beforePremium: number;
  afterPremium: number;
  reducedAmount: number;
  customerGuideMessage: string;
  finalCode: string;
  finalMessage: string;
  firstMessages: string[];
  reducedTreatyCodes: string[];
  removedTreatyCodes: string[];
  iterationCount: number;
  iterations: Array<{
    step: number;
    responseCode: string;
    responseMessage: string;
    actionApplied: string;
    treatySnapshot: string[];
    coverageSnapshot: number;
    premiumSnapshot: number;
    surchargeSnapshot: number;
    treatyDesignSnapshot: Array<{
      treatyCode: string;
      joinAmount: number;
      minJoinAmount: number;
    }>;
  }>;
  transferredInput: {
    contractId: string;
    age: number;
    coverageAmount: number;
    treatyCodes: string[];
    treatyDesigns: Array<{
      treatyCode: string;
      joinAmount: number;
      minJoinAmount: number;
    }>;
  };
};

export type UwProcessRequest = {
  scenarioId: string;
  processName: string;
  uwInput: {
    contractId: string;
    age: number;
    coverageAmount: number;
    treatyCodes: string[];
    treatyDesigns?: Array<{
      treatyCode: string;
      joinAmount: number;
      minJoinAmount: number;
    }>;
  };
  uwData: {
    riskGrade: string;
    diseaseHistoryCode: string;
    underwritingStage: string;
  };
};

export const useUwTransferStore = defineStore("uwTransfer", () => {
  const result = ref<UwTransferResult | null>(null);
  const loading = ref(false);
  const error = ref("");

  const runScenario = async (endpoint: string, errorText: string, request: UwProcessRequest) => {
    loading.value = true;
    error.value = "";
    try {
      const res = await fetch(endpoint, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(request),
      });
      if (!res.ok) {
        throw new Error(errorText);
      }
      result.value = (await res.json()) as UwTransferResult;
      return result.value;
    } catch (err) {
      error.value = err instanceof Error ? err.message : "알 수 없는 오류";
      throw err;
    } finally {
      loading.value = false;
    }
  };

  const runTransfer = async (request: UwProcessRequest) =>
    runScenario("/api/uw-sim/run-transfer", "타상품 전환 시나리오 실행 실패", request);
  const runBurden = async (request: UwProcessRequest) =>
    runScenario("/api/uw-sim/run-burden", "부담보 시나리오 실행 실패", request);

  const clear = () => {
    result.value = null;
    error.value = "";
  };

  return {
    result,
    loading,
    error,
    runTransfer,
    runBurden,
    clear,
  };
});
