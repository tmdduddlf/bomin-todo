import { defineStore } from "pinia";
import { computed, ref } from "vue";
import { API_BASE } from "../api";

export interface QuestTask {
  id: number;
  title: string;
  category: string;
  timeLimitSec: number;
  completed: boolean;
  completedAt?: string | null;
  createdAt?: string;
  updatedAt?: string;
}

export interface QuestSummary {
  stars: number;
  level: number;
}

export interface ActiveQuest {
  taskId: number;
  totalSec: number;
  remainingSec: number;
  isRunning: boolean;
  startedAtEpochMs?: number;
}

const buildApiUrl = (path: string) => {
  if (!API_BASE) return path;
  return `${API_BASE}${path}`;
};

const computeRemaining = (quest: ActiveQuest, nowMs: number) => {
  if (!quest.startedAtEpochMs) return quest.remainingSec;
  const elapsedSec = Math.floor((nowMs - quest.startedAtEpochMs) / 1000);
  return Math.max(0, quest.totalSec - elapsedSec);
};

export const useQuestStore = defineStore("quest", () => {
  const tasks = ref<QuestTask[]>([]);
  const summary = ref<QuestSummary>({ stars: 0, level: 0 });
  const levelUpFxToken = ref(0);
  const levelUpFxLevel = ref<number | null>(null);
  const levelUpFxAt = ref(0);
  const levelUpFxConsumedToken = ref(0);
  const activeQuest = ref<ActiveQuest | null>(null);
  const activeTaskId = ref<number | null>(null);
  const loading = ref(false);
  const error = ref("");
  const hasLoadedSummary = ref(false);
  let tickTimer: number | null = null;

  const activeTask = computed(
    () => tasks.value.find((task) => task.id === activeTaskId.value) ?? null
  );
  const hasPendingLevelUpEffect = computed(
    () => levelUpFxToken.value > levelUpFxConsumedToken.value
  );

  const loadTasks = async () => {
    loading.value = true;
    error.value = "";
    try {
      const res = await fetch(buildApiUrl("/api/quests"), {
        headers: { Accept: "application/json" },
        credentials: "include",
      });
      if (res.status === 401) {
        throw new Error("unauthorized");
      }
      if (!res.ok) {
        throw new Error("failed_to_load");
      }
      const data = (await res.json()) as { summary: QuestSummary; tasks: QuestTask[] };
      const previousLevel = summary.value.level;
      summary.value = data.summary ?? { stars: 0, level: 0 };
      if (hasLoadedSummary.value && summary.value.level > previousLevel) {
        triggerLevelUpEffect(summary.value.level);
      }
      hasLoadedSummary.value = true;
      tasks.value = data.tasks ?? [];
      if (activeTaskId.value && !tasks.value.some((task) => task.id === activeTaskId.value)) {
        activeTaskId.value = null;
        activeQuest.value = null;
        clearTickTimer();
      }
    } catch (err) {
      error.value = err instanceof Error ? err.message : "failed";
      throw err;
    } finally {
      loading.value = false;
    }
  };

  const createTask = async (payload: {
    title: string;
    category: string;
    timeLimitSec: number;
  }) => {
    const res = await fetch(buildApiUrl("/api/quests"), {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      credentials: "include",
      body: JSON.stringify(payload),
    });
    if (!res.ok) {
      throw new Error("failed_to_create");
    }
    await loadTasks();
  };

  const updateTask = async (
    id: number,
    payload: Partial<{ title: string; category: string; timeLimitSec: number; completed: boolean }>
  ) => {
    const res = await fetch(buildApiUrl(`/api/quests/${id}`), {
      method: "PUT",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      credentials: "include",
      body: JSON.stringify(payload),
    });
    if (!res.ok) {
      throw new Error("failed_to_update");
    }
    await loadTasks();
  };

  const deleteTask = async (id: number) => {
    const res = await fetch(buildApiUrl(`/api/quests/${id}`), {
      method: "DELETE",
      headers: { Accept: "application/json" },
      credentials: "include",
    });
    if (!res.ok && res.status !== 404) {
      throw new Error("failed_to_delete");
    }
    await loadTasks();
  };

  const clearTickTimer = () => {
    if (typeof window === "undefined") {
      tickTimer = null;
      return;
    }
    if (tickTimer !== null) {
      window.clearInterval(tickTimer);
      tickTimer = null;
    }
  };

  const ensureTicking = () => {
    if (typeof window === "undefined") return;
    if (tickTimer !== null) return;
    tickTimer = window.setInterval(() => {
      tick();
    }, 1000);
  };

  const startQuest = (task: QuestTask) => {
    activeTaskId.value = task.id;
    activeQuest.value = {
      taskId: task.id,
      totalSec: task.timeLimitSec,
      remainingSec: task.timeLimitSec,
      isRunning: true,
      startedAtEpochMs: Date.now(),
    };
    ensureTicking();
  };

  const pauseQuest = () => {
    if (!activeQuest.value) return;
    activeQuest.value.remainingSec = computeRemaining(activeQuest.value, Date.now());
    activeQuest.value.isRunning = false;
    activeQuest.value.startedAtEpochMs = undefined;
    clearTickTimer();
  };

  const resumeQuest = () => {
    if (!activeQuest.value) return;
    activeQuest.value.isRunning = true;
    activeQuest.value.startedAtEpochMs = Date.now();
    ensureTicking();
  };

  const tick = () => {
    if (!activeQuest.value || !activeQuest.value.isRunning) return;
    const remaining = computeRemaining(activeQuest.value, Date.now());
    activeQuest.value.remainingSec = remaining;
    if (remaining === 0) {
      activeQuest.value.isRunning = false;
      activeQuest.value.startedAtEpochMs = undefined;
      clearTickTimer();
    }
  };

  const completeQuest = async () => {
    if (!activeTask.value) return;
    await updateTask(activeTask.value.id, { completed: true });
    activeQuest.value = null;
    activeTaskId.value = null;
    clearTickTimer();
  };

  const triggerLevelUpEffect = (level = summary.value.level) => {
    levelUpFxToken.value += 1;
    levelUpFxLevel.value = level;
    levelUpFxAt.value = Date.now();
  };

  const consumeLevelUpEffect = () => {
    levelUpFxConsumedToken.value = levelUpFxToken.value;
  };

  return {
    tasks,
    summary,
    levelUpFxToken,
    levelUpFxLevel,
    levelUpFxAt,
    hasPendingLevelUpEffect,
    activeQuest,
    activeTask,
    loading,
    error,
    loadTasks,
    createTask,
    updateTask,
    deleteTask,
    startQuest,
    pauseQuest,
    resumeQuest,
    tick,
    completeQuest,
    triggerLevelUpEffect,
    consumeLevelUpEffect,
  };
});
