<template>
  <section class="page success-page">
    <div class="confetti" aria-hidden="true">
      <span v-for="piece in confettiPieces" :key="piece" :style="pieceStyle(piece)"></span>
    </div>

    <div class="success-hero card neo-card">
      <div class="trophy">🏆</div>
      <h1>Success!</h1>
      <p>You beat the timer!</p>
    </div>

    <div class="reward-grid">
      <div class="card reward-card">
        <div class="reward-title">GOLD EARNED</div>
        <div class="reward-value">+50 Gold</div>
      </div>
      <div class="card reward-card">
        <div class="reward-title">NEW BADGE</div>
        <div class="reward-value">Speed Math (NEW)</div>
      </div>
    </div>

    <button class="button-primary" type="button" @click="goNext">
      Go to Next Page →
    </button>
    <button class="button-ghost" type="button" @click="takeBreak">
      Take a Break
    </button>
  </section>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { useRouter } from "vue-router";
import { useQuestStore } from "../stores/quest";

const router = useRouter();
const store = useQuestStore();

onMounted(() => {
  store.initialize();
});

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
  store.goNextPage();
  router.push("/");
};

const takeBreak = () => {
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
</style>
