import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const managerPath = path.resolve(
  __dirname,
  "..",
  "src",
  "components",
  "sentences",
  "SentencePracticeManagerView.vue"
);
const listPath = path.resolve(
  __dirname,
  "..",
  "src",
  "components",
  "sentences",
  "SentencePhraseListView.vue"
);

const expectedListRouteLabel = "문구 목록";
const expectedListHeader = "Sentence List";
const expectedListEmpty = "등록된 문구가 없습니다.";

const runTests = () => {
  const manager = fs.readFileSync(managerPath, "utf-8");
  const list = fs.readFileSync(listPath, "utf-8");

  assert.ok(
    manager.includes(expectedListRouteLabel),
    `Expected list navigation label in manager view: ${expectedListRouteLabel}`
  );
  assert.ok(
    list.includes(expectedListHeader),
    `Expected list header label: ${expectedListHeader}`
  );
  assert.ok(
    list.includes(expectedListEmpty),
    `Expected empty state text: ${expectedListEmpty}`
  );
};

try {
  runTests();
  console.log("phraseListView tests passed");
} catch (error) {
  console.error("phraseListView tests failed");
  console.error(error);
  process.exit(1);
}
