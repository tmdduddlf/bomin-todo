import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const entryPath = path.resolve(__dirname, "..", "src", "components", "EntryPage.vue");
const appPath = path.resolve(__dirname, "..", "src", "App.vue");
const uploadViewPath = path.resolve(
  __dirname,
  "..",
  "src",
  "components",
  "uploads",
  "TempImageUploadView.vue"
);

const expectedLabel = "이미지 업로드";
const expectedRoute = "/uploads/temp-images";

const runTests = () => {
  const entryContent = fs.readFileSync(entryPath, "utf-8");
  const appContent = fs.readFileSync(appPath, "utf-8");
  assert.ok(
    entryContent.includes(expectedLabel),
    `Expected entry page to include label: ${expectedLabel}`
  );
  assert.ok(
    appContent.includes(expectedRoute),
    `Expected app routes to include: ${expectedRoute}`
  );
  assert.ok(
    fs.existsSync(uploadViewPath),
    `Expected upload view component to exist: ${uploadViewPath}`
  );
};

try {
  runTests();
  console.log("tempImageUploadEntry tests passed");
} catch (error) {
  console.error("tempImageUploadEntry tests failed");
  console.error(error);
  process.exit(1);
}
