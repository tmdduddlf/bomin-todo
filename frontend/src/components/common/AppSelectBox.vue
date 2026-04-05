<template>
  <article class="sel-box">
    <div class="sel-meta">
      <div>
        <label class="sel-label">{{ _.get(box, "label", "") }}</label>
        <p class="sel-desc">{{ _.get(box, "desc", "") }}</p>
      </div>
      <span class="sel-mode">{{ _.get(box, "mode", "").toUpperCase() }}</span>
    </div>

    <select class="sel" :value="String(_.get(box, 'val', ''))" @change="onChg">
      <option
        v-for="opt in _.get(box, 'itemList', [])"
        :key="`${_.get(box, 'id')}-${opt.value}`"
        :value="String(opt.value)"
      >
        {{ opt.label }}
      </option>
    </select>

    <div class="sel-foot">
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

function onChg(e: Event) {
  var tar = e.target as HTMLSelectElement | null;
  emit("chg", String(_.get(props, "box.id", "")), String(tar?.value || ""));
}
</script>

<style scoped>
.sel-box {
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

.sel-meta {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.sel-label {
  font-size: 13px;
  font-weight: 900;
  display: block;
}

.sel-desc {
  margin: 6px 0 0;
  color: #4b5e52;
  font-size: 13px;
  line-height: 1.45;
}

.sel-mode {
  flex: none;
  padding: 8px 10px;
  border: 3px solid #102216;
  border-radius: 999px;
  background: #102216;
  color: #fffef7;
  font-size: 11px;
  font-weight: 900;
}

.sel {
  width: 100%;
  min-height: 52px;
  padding: 12px 14px;
  border: 3px solid #102216;
  border-radius: 18px;
  background: #ffffff;
  font-weight: 800;
  font-size: 15px;
  color: #102216;
  outline: none;
}

.sel:focus {
  box-shadow: 0 0 0 4px rgba(31, 231, 107, 0.18);
}

.sel-foot {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  color: #5b6b61;
  font-size: 12px;
  font-weight: 700;
}

@media (max-width: 720px) {
  .sel-meta,
  .sel-foot {
    display: grid;
  }
}
</style>
