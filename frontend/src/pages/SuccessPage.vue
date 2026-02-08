<template>
  <section class="page success-page">
    <div v-if="levelUpFxVisible" class="levelup-overlay" aria-hidden="true">
      <div class="levelup-burst"></div>
      <div class="levelup-burst second"></div>
      <div class="levelup-card">
        <div class="levelup-title">LEVEL UP!</div>
        <div class="levelup-value">Lv {{ levelUpFxLevel }}</div>
      </div>
    </div>

    <div class="confetti" aria-hidden="true">
      <span v-for="piece in confettiPieces" :key="piece" :style="pieceStyle(piece)"></span>
    </div>

    <div class="success-hero card neo-card">
      <div class="trophy">🏆</div>
      <h1>완료!</h1>
      <p>숙제를 성공적으로 마쳤어요.</p>
    </div>

    <div class="reward-grid">
      <div class="card reward-card">
        <div class="reward-title">STARS</div>
        <div class="reward-value">{{ store.summary.stars }} Stars</div>
      </div>
      <div class="card reward-card">
        <div class="reward-title">LEVEL</div>
        <div class="reward-value">Lv {{ store.summary.level }}</div>
      </div>
    </div>

    <button class="button-primary" type="button" @click="goNext">
      목록으로 돌아가기 →
    </button>
  </section>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";
import { useQuestStore } from "../stores/quest";

const router = useRouter();
const auth = useAuthStore();
const store = useQuestStore();
const levelUpFxVisible = ref(false);
const levelUpFxLevel = ref(0);
let levelUpFxTimer: number | null = null;

onMounted(() => {
  void init();
});

onBeforeUnmount(() => {
  if (typeof window !== "undefined" && levelUpFxTimer !== null) {
    window.clearTimeout(levelUpFxTimer);
  }
});

watch(
  () => store.levelUpFxToken,
  () => {
    tryPlayPendingLevelUpFx();
  }
);

const init = async () => {
  await auth.loadSession();
  if (!auth.loggedIn) {
    router.replace("/login");
    return;
  }
  try {
    await store.loadTasks();
    tryPlayPendingLevelUpFx();
  } catch (err) {
    if (err instanceof Error && err.message === "unauthorized") {
      router.replace("/login");
      return;
    }
  }
};

const playLevelUpFx = (level: number) => {
  levelUpFxLevel.value = level;
  levelUpFxVisible.value = false;
  if (typeof window !== "undefined" && levelUpFxTimer !== null) {
    window.clearTimeout(levelUpFxTimer);
  }
  if (typeof window !== "undefined") {
    window.requestAnimationFrame(() => {
      levelUpFxVisible.value = true;
    });
    levelUpFxTimer = window.setTimeout(() => {
      levelUpFxVisible.value = false;
      levelUpFxTimer = null;
    }, 1700);
  }
};

const tryPlayPendingLevelUpFx = () => {
  if (!store.hasPendingLevelUpEffect) return;
  const level = store.levelUpFxLevel ?? store.summary.level;
  store.consumeLevelUpEffect();
  playLevelUpFx(level);
};

const confettiPieces = Array.from({ length: 14 }, (_, index) => index);

const pieceStyle = (index: number) => {
  const colors = ["#1fe76b", "#ffd44d", "#3ec7d8", "#ff8f6b"];
  const left = 6 + index * 6;
  return {
    left: `${left}%`,
    background: colors[index % colors.length],
    animationDelay: `${index * 0.1}s`,
  };
};

const goNext = () => {
  router.push("/");
};
</script>

<style scoped>
.success-page {
  position: relative;
  min-height: 100dvh;
  justify-content: center;
  background-image: radial-gradient(rgba(16, 34, 22, 0.1) 1px, transparent 1px);
  background-size: 18px 18px;
}

.levelup-overlay {
  position: fixed;
  inset: 0;
  z-index: 30;
  pointer-events: none;
  display: grid;
  place-items: center;
}

.levelup-card {
  background: #fff6b3;
  border: 4px solid var(--color-ink);
  border-radius: 22px;
  padding: 18px 22px;
  min-width: 220px;
  text-align: center;
  box-shadow: 10px 10px 0 rgba(16, 34, 22, 0.65);
  animation: levelup-pop 0.5s ease-out both;
}

.levelup-title {
  font-size: 14px;
  font-weight: 900;
  letter-spacing: 0.18em;
}

.levelup-value {
  margin-top: 8px;
  font-size: 34px;
  font-weight: 900;
  line-height: 1;
}

.levelup-burst {
  position: absolute;
  width: 240px;
  height: 240px;
  border: 12px solid rgba(255, 212, 77, 0.8);
  border-radius: 50%;
  animation: levelup-ring 0.8s ease-out both;
}

.levelup-burst.second {
  border-color: rgba(31, 231, 107, 0.7);
  animation-delay: 0.12s;
}

.confetti {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.confetti span {
  position: absolute;
  top: -10px;
  width: 10px;
  height: 18px;
  border-radius: 2px;
  animation: confetti 1.6s ease-in-out forwards;
}

.success-hero {
  text-align: center;
  gap: 6px;
  padding: 24px;
}

.trophy {
  font-size: 48px;
}

.success-hero h1 {
  margin: 0;
  font-size: 30px;
}

.success-hero p {
  margin: 0;
  font-weight: 700;
  color: var(--color-muted);
}

.reward-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 14px;
}

.reward-card {
  text-align: center;
  border: 3px solid var(--color-ink);
  box-shadow: 4px 4px 0 rgba(16, 34, 22, 0.6);
}

.reward-title {
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.2em;
  color: var(--color-muted);
}

.reward-value {
  font-size: 20px;
  font-weight: 900;
  margin-top: 8px;
}

@media (min-width: 420px) {
  .reward-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@keyframes levelup-pop {
  0% {
    transform: scale(0.6) rotate(-3deg);
    opacity: 0;
  }
  70% {
    transform: scale(1.05) rotate(1deg);
    opacity: 1;
  }
  100% {
    transform: scale(1) rotate(0deg);
    opacity: 1;
  }
}

@keyframes levelup-ring {
  0% {
    transform: scale(0.45);
    opacity: 0.85;
  }
  100% {
    transform: scale(1.2);
    opacity: 0;
  }
}
</style>
