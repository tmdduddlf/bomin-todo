<template>
  <section class="panel period-form">
    <header class="form-header">
      <div>
        <span class="eyebrow">직접 추가</span>
        <h3>납입기간 추가</h3>
        <p class="panel-sub">필요한 납입기간을 입력하고 즉시 적용합니다.</p>
      </div>
      <div v-if="note" class="form-note">{{ note }}</div>
    </header>

    <form class="form-grid" @submit.prevent="emit('submit')">
      <label class="field">
        <span>표시 이름</span>
        <input
          :value="form.label"
          type="text"
          placeholder="예: 20년 납입"
          :aria-invalid="Boolean(errors.label)"
          aria-describedby="period-label-error"
          @input="emit('update', 'label', ($event.target as HTMLInputElement).value)"
        />
        <small v-if="errors.label" id="period-label-error" class="field-error">
          {{ errors.label }}
        </small>
      </label>

      <label class="field">
        <span>기간(년)</span>
        <input
          :value="form.value"
          type="number"
          inputmode="numeric"
          min="1"
          placeholder="예: 20"
          :aria-invalid="Boolean(errors.value)"
          aria-describedby="period-value-error"
          @input="emit('update', 'value', ($event.target as HTMLInputElement).value)"
        />
        <small v-if="errors.value" id="period-value-error" class="field-error">
          {{ errors.value }}
        </small>
      </label>

      <button class="btn primary" type="submit">납입기간 추가</button>
    </form>

    <div class="form-preview">
      <div>
        <span class="preview-label">미리보기</span>
        <strong>{{ form.label || "새 납입기간" }}</strong>
      </div>
      <span class="preview-meta">
        {{ form.value ? `${form.value}년` : "기간 입력 대기" }}
      </span>
    </div>
  </section>
</template>

<script setup lang="ts">
// [PATCH:insurance-premium-period-sheet] form component for adding payment period
const props = defineProps<{
  form: { label: string; value: string };
  errors: { label: string; value: string };
  note: string;
}>();

const emit = defineEmits<{
  (event: "update", field: "label" | "value", value: string): void;
  (event: "submit"): void;
}>();
</script>
