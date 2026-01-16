<template>
  <section class="panel inputs">
    <h2>입력</h2>
    <p class="panel-sub">영웅문에서 확인한 값을 입력하세요.</p>

    <div class="field-grid">
      <label class="field">
        <span>종목</span>
        <input :value="form.symbol" placeholder="TQQQ" @input="emitText('symbol', $event)" />
      </label>
      <label class="field">
        <span>평단</span>
        <input
          type="number"
          min="0"
          step="0.01"
          :value="form.avgPrice"
          @input="emitNumber('avgPrice', $event)"
        />
      </label>
      <label class="field">
        <span>기준가</span>
        <input
          type="number"
          min="0"
          step="0.01"
          :value="form.basePrice"
          @input="emitNumber('basePrice', $event)"
        />
      </label>
      <label class="field">
        <span>기준가 선택</span>
        <select :value="form.basePriceType" @change="emitSelect('basePriceType', $event)">
          <option value="current">현재가</option>
          <option value="close">종가</option>
        </select>
      </label>
    </div>

    <div class="block">
      <div class="block-title">투입금 방식</div>
      <div class="radio-row">
        <label class="radio">
          <input
            type="radio"
            value="total"
            :checked="form.budgetMode === 'total'"
            @change="emitSelect('budgetMode', $event)"
          />
          <span>총투입금</span>
        </label>
        <label class="radio">
          <input
            type="radio"
            value="perBuy"
            :checked="form.budgetMode === 'perBuy'"
            @change="emitSelect('budgetMode', $event)"
          />
          <span>1회차 매수금 × 분할횟수</span>
        </label>
      </div>
      <div class="field-grid">
        <label v-if="form.budgetMode === 'total'" class="field">
          <span>총투입금</span>
          <input
            type="number"
            min="0"
            step="0.01"
            :value="form.totalAmount"
            @input="emitNumber('totalAmount', $event)"
          />
        </label>
        <label v-else class="field">
          <span>1회차 매수금</span>
          <input
            type="number"
            min="0"
            step="0.01"
            :value="form.perBuyAmount"
            @input="emitNumber('perBuyAmount', $event)"
          />
        </label>
        <label v-if="form.budgetMode === 'perBuy'" class="field">
          <span>분할횟수</span>
          <input
            type="number"
            min="1"
            step="1"
            :value="form.splitCount"
            @input="emitNumber('splitCount', $event)"
          />
        </label>
      </div>
    </div>

    <div class="field-grid">
      <label class="field">
        <span>매수 분할비율 A</span>
        <input
          type="number"
          min="0"
          step="0.01"
          :value="form.ratioA"
          @input="emitNumber('ratioA', $event)"
        />
        <small>합계 1.0</small>
      </label>
      <label class="field">
        <span>매수 분할비율 B</span>
        <input
          type="number"
          min="0"
          step="0.01"
          :value="form.ratioB"
          @input="emitNumber('ratioB', $event)"
        />
        <small>현재 합계 {{ ratioSum.toFixed(2) }}</small>
      </label>
    </div>

    <div class="field-grid">
      <label class="field">
        <span>하방%</span>
        <input
          type="number"
          min="0"
          step="0.01"
          :value="form.downsidePct"
          @input="emitNumber('downsidePct', $event)"
        />
        <small>0.10 = 10%</small>
      </label>
      <label class="field">
        <span>상단 가산율</span>
        <input
          type="number"
          min="0"
          step="0.01"
          :value="form.addPct"
          @input="emitNumber('addPct', $event)"
        />
        <small>0.10 = 10%</small>
      </label>
      <label class="field">
        <span>익절률</span>
        <input
          type="number"
          min="0"
          step="0.01"
          :value="form.profitPct"
          @input="emitNumber('profitPct', $event)"
        />
        <small>0.10 = 10%</small>
      </label>
      <label class="field">
        <span>주문유형</span>
        <select :value="form.orderType" @change="emitSelect('orderType', $event)">
          <option value="LIMIT">지정가</option>
          <option value="LOC">LOC 표기</option>
        </select>
      </label>
    </div>

    <div class="field-grid">
      <label class="field">
        <span>유효기간</span>
        <select :value="form.validity" @change="emitSelect('validity', $event)">
          <option value="DAY">당일</option>
        </select>
      </label>
      <label class="field">
        <span>수량 라운딩</span>
        <select :value="form.rounding" @change="emitSelect('rounding', $event)">
          <option value="floor">정수 내림</option>
          <option value="fractional">소수점 허용</option>
        </select>
      </label>
    </div>

    <div class="block">
      <div class="block-title">익절 매도 수량</div>
      <div class="radio-row">
        <label class="radio">
          <input
            type="radio"
            value="calculated"
            :checked="form.sellQtyMode === 'calculated'"
            @change="emitSelect('sellQtyMode', $event)"
          />
          <span>계산 수량 사용</span>
        </label>
        <label class="radio">
          <input
            type="radio"
            value="holding"
            :checked="form.sellQtyMode === 'holding'"
            @change="emitSelect('sellQtyMode', $event)"
          />
          <span>보유수량 직접 입력</span>
        </label>
      </div>
      <div v-if="form.sellQtyMode === 'holding'" class="field-grid">
        <label class="field">
          <span>보유수량</span>
          <input
            type="number"
            min="0"
            step="1"
            :value="form.holdingQty"
            @input="emitNumber('holdingQty', $event)"
          />
        </label>
      </div>
    </div>

    <div class="alerts">
      <div v-if="errors.length" class="alert error">
        <strong>입력 오류</strong>
        <ul>
          <li v-for="error in errors" :key="error.code">{{ error.message }}</li>
        </ul>
      </div>
      <div v-if="warnings.length" class="alert warn">
        <strong>주의</strong>
        <ul>
          <li v-for="warning in warnings" :key="warning.message">{{ warning.message }}</li>
        </ul>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { ManualOrderForm } from "../stores/manualOrder";

type Issue = { code: string; message: string };

type UpdatePayload = {
  field: keyof ManualOrderForm;
  value: ManualOrderForm[keyof ManualOrderForm];
};

const props = defineProps<{
  form: ManualOrderForm;
  ratioSum: number;
  errors: Issue[];
  warnings: Issue[];
}>();

const emit = defineEmits<{
  (event: "update", payload: UpdatePayload): void;
}>();

const emitText = (field: keyof ManualOrderForm, event: Event) => {
  const value = (event.target as HTMLInputElement).value;
  emit("update", { field, value });
};

const emitNumber = (field: keyof ManualOrderForm, event: Event) => {
  const raw = (event.target as HTMLInputElement).value;
  const value = raw === "" ? 0 : Number(raw);
  emit("update", { field, value });
};

const emitSelect = (field: keyof ManualOrderForm, event: Event) => {
  const value = (event.target as HTMLSelectElement).value as ManualOrderForm[keyof ManualOrderForm];
  emit("update", { field, value });
};
</script>
