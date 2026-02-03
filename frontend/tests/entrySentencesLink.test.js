import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const entryPath = path.resolve(__dirname, "..", "src", "components", "EntryPage.vue");

const expectedLabel = "문장 실천 관리";

const runTests = () => {
  const content = fs.readFileSync(entryPath, "utf-8");
  assert.ok(
    content.includes(expectedLabel),
    `Expected entry page to include label: ${expectedLabel}`
  );
};

try {
  runTests();
  console.log("entrySentencesLink tests passed");
} catch (error) {
  console.error("entrySentencesLink tests failed");
  console.error(error);
  process.exit(1);
}
