<template>
  <section class="page dashboard-page">
    <header class="topbar">
      <div class="profile">
        <div class="avatar">
          <span>🧭</span>
          <div class="level">Lvl {{ store.user.level }}</div>
        </div>
        <div>
          <div class="role">Explorer</div>
          <div class="title">{{ store.user.name }}'s Quest</div>
        </div>
      </div>
      <div class="stars">
        ⭐ <strong>{{ store.user.stars }}</strong>
      </div>
    </header>

    <div class="hero">
      <h1>
        Ready for <span class="hero-accent">Adventure?</span> 🚀
      </h1>
      <p class="small-text">Keep going! You're almost at the swamp.</p>
    </div>

    <div class="card neo-card next-card">
      <div>
        <span class="pill">Next Stop</span>
        <div class="next-title">{{ currentTitle }}</div>
        <div class="next-subtitle">{{ currentSubtitle }}</div>
      </div>
      <button class="icon-button" type="button" aria-label="Open map">
        🗺️
      </button>
    </div>

    <div class="card timeline-card">
      <h2 class="section-title">Quest Timeline</h2>
      <QuestTimeline :pages="store.questPages" @open-timer="goTimer" />
    </div>

    <div class="card neo-card trophy-card">
      <div>
        <div class="section-title">Trophy Room</div>
        <div class="small-text">
          {{ store.badges.length }} badges · {{ newBadgeCount }} new
        </div>
      </div>
      <button class="link-button" type="button" @click="openTrophy">
        View All
      </button>
    </div>

    <div class="sticky-cta">
      <button class="button-primary" type="button" @click="startMission">
        START MISSION / PAGE {{ currentPageLabel }} TIMER
      </button>
    </div>

    <TrophyModal
      :visible="showTrophies"
      :badges="store.badges"
      @close="closeTrophy"
    />
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { useQuestStore } from "../stores/quest";
import QuestTimeline from "../components/QuestTimeline.vue";
import TrophyModal from "../components/TrophyModal.vue";

const store = useQuestStore();
const router = useRouter();

onMounted(() => {
  store.initialize();
});

const currentPage = computed(() => store.currentPage);
const currentPageLabel = computed(() => currentPage.value?.id ?? "--");
const currentTitle = computed(() => currentPage.value?.title ?? "Next Page");
const currentSubtitle = computed(
  () => currentPage.value?.subtitle ?? "Choose a quest to begin"
);
const newBadgeCount = computed(() =>
  store.badges.filter((badge) => badge.isNew).length
);

const showTrophies = ref(false);

const openTrophy = () => {
  showTrophies.value = true;
};

const closeTrophy = () => {
  showTrophies.value = false;
  store.markBadgeSeen();
};

const goTimer = () => {
  if (!currentPage.value) return;
  if (!store.activeQuest) {
    store.startQuest(currentPage.value.id, currentPage.value.defaultDurationSec);
  }
  router.push("/timer");
};

const startMission = () => {
  if (!currentPage.value) return;
  store.startQuest(currentPage.value.id, currentPage.value.defaultDurationSec);
  router.push("/timer");
};
</script>

<style scoped>
.dashboard-page {
  padding-bottom: 90px;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.profile {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  position: relative;
  width: 54px;
  height: 54px;
  border-radius: 50%;
  background: linear-gradient(140deg, #a7f3ce, #65d7ff);
  display: grid;
  place-items: center;
  font-size: 24px;
  border: 3px solid var(--color-ink);
  box-shadow: 4px 4px 0 rgba(16, 34, 22, 0.6);
}

.level {
  position: absolute;
  bottom: -8px;
  right: -6px;
  background: var(--color-primary);
  border-radius: 999px;
  padding: 4px 8px;
  font-size: 10px;
  font-weight: 800;
  border: 2px solid var(--color-ink);
}

.role {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.2em;
  color: var(--color-muted);
}

.title {
  font-size: 18px;
  font-weight: 800;
}

.stars {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: var(--color-surface);
  padding: 8px 14px;
  border-radius: 999px;
  border: 2px solid rgba(16, 34, 22, 0.12);
  box-shadow: 2px 4px 0 rgba(16, 34, 22, 0.25);
  font-size: 14px;
}

.hero {
  text-align: center;
}

.hero h1 {
  font-size: 30px;
  margin: 0;
  font-weight: 900;
}

.hero-accent {
  color: var(--color-primary-dark);
}

.next-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #e2f7ff, #e3ffe5);
}

.next-title {
  font-size: 22px;
  font-weight: 900;
  margin-top: 10px;
}

.next-subtitle {
  font-size: 14px;
  color: var(--color-sky);
  font-weight: 700;
}

.timeline-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.section-title {
  font-size: 16px;
  font-weight: 800;
}

.trophy-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.sticky-cta {
  position: sticky;
  bottom: 16px;
  padding-top: 8px;
  background: linear-gradient(
    180deg,
    rgba(245, 247, 244, 0),
    rgba(245, 247, 244, 0.95) 40%
  );
}
</style>
