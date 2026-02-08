<template>
  <section class="page timer-page">
    <header class="timer-header">
      <button class="icon-button" type="button" aria-label="Close" @click="goHome">
        ✕
      </button>
      <div class="quest-pill">
        <span>🏁</span>
        <span>{{ questLabel }}</span>
      </div>
      <button class="icon-button" type="button" @click="togglePause">
        {{ isRunning ? "⏸️" : "▶️" }}
      </button>
    </header>

    <div class="timer-body">
      <ProgressRing :remaining-sec="remainingSec" :total-sec="totalSec">
        <div class="timer-values">
          <div class="timer-time">{{ formattedTime }}</div>
          <div class="timer-label">Time Left</div>
        </div>
      </ProgressRing>

      <div class="encouragement">
        <div class="bubble">
          <p>{{ encouragement }}</p>
        </div>
        <div class="mascot">
          🐻
          <span class="mascot-badge">⚡</span>
        </div>
      </div>
    </div>

    <div class="timer-footer">
      <button
        class="button-primary"
        type="button"
        :disabled="timeUp"
        @click="completeChallenge"
      >
        {{ actionLabel }}
      </button>
      <p v-if="timeUp" class="timeup-text">
        Time's up! Next time you'll do even better.
      </p>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import ProgressRing from "../components/ProgressRing.vue";
import { useAuthStore } from "../stores/auth";
import { useQuestStore } from "../stores/quest";

const auth = useAuthStore();
const store = useQuestStore();
const router = useRouter();

onMounted(() => {
  void init();
});

const init = async () => {
  await auth.loadSession();
  if (!auth.loggedIn) {
    router.replace("/login");
    return;
  }
  if (!store.activeQuest || !store.activeTask) {
    try {
      await store.loadTasks();
    } catch (err) {
      if (err instanceof Error && err.message === "unauthorized") {
        router.replace("/login");
        return;
      }
    }
  }
  if (!store.activeQuest || !store.activeTask) {
    router.replace("/");
    return;
  }
};

const remainingSec = computed(() => store.activeQuest?.remainingSec ?? 0);
const totalSec = computed(() => store.activeQuest?.totalSec ?? 1);
const isRunning = computed(() => store.activeQuest?.isRunning ?? false);
const questLabel = computed(() => {
  if (!store.activeTask) return "Quest";
  return `${store.activeTask.category} · ${store.activeTask.title}`;
});

const timeUp = computed(() => remainingSec.value === 0);

const formattedTime = computed(() => {
  const minutes = Math.floor(remainingSec.value / 60);
  const seconds = remainingSec.value % 60;
  return `${String(minutes).padStart(2, "0")}:${String(seconds).padStart(2, "0")}`;
});

const encouragement = computed(() => {
  if (timeUp.value) return "We can try again tomorrow!";
  if (remainingSec.value < 60) {
    return "Almost there, Bomin!";
  }
  return "You can do it, Bomin!";
});

const actionLabel = computed(() => (timeUp.value ? "Time's Up!" : "Challenge Complete!"));

const togglePause = () => {
  if (isRunning.value) {
    store.pauseQuest();
  } else {
    store.resumeQuest();
  }
};

const completeChallenge = () => {
  store.completeQuest().then(() => {
    router.push("/success");
  });
};

const goHome = () => {
  router.push("/");
};
</script>

<style scoped>
.timer-page {
  position: relative;
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding-bottom: 24px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.2), transparent);
}

.timer-page::before {
  content: "";
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(to right, rgba(16, 34, 22, 0.06) 1px, transparent 1px),
    linear-gradient(to bottom, rgba(16, 34, 22, 0.06) 1px, transparent 1px);
  background-size: 26px 26px;
  opacity: 0.4;
  z-index: -1;
}

.timer-header {
  display: grid;
  grid-template-columns: 50px 1fr 50px;
  align-items: center;
  gap: 12px;
}

.quest-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: 999px;
  border: 2px solid rgba(16, 34, 22, 0.15);
  background: var(--color-surface);
  font-weight: 800;
}

.timer-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 30px;
}

.timer-values {
  text-align: center;
}

.timer-time {
  font-size: 48px;
  font-weight: 900;
  letter-spacing: -0.04em;
}

.timer-label {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.2em;
  text-transform: uppercase;
  color: var(--color-primary-dark);
}

.encouragement {
  width: 100%;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 14px;
}

.bubble {
  flex: 1;
  padding: 16px;
  background: var(--color-surface);
  border-radius: 18px 18px 4px 18px;
  border: 2px solid rgba(16, 34, 22, 0.12);
  box-shadow: 4px 4px 0 rgba(16, 34, 22, 0.4);
  animation: float 2s ease-in-out infinite;
}

.bubble p {
  margin: 0;
  font-weight: 700;
}

.mascot {
  width: 78px;
  height: 78px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: radial-gradient(circle at top, #bfe9ff, #b8ffd7);
  font-size: 32px;
  border: 3px solid var(--color-ink);
  position: relative;
}

.mascot-badge {
  position: absolute;
  right: -4px;
  bottom: -4px;
  background: var(--color-primary);
  border-radius: 50%;
  padding: 4px;
  border: 2px solid var(--color-ink);
  font-size: 12px;
}

.timer-footer {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.timeup-text {
  text-align: center;
  font-weight: 700;
  color: var(--color-muted);
}
</style>
