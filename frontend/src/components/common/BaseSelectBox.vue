<template>
  <select
    :id="boxId"
    :name="boxId"
    :data-box-id="boxId"
    :aria-label="boxId"
    class="sel"
    :value="modelValue"
    @change="onChange"
  >
    <option
      v-for="item in items"
      :key="`${boxId}-${_.get(item, 'value', '')}`"
      :value="String(_.get(item, 'value', ''))"
    >
      {{ _.get(item, "label", "") }}
    </option>
  </select>
</template>

<script setup lang="ts">
import _ from "lodash";

const props = defineProps<{
  boxId: string;
  items: any[];
  modelValue: string;
  changeFn?: (payload: any) => any;
}>();

function onChange(event: Event) {
  const target = event.target as HTMLSelectElement | null;
  let payload = {};
  let result = true;

  if (!target) {
    return;
  }

  payload = {
    boxId: props.boxId,
    prevValue: String(props.modelValue || ""),
    nextValue: String(target.value || ""),
  };

  if (props.changeFn) {
    result = props.changeFn(payload);
  }

  if (result === false) {
    target.value = String(props.modelValue || "");
  }
}
</script>

<style scoped>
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
</style>
