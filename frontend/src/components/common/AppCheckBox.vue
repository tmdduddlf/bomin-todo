<template>
  <article class="check-box">
    <div class="check-meta">
      <div>
        <label class="check-label">{{ _.get(box, "label", "") }}</label>
        <p class="check-desc">{{ _.get(box, "desc", "") }}</p>
      </div>
      <span class="check-mode">{{ _.get(box, "mode", "").toUpperCase() }}</span>
    </div>

    <fieldset class="check-group">
      <legend class="sr-only">옵션 그룹</legend>
      <label
        v-for="opt in _.get(box, 'itemList', [])"
        :key="`${_.get(box, 'id')}-${opt.value}`"
        class="check-item"
        :class="{ 'is-checked': isChecked(opt.value) }"
      >
        <input
          type="checkbox"
          :value="String(opt.value)"
          :checked="isChecked(opt.value)"
          @change="onChg(String(opt.value), $event)"
        />
        <span class="check-custom"></span>
        <span class="check-text">{{ opt.label }}</span>
      </label>
    </fieldset>

    <div class="check-foot">
      <span>현재값 {{ formatValues(_.get(box, "val", [])) }}</span>
      <span>이전값 {{ formatValues(_.get(box, "prvVal", [])) }}</span>
    </div>
  </article>
</template>

<script setup lang="ts">
import _ from "lodash";

const props = defineProps<{
  box: Record<string, any>;
}>();

const emit = defineEmits<{
  (e: "chg", id: string, val: string[]): void;
}>();

function isChecked(value: any): boolean {
  const currentValues = _.get(props.box, "val", []);
  return _.includes(currentValues, String(value));
}

function onChg(val: string, event: Event) {
  const target = event.target as HTMLInputElement;
  const currentValues = _.get(props.box, "val", []);
  let newValues: string[];

  if (target.checked) {
    newValues = [...currentValues, val];
  } else {
    newValues = _.without(currentValues, val);
  }

  emit("chg", String(_.get(props, "box.id", "")), newValues);
}

function formatValues(values: any[]): string {
  if (!values || values.length === 0) {
    return "(없음)";
  }
  return String(values.join(", "));
}
</script>

<style scoped>
.check-box {
  display: grid;
  gap: 12px;
  padding: 18px;
  border: 3px solid #102216;
  border-radius: 24px;
  background:
    radial-gradient(circle at top left, rgba(255, 210, 117, 0.45), transparent 36%),
    #fffef7;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.14);
}

.check-meta {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.check-label {
  font-size: 13px;
  font-weight: 900;
  display: block;
}

.check-desc {
  margin: 6px 0 0;
  color: #4b5e52;
  font-size: 13px;
  line-height: 1.45;
}

.check-mode {
  flex: none;
  padding: 8px 10px;
  border: 3px solid #102216;
  border-radius: 999px;
  background: #102216;
  color: #fffef7;
  font-size: 11px;
  font-weight: 900;
}

.check-group {
  display: grid;
  gap: 10px;
  padding: 0;
  margin: 0;
  border: none;
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
  border-width: 0;
}

.check-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border: 3px solid #102216;
  border-radius: 18px;
  background: #ffffff;
  cursor: pointer;
  transition: all 0.15s ease;
  position: relative;
}

.check-item:hover {
  background: #f8faf9;
  transform: translate(-2px, -2px);
  box-shadow: 4px 4px 0 rgba(16, 34, 22, 0.12);
}

.check-item.is-checked {
  background: #102216;
  color: #fffef7;
  border-color: #102216;
}

.check-item input[type="checkbox"] {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
}

.check-custom {
  flex: none;
  width: 22px;
  height: 22px;
  border: 3px solid currentColor;
  border-radius: 6px;
  position: relative;
  background: transparent;
}

.check-item.is-checked .check-custom::after {
  content: "";
  position: absolute;
  top: 2px;
  left: 6px;
  width: 6px;
  height: 10px;
  border: solid currentColor;
  border-width: 0 3px 3px 0;
  transform: rotate(45deg);
}

.check-text {
  font-weight: 800;
  font-size: 15px;
}

.check-foot {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  color: #5b6b61;
  font-size: 12px;
  font-weight: 700;
}

@media (max-width: 720px) {
  .check-meta,
  .check-foot {
    display: grid;
  }
}
</style>
