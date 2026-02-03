import assert from "node:assert/strict";
import { createPinia, setActivePinia } from "pinia";
import { useQuestStore } from "../src/stores/quest";

const makeLocalStorage = () => {
  const data = new Map<string, string>();
  return {
    getItem: (key: string) => data.get(key) ?? null,
    setItem: (key: string, value: string) => {
      data.set(key, value);
    },
    removeItem: (key: string) => {
      data.delete(key);
    },
    clear: () => {
      data.clear();
    },
  };
};

const runTests = () => {
  const originalNow = Date.now;
  let now = 1_700_000_000_000;
  Date.now = () => now;

  // @ts-expect-error - localStorage mock for tests
  globalThis.localStorage = makeLocalStorage();

  setActivePinia(createPinia());
  const store = useQuestStore();
  store.initialize();

  const currentPage = store.questPages.find((page) => page.status === "current");
  assert.ok(currentPage, "current page should exist");

  store.startQuest(currentPage.id, 10);
  assert.equal(store.activeQuest?.remainingSec, 10);
  assert.equal(store.activeQuest?.isRunning, true);

  now += 5_000;
  store.tick();
  assert.equal(store.activeQuest?.remainingSec, 5);

  store.pauseQuest();
  assert.equal(store.activeQuest?.isRunning, false);

  now += 5_000;
  store.tick();
  assert.equal(store.activeQuest?.remainingSec, 5);

  store.resumeQuest();
  assert.equal(store.activeQuest?.isRunning, true);

  now += 6_000;
  store.tick();
  assert.equal(store.activeQuest?.remainingSec, 0);

  store.completeQuest({ success: true });
  assert.equal(store.user.gold, 50);
  assert.equal(store.user.stars, 13);
  assert.ok(store.badges.some((badge) => badge.name === "Speed Math"));

  store.goNextPage();
  const newCurrent = store.questPages.find((page) => page.status === "current");
  assert.ok(newCurrent, "next current page should exist");
  assert.notEqual(newCurrent?.id, currentPage.id);

  Date.now = originalNow;
};

try {
  runTests();
  console.log("questStore tests passed");
} catch (error) {
  console.error("questStore tests failed");
  console.error(error);
  process.exit(1);
}
