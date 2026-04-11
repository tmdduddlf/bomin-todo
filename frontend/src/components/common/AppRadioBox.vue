<template>
  <article class="radio-box">
    <div class="radio-meta">
      <div>
        <label class="radio-label">{{ _.get(box, "label", "") }}</label>
        <p class="radio-desc">{{ _.get(box, "desc", "") }}</p>
      </div>
      <span class="radio-mode">{{ _.get(box, "mode", "").toUpperCase() }}</span>
    </div>

    <fieldset class="radio-group">
      <legend class="sr-only">옵션 그룹</legend>
      <label
        v-for="opt in _.get(box, 'itemList', [])"
        :key="`${_.get(box, 'id')}-${opt.value}`"
        class="radio-item"
        :class="{ 'is-selected': String(opt.value) === String(_.get(box, 'val', '')) }"
      >
        <input
          type="radio"
          :name="`radio-${_.get(box, 'id')}`"
          :value="String(opt.value)"
          :checked="String(opt.value) === String(_.get(box, 'val', ''))"
          @change="onChg(String(opt.value))"
        />
        <span class="radio-custom"></span>
        <span class="radio-text">{{ opt.label }}</span>
      </label>
    </fieldset>

    <div class="radio-foot">
      <span>현재값 {{ String(_.get(box, "val", "")) }}</span>
      <span>이전값 {{ String(_.get(box, "prvVal", "")) }}</span>
    </div>
  </article>
</template>

<script setup lang="ts">
import _ from "lodash";

const props = defineProps<{
  box: Record<string, any>;
}>();

const emit = defineEmits<{
  (e: "chg", id: string, val: string): void;
}>();

function onChg(val: string) {
  emit("chg", String(_.get(props, "box.id", "")), val);
}
</script>

<style scoped>
.radio-box {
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

.radio-meta {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.radio-label {
  font-size: 13px;
  font-weight: 900;
  display: block;
}

.radio-desc {
  margin: 6px 0 0;
  color: #4b5e52;
  font-size: 13px;
  line-height: 1.45;
}

.radio-mode {
  flex: none;
  padding: 8px 10px;
  border: 3px solid #102216;
  border-radius: 999px;
  background: #102216;
  color: #fffef7;
  font-size: 11px;
  font-weight: 900;
}

.radio-group {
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

.radio-item {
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

.radio-item:hover {
  background: #f8faf9;
  transform: translate(-2px, -2px);
  box-shadow: 4px 4px 0 rgba(16, 34, 22, 0.12);
}

.radio-item.is-selected {
  background: #102216;
  color: #fffef7;
  border-color: #102216;
}

.radio-item input[type="radio"] {
  width: 18px;
  height: 18px;
  margin: 0;
  accent-color: currentColor;
  cursor: pointer;
}

.radio-custom {
  display: none;
}

.radio-text {
  font-weight: 800;
  font-size: 15px;
}

.radio-foot {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  color: #5b6b61;
  font-size: 12px;
  font-weight: 700;
}

@media (max-width: 720px) {
  .radio-meta,
  .radio-foot {
    display: grid;
  }
}
</style>
