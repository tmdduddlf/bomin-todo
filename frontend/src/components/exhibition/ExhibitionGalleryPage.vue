<template>
  <section class="panel exhibition-panel">
    <header class="gallery-hero">
      <p class="eyebrow">Metal Cardbot Archives</p>
      <h2>Metal Cardbot W character gallery</h2>
      <p class="panel-sub">
        큐레이션 스페이스처럼 캐릭터들을 섹션으로 나누고, Light / Shadow 의도를 드러내며 이야기와 비주얼을 함께 전달합니다.
      </p>
      <div class="gallery-notes">
        <article class="note-card">
          <strong>정기방송</strong>
          <p>2025년 12월 4일 EBS1에서 시즌 3 로 시작한 W 아크는 Wild Cardbot을 중심으로 전개됩니다.</p>
        </article>
        <article class="note-card">
          <strong>심층 감상</strong>
          <p>각 캐릭터 카드는 플레이스홀더 이미지와 설명을 동시에 제공하며, 테마별 디테일을 드러냅니다.</p>
        </article>
        <article class="note-card">
          <strong>확장 가능</strong>
          <p>프론트와 백엔드에 동일 schema를 둬 데이터 추가·교체를 쉽게 만들었고, 이미지 URL도 나중에 주입 가능합니다.</p>
        </article>
      </div>
    </header>

    <p v-if="error" class="alert warn" role="status">{{ error }}</p>
    <p v-else-if="loading" class="gallery-loading">현재 데이터를 불러오는 중입니다...</p>

    <div v-else class="character-grid">
      <article
        v-for="character in characters"
        :key="character.id"
        class="character-card"
        @click="openDetail(character)"
      >
        <div class="character-image" :style="cardImageStyle(character)">
          <span>{{ character.imageHint }}</span>
        </div>
        <div class="character-body">
          <div class="tag-row">
            <span v-for="tag in character.tags" :key="tag" class="tag">{{ tag }}</span>
          </div>
          <strong>{{ character.name }}</strong>
          <p>{{ character.summary }}</p>
          <div class="kid-points">
            <span class="kid-note">초1·초2 집중 포인트</span>
            <ul>
              <li v-for="point in character.kidPoints" :key="point">{{ point }}</li>
            </ul>
          </div>
          <button class="btn ghost" type="button" @click.stop="openDetail(character)">
            상세 보기
          </button>
        </div>
      </article>
    </div>

    <footer class="gallery-footer">
      <p>
        플레이스홀더 아트는 색상/문구로 만들어졌으며, 추후 API/seed 데이터에 imageUrl을 추가해 교체할 수 있습니다.
      </p>
    </footer>

    <ExhibitionCharacterDetailModal
      v-if="selectedCharacter"
      :character="selectedCharacter"
      @close="selectedCharacter = null"
    />
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { exhibitionCharacterSeed } from "../../data/exhibitionCharacters";
import type { ExhibitionCharacter } from "../../data/exhibitionCharacters";
import ExhibitionCharacterDetailModal from "./ExhibitionCharacterDetailModal.vue";

const characters = ref<ExhibitionCharacter[]>([]);
const selectedCharacter = ref<ExhibitionCharacter | null>(null);
const loading = ref(true);
const error = ref<string | null>(null);

const fetchCharacters = async () => {
  try {
    const response = await fetch("/api/exhibition/characters");
    if (!response.ok) {
      throw new Error("실시간 전시 캐릭터를 가져오는 데 실패했습니다.");
    }
    const liveData: ExhibitionCharacter[] = await response.json();
    characters.value = liveData;
  } catch (err) {
    if (err instanceof Error) {
      error.value = err.message;
    } else {
      error.value = "데이터를 가져오는 중 오류가 발생했습니다.";
    }
    characters.value = exhibitionCharacterSeed;
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchCharacters();
});

const openDetail = (character: ExhibitionCharacter) => {
  selectedCharacter.value = character;
};

const cardImageStyle = (character: ExhibitionCharacter) => ({
  background: `linear-gradient(135deg, ${character.accent}, rgba(15, 23, 42, 0.85))`,
});
</script>

<style scoped>
.exhibition-panel {
  border: 6px solid #050505;
  border-radius: 26px;
  padding: 28px;
  background: linear-gradient(135deg, #fefefe, #f2f2f5);
  box-shadow: 0 20px 34px rgba(0, 0, 0, 0.35);
  position: relative;
  overflow: hidden;
}

.exhibition-panel::before,
.exhibition-panel::after {
  content: "";
  position: absolute;
  inset: 12px;
  border: 2px dashed rgba(15, 23, 42, 0.35);
  pointer-events: none;
}

.exhibition-panel::after {
  inset: 18px;
  border-style: solid;
  border-width: 0 0 4px 4px;
  border-color: rgba(15, 23, 42, 0.35);
}

.gallery-hero {
  display: grid;
  gap: 12px;
  border-bottom: 4px solid #050505;
  padding-bottom: 20px;
}

.eyebrow {
  letter-spacing: 0.5em;
  font-size: 11px;
  text-transform: uppercase;
}

.gallery-notes {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 12px;
  margin-top: 12px;
}

.note-card {
  border: 3px solid #050505;
  border-radius: 18px;
  padding: 16px;
  background: radial-gradient(circle at top left, rgba(14, 165, 233, 0.25), transparent 40%),
    rgba(255, 255, 255, 0.96);
  box-shadow: inset 0 0 0 4px rgba(255, 255, 255, 0.8), 6px 10px 20px rgba(0, 0, 0, 0.3);
  min-height: 130px;
}

.character-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 18px;
  margin-top: 24px;
  border: 4px dashed rgba(15, 23, 42, 0.4);
  padding: 18px;
  border-radius: 28px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.9), rgba(243, 244, 255, 0.8));
}

.character-card {
  cursor: pointer;
  border-radius: 20px;
  overflow: hidden;
  border: 5px solid #050505;
  background: #fefefe;
  box-shadow:
    inset 0 0 0 4px rgba(15, 15, 15, 0.25),
    12px 18px 34px rgba(15, 23, 42, 0.35);
  display: grid;
  gap: 14px;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
  position: relative;
}

.character-card::after {
  content: "";
  position: absolute;
  inset: 14px;
  border: 2px solid rgba(14, 165, 233, 0.4);
  border-radius: 14px;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.character-card:hover {
  transform: translateY(-6px);
  box-shadow:
    inset 0 0 0 4px rgba(14, 165, 233, 0.25),
    18px 24px 42px rgba(15, 23, 42, 0.45);
}

.character-card:hover::after {
  opacity: 1;
}

.character-image {
  min-height: 150px;
  display: grid;
  place-items: center;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 700;
  font-size: 32px;
  letter-spacing: 0.45em;
  text-transform: uppercase;
  mix-blend-mode: screen;
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.45);
}

.character-body {
  padding: 16px 20px 20px;
  display: grid;
  gap: 10px;
}

.character-body strong {
  font-size: 18px;
  text-transform: uppercase;
  letter-spacing: 0.2em;
}

.character-body p {
  margin: 0;
  color: #0f172a;
  font-size: 13px;
  line-height: 1.4;
}

.kid-points {
  border: 2px solid #0f172a;
  border-radius: 14px;
  padding: 10px 12px;
  background: rgba(240, 248, 255, 0.9);
  box-shadow: inset 0 0 0 2px rgba(14, 165, 233, 0.3);
  display: grid;
  gap: 6px;
}

.kid-note {
  font-size: 11px;
  letter-spacing: 0.2em;
  text-transform: uppercase;
  color: #0f172a;
}

.kid-points ul {
  margin: 0;
  padding-left: 16px;
  display: grid;
  gap: 4px;
}

.kid-points li {
  font-size: 12px;
  color: #1f2937;
  line-height: 1.3;
}

.gallery-footer {
  margin-top: 20px;
  border-top: 3px solid rgba(15, 23, 42, 0.45);
  padding-top: 16px;
  color: #1f2937;
  font-size: 12px;
}

.gallery-loading {
  color: #0f172a;
  font-weight: 600;
  margin-top: 12px;
}

.alert.warn {
  margin-top: 16px;
}

.tag-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag {
  padding: 4px 12px;
  border-radius: 999px;
  border: 2px solid #0f172a;
  background: #e2e8f0;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.15em;
  box-shadow: inset 0 0 0 2px rgba(255, 255, 255, 0.8);
}
</style>
