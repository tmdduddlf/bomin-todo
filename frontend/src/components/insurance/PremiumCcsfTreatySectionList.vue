<template>
  <section class="treaty-section-list">
    <article v-for="section in sections" :key="section.sectionKey" class="treaty-section-card">
      <header class="treaty-section-header">
        <div>
          <h3>{{ section.title }}</h3>
          <p>{{ section.enabled ? "활성화된 특약만 계산에 반영됩니다." : "현재는 미가입 상태입니다." }}</p>
        </div>
        <label class="section-switch">
          <input
            type="checkbox"
            :checked="section.enabled"
            @change="onSectionToggle(section.sectionKey, $event)"
          />
          <span>{{ section.enabled ? "ON" : "OFF" }}</span>
        </label>
      </header>

      <div class="treaty-items">
        <div v-for="item in section.items" :key="item.key" class="treaty-item-row">
          <div class="treaty-copy">
            <strong>{{ item.title }}</strong>
            <span>{{ item.description }}</span>
          </div>

          <select
            class="treaty-select"
            :value="String(item.value)"
            :disabled="item.disabled"
            @change="onTreatyChange(section.sectionKey, item.cd, $event)"
          >
            <option v-for="option in item.options" :key="`${item.cd}-${option.value}`" :value="String(option.value)">
              {{ option.label }}
            </option>
          </select>
        </div>
      </div>
    </article>
  </section>
</template>

<script setup lang="ts">
import { computed } from "vue";
import _ from "lodash";
import { premiumCcsfSvc } from "../../services/premiumCcsfService";

const props = defineProps<{
  tabCustomInfo?: Record<string, any>;
}>();

const svc = premiumCcsfSvc.getData();

const sections = computed(() => _.get(props, "tabCustomInfo.sections", []));

const onSectionToggle = (sectionKey: string, event: Event) => {
  const target = event.target as HTMLInputElement | null;
  void svc.tools.toggleSection(sectionKey, !!target?.checked);
};

const onTreatyChange = (sectionKey: string, treatyCd: string, event: Event) => {
  const target = event.target as HTMLSelectElement | null;
  void svc.tools.changeTreatyAmount(sectionKey, treatyCd, Number(target?.value || 0));
};
</script>

<style scoped>
.treaty-section-list {
  display: grid;
  gap: 14px;
}

.treaty-section-card {
  padding: 18px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.95);
  border: 3px solid #102216;
  box-shadow: 8px 8px 0 rgba(16, 34, 22, 0.16);
  display: grid;
  gap: 14px;
}

.treaty-section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.treaty-section-header h3 {
  margin: 0;
  font-size: 20px;
}

.treaty-section-header p {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--color-muted);
}

.section-switch {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: 900;
}

.section-switch input {
  width: 18px;
  height: 18px;
}

.treaty-items {
  display: grid;
  gap: 10px;
}

.treaty-item-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 12px;
  align-items: center;
  padding: 14px;
  border: 2px solid rgba(16, 34, 22, 0.14);
  border-radius: 20px;
  background: #fffef6;
}

.treaty-copy {
  display: grid;
  gap: 4px;
}

.treaty-copy strong {
  font-size: 15px;
}

.treaty-copy span {
  font-size: 12px;
  color: var(--color-muted);
}

.treaty-select {
  min-width: 140px;
  border: 2px solid #102216;
  border-radius: 14px;
  padding: 10px 12px;
  background: #fff;
  font-weight: 800;
}
</style>
