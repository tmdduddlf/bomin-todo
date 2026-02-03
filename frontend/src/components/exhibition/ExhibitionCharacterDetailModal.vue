<template>
  <div class="exhibition-modal-backdrop" @click.self="close" role="presentation">
    <article
      class="exhibition-modal"
      role="dialog"
      aria-modal="true"
      :aria-label="`Details for ${character.name}`"
    >
      <button class="modal-close" type="button" @click="close" aria-label="닫기">
        ✕
      </button>
      <header class="modal-hero" :style="heroStyle">
        <div class="hero-hint">{{ character.imageHint }}</div>
        <div>
          <p class="modal-eyebrow">{{ character.era ?? character.alias ?? "Wild Gallery" }}</p>
          <h3>{{ character.name }}</h3>
          <p>{{ character.summary }}</p>
        </div>
      </header>
    <section class="modal-body">
      <p>{{ character.detail }}</p>
      <ul>
        <li v-for="point in character.highlightPoints" :key="point">{{ point }}</li>
      </ul>
      <div class="kid-modal">
        <span class="kid-note">초1·초2 추천 포인트</span>
        <ul>
          <li v-for="point in character.kidPoints" :key="point">{{ point }}</li>
        </ul>
      </div>
      <div class="tag-row">
        <span v-for="tag in character.tags" :key="tag" class="tag">{{ tag }}</span>
      </div>
    </section>
    </article>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import type { ExhibitionCharacter } from "../../data/exhibitionCharacters";

const props = defineProps<{ character: ExhibitionCharacter }>();
const emit = defineEmits<{ (event: "close"): void }>();

const heroStyle = computed(() => ({
  background: `linear-gradient(135deg, ${props.character.accent}, rgba(15, 23, 42, 0.85))`,
}));

const close = () => emit("close");
</script>

<style scoped>
.exhibition-modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15, 15, 15, 0.65);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  z-index: 60;
}

.exhibition-modal {
  width: min(760px, 100%);
  background: linear-gradient(180deg, #0f0f0f, #141414);
  border-radius: 26px;
  border: 6px solid #fff;
  box-shadow: 0 25px 45px rgba(0, 0, 0, 0.7);
  position: relative;
  overflow: hidden;
  display: grid;
  gap: 16px;
}

.exhibition-modal::after {
  content: "";
  position: absolute;
  inset: 20px;
  border: 2px dashed rgba(255, 255, 255, 0.25);
  border-radius: 20px;
  pointer-events: none;
}

.modal-close {
  position: absolute;
  top: 12px;
  right: 12px;
  border: none;
  background: transparent;
  font-size: 20px;
  cursor: pointer;
  font-weight: 700;
  color: #fff;
}

.modal-hero {
  padding: 28px;
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 18px;
  color: #fff;
}

.hero-hint {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  border: 3px solid rgba(255, 255, 255, 0.8);
  display: grid;
  place-items: center;
  font-weight: 900;
  letter-spacing: 0.4em;
  background: rgba(255, 255, 255, 0.12);
}

.modal-eyebrow {
  font-size: 12px;
  letter-spacing: 0.3em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 4px;
}

.modal-body {
  padding: 24px 28px 32px;
  display: grid;
  gap: 12px;
  color: #e2e8f0;
}

.modal-body p {
  margin: 0;
  color: #f8fafc;
}

.modal-body ul {
  margin: 0;
  padding-left: 18px;
  color: #cbd5f5;
  display: grid;
  gap: 8px;
}

.kid-modal {
  border: 2px solid rgba(248, 250, 252, 0.4);
  border-radius: 16px;
  padding: 10px 14px;
  background: rgba(15, 23, 42, 0.25);
}

.kid-modal ul {
  margin: 6px 0 0;
  padding-left: 16px;
  display: grid;
  gap: 4px;
  color: #f8fafc;
  font-size: 13px;
}

.kid-modal .kid-note {
  font-size: 11px;
  letter-spacing: 0.2em;
  text-transform: uppercase;
  color: #dbeafe;
}

.tag-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag {
  padding: 4px 10px;
  border-radius: 999px;
  border: 2px solid rgba(248, 250, 252, 0.6);
  background: rgba(248, 250, 252, 0.05);
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  box-shadow: inset 0 0 0 2px rgba(15, 23, 42, 0.2);
}
</style>
