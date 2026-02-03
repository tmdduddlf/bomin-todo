import { defineStore } from "pinia";
import { computed, ref } from "vue";

export type QuestStatus = "done" | "current" | "locked";

export interface UserProfile {
  name: string;
  level: number;
  stars: number;
  gold: number;
}

export interface QuestPage {
  id: number;
  title: string;
  subtitle: string;
  status: QuestStatus;
  defaultDurationSec: number;
}

export interface ActiveQuest {
  pageId: number;
  totalSec: number;
  remainingSec: number;
  isRunning: boolean;
  startedAtEpochMs?: number;
}

export interface Badge {
  id: string;
  name: string;
  isNew: boolean;
}

interface PersistedState {
  user: UserProfile;
  questPages: QuestPage[];
  activeQuest: ActiveQuest | null;
  badges: Badge[];
  lastCompletion: CompletionRecord | null;
}

interface CompletionRecord {
  pageId: number;
  success: boolean;
  completedAtEpochMs: number;
}

const STORAGE_KEY = "bomin-quest-store-v1";

const defaultQuestPages: QuestPage[] = [
  {
    id: 12,
    title: "Page 12",
    subtitle: "Addition Forest",
    status: "done",
    defaultDurationSec: 900,
  },
  {
    id: 13,
    title: "Page 13",
    subtitle: "Subtraction Swamp",
    status: "done",
    defaultDurationSec: 900,
  },
  {
    id: 14,
    title: "Page 14",
    subtitle: "Multiplication Mountain",
    status: "current",
    defaultDurationSec: 900,
  },
  {
    id: 15,
    title: "Page 15",
    subtitle: "Division Desert",
    status: "locked",
    defaultDurationSec: 900,
  },
  {
    id: 16,
    title: "Page 16",
    subtitle: "Fraction Falls",
    status: "locked",
    defaultDurationSec: 900,
  },
];

const isQuestStatus = (value: unknown): value is QuestStatus =>
  value === "done" || value === "current" || value === "locked";

const sanitizeQuestPages = (pages: QuestPage[]) => {
  const sanitized = pages
    .filter((page) => Number.isFinite(page.id))
    .map((page) => ({
      ...page,
      status: isQuestStatus(page.status) ? page.status : "locked",
      defaultDurationSec: Math.max(30, Math.floor(page.defaultDurationSec)),
    }));

  if (!sanitized.some((page) => page.status === "current")) {
    const first = sanitized.find((page) => page.status === "locked");
    if (first) {
      first.status = "current";
    }
  }

  return sanitized;
};

const computeRemaining = (quest: ActiveQuest, nowMs: number) => {
  if (!quest.startedAtEpochMs) return quest.remainingSec;
  const elapsedSec = Math.floor((nowMs - quest.startedAtEpochMs) / 1000);
  return Math.max(0, quest.totalSec - elapsedSec);
};

export const useQuestStore = defineStore("quest", () => {
  const user = ref<UserProfile>({
    name: "Bomin",
    level: 4,
    stars: 12,
    gold: 0,
  });

  const questPages = ref<QuestPage[]>([...defaultQuestPages]);
  const activeQuest = ref<ActiveQuest | null>(null);
  const badges = ref<Badge[]>([]);
  const lastCompletion = ref<CompletionRecord | null>(null);

  let tickTimer: number | null = null;

  const currentPage = computed(() =>
    questPages.value.find((page) => page.status === "current")
  );

  const persistState = () => {
    if (typeof window === "undefined") return;
    const payload: PersistedState = {
      user: user.value,
      questPages: questPages.value,
      activeQuest: activeQuest.value,
      badges: badges.value,
      lastCompletion: lastCompletion.value,
    };
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(payload));
  };

  const loadState = () => {
    if (typeof window === "undefined") return;
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return;
    try {
      const parsed = JSON.parse(raw) as Partial<PersistedState>;
      if (parsed.user) {
        user.value = { ...user.value, ...parsed.user };
      }
      if (Array.isArray(parsed.questPages)) {
        questPages.value = sanitizeQuestPages(parsed.questPages as QuestPage[]);
      }
      if (parsed.activeQuest) {
        activeQuest.value = {
          ...parsed.activeQuest,
          remainingSec: Math.max(0, parsed.activeQuest.remainingSec),
        };
      }
      if (Array.isArray(parsed.badges)) {
        badges.value = parsed.badges as Badge[];
      }
      if (parsed.lastCompletion) {
        lastCompletion.value = parsed.lastCompletion as CompletionRecord;
      }
    } catch (error) {
      console.warn("Failed to parse quest state", error);
    }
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

  const initialize = () => {
    loadState();
    if (activeQuest.value?.isRunning) {
      const remaining = computeRemaining(activeQuest.value, Date.now());
      activeQuest.value.remainingSec = remaining;
      if (remaining === 0) {
        activeQuest.value.isRunning = false;
        activeQuest.value.startedAtEpochMs = undefined;
      } else {
        ensureTicking();
      }
    }
  };

  const startQuest = (pageId: number, durationSec?: number) => {
    const page = questPages.value.find((item) => item.id === pageId);
    if (!page) return;
    const total = durationSec ?? page.defaultDurationSec;
    activeQuest.value = {
      pageId,
      totalSec: total,
      remainingSec: total,
      isRunning: true,
      startedAtEpochMs: Date.now(),
    };
    lastCompletion.value = null;
    ensureTicking();
    persistState();
  };

  const pauseQuest = () => {
    if (!activeQuest.value || !activeQuest.value.isRunning) return;
    const remaining = computeRemaining(activeQuest.value, Date.now());
    activeQuest.value.remainingSec = remaining;
    activeQuest.value.isRunning = false;
    activeQuest.value.startedAtEpochMs = undefined;
    clearTickTimer();
    persistState();
  };

  const resumeQuest = () => {
    if (!activeQuest.value || activeQuest.value.isRunning) return;
    const elapsedSec = activeQuest.value.totalSec - activeQuest.value.remainingSec;
    activeQuest.value.startedAtEpochMs = Date.now() - elapsedSec * 1000;
    activeQuest.value.isRunning = true;
    ensureTicking();
    persistState();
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
    persistState();
  };

  const completeQuest = ({ success }: { success: boolean }) => {
    if (!activeQuest.value) return;
    activeQuest.value.isRunning = false;
    activeQuest.value.startedAtEpochMs = undefined;
    clearTickTimer();

    lastCompletion.value = {
      pageId: activeQuest.value.pageId,
      success,
      completedAtEpochMs: Date.now(),
    };

    if (success) {
      user.value.gold += 50;
      user.value.stars += 1;
      const existing = badges.value.find((badge) => badge.id === "speed-math");
      if (!existing) {
        badges.value.push({ id: "speed-math", name: "Speed Math", isNew: true });
      } else {
        existing.isNew = true;
      }
    }
    persistState();
  };

  const goNextPage = () => {
    const currentIndex = questPages.value.findIndex(
      (page) => page.status === "current"
    );
    if (currentIndex === -1) return;
    questPages.value[currentIndex].status = "done";
    if (questPages.value[currentIndex + 1]) {
      questPages.value[currentIndex + 1].status = "current";
    }
    activeQuest.value = null;
    persistState();
  };

  const markBadgeSeen = () => {
    badges.value = badges.value.map((badge) => ({ ...badge, isNew: false }));
    persistState();
  };

  return {
    user,
    questPages,
    activeQuest,
    badges,
    lastCompletion,
    currentPage,
    initialize,
    startQuest,
    pauseQuest,
    resumeQuest,
    tick,
    completeQuest,
    goNextPage,
    markBadgeSeen,
  };
});
