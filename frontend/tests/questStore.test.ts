import assert from "node:assert/strict";
import { createPinia, setActivePinia } from "pinia";
import { useQuestStore } from "../src/stores/quest";

const runTests = async () => {
  const originalNow = Date.now;
  const originalFetch = globalThis.fetch;
  let now = 1_700_000_000_000;
  Date.now = () => now;

  let tasks = [
    {
      id: 1,
      title: "연산 20문제",
      category: "연산",
      timeLimitSec: 300,
      completed: false,
      completedAt: null,
    },
    {
      id: 2,
      title: "연산 복습 1",
      category: "연산",
      timeLimitSec: 300,
      completed: true,
      completedAt: "2026-01-01T10:00:00.000Z",
    },
    {
      id: 3,
      title: "연산 복습 2",
      category: "연산",
      timeLimitSec: 300,
      completed: true,
      completedAt: "2026-01-01T10:00:00.000Z",
    },
    {
      id: 4,
      title: "연산 복습 3",
      category: "연산",
      timeLimitSec: 300,
      completed: true,
      completedAt: "2026-01-01T10:00:00.000Z",
    },
    {
      id: 5,
      title: "연산 복습 4",
      category: "연산",
      timeLimitSec: 300,
      completed: true,
      completedAt: "2026-01-01T10:00:00.000Z",
    },
  ];

  // @ts-expect-error - fetch mock for tests
  globalThis.fetch = async (input: RequestInfo, init?: RequestInit) => {
    const url = String(input);
    const method = init?.method ?? "GET";
    if (url.endsWith("/api/quests") && method === "GET") {
      const completedCount = tasks.filter((task) => task.completed).length;
      const stars = completedCount % 5;
      const level = Math.floor(completedCount / 5);
      return {
        ok: true,
        status: 200,
        json: async () => ({ summary: { stars, level }, tasks }),
      } as Response;
    }
    if (url.endsWith("/api/quests") && method === "POST") {
      const body = init?.body ? JSON.parse(String(init.body)) : {};
      const nextId = tasks.length + 1;
      tasks = [
        {
          id: nextId,
          title: body.title ?? "새 숙제",
          category: body.category ?? "생각수학",
          timeLimitSec: body.timeLimitSec ?? 60,
          completed: false,
          completedAt: null,
        },
        ...tasks,
      ];
      return { ok: true, status: 200, json: async () => tasks[0] } as Response;
    }
    if (url.includes("/api/quests/") && method === "PUT") {
      const id = Number(url.split("/api/quests/")[1]);
      const body = init?.body ? JSON.parse(String(init.body)) : {};
      tasks = tasks.map((task) =>
        task.id === id
          ? {
              ...task,
              ...body,
              completed: body.completed ?? task.completed,
              completedAt: body.completed ? new Date(now).toISOString() : task.completedAt,
            }
          : task
      );
      const updated = tasks.find((task) => task.id === id);
      return { ok: true, status: 200, json: async () => updated } as Response;
    }
    if (url.includes("/api/quests/") && method === "DELETE") {
      const id = Number(url.split("/api/quests/")[1]);
      tasks = tasks.filter((task) => task.id !== id);
      return { ok: true, status: 204 } as Response;
    }
    return { ok: false, status: 404 } as Response;
  };

  setActivePinia(createPinia());
  const store = useQuestStore();
  await store.loadTasks();

  assert.equal(store.summary.stars, 4);
  assert.equal(store.summary.level, 0);
  assert.equal(store.tasks.length, 5);

  const task = store.tasks[0];
  store.startQuest(task);
  assert.equal(store.activeQuest?.remainingSec, task.timeLimitSec);
  assert.equal(store.activeQuest?.isRunning, true);

  now += 5_000;
  store.tick();
  assert.equal(store.activeQuest?.remainingSec, 295);

  store.pauseQuest();
  assert.equal(store.activeQuest?.isRunning, false);

  now += 5_000;
  store.tick();
  assert.equal(store.activeQuest?.remainingSec, 295);

  store.resumeQuest();
  assert.equal(store.activeQuest?.isRunning, true);

  now += 6_000;
  store.tick();
  assert.equal(store.activeQuest?.remainingSec, 294);

  await store.completeQuest();
  assert.equal(store.activeQuest, null);
  assert.equal(store.summary.stars, 0);
  assert.equal(store.summary.level, 1);
  assert.equal(store.levelUpFxToken, 1);
  assert.equal(store.hasPendingLevelUpEffect, true);

  store.consumeLevelUpEffect();
  assert.equal(store.hasPendingLevelUpEffect, false);

  Date.now = originalNow;
  globalThis.fetch = originalFetch;
};

runTests()
  .then(() => {
    console.log("questStore tests passed");
  })
  .catch((error) => {
    console.error("questStore tests failed");
    console.error(error);
    process.exit(1);
  });
