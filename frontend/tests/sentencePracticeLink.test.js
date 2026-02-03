import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const componentPath = path.resolve(
  __dirname,
  "..",
  "src",
  "components",
  "sentences",
  "SentencePracticeManagerView.vue"
);
const detailComponentPath = path.resolve(
  __dirname,
  "..",
  "src",
  "components",
  "sentences",
  "SentencePracticeDetailView.vue"
);

const forbiddenUrl = "http://100.77.57.7:5175";
const forbiddenLabel = "Patchbook";
const expectedCopyLabel = "복사";
const expectedCopySuccess = "복사 완료";
const expectedCopyFailure = "복사 실패";
const expectedToastClass = "app-toast-stack";
const expectedToggleClass = "sentence-item-toggle";
const expectedChevronClass = "sentence-item-chevron";
const expectedDetailPanelClass = "sentence-detail-card";
const expectedHeaderLabel = "Memory";
const expectedFileInput = "type=\"file\"";
const expectedFileAccept = "accept=\"image/*\"";
const expectedUploadLabel = "이미지 선택";
const expectedSearchPlaceholder = "문장 검색… (예: 감사)";
const expectedSearchClass = "sentence-search-input";
const removedHeaderLabel = "문장 실천 관리";
const removedHeaderDesc = "문장과 날짜별 실천 기록";

const runTests = () => {
  const content = fs.readFileSync(componentPath, "utf-8");
  const detailContent = fs.readFileSync(detailComponentPath, "utf-8");
  assert.ok(
    !content.includes(forbiddenUrl),
    `Expected link URL to be removed: ${forbiddenUrl}`
  );
  assert.ok(
    !content.includes(forbiddenLabel),
    `Expected Patchbook label to be removed: ${forbiddenLabel}`
  );
  assert.ok(
    content.includes(expectedCopyLabel),
    `Expected copy label to be present: ${expectedCopyLabel}`
  );
  assert.ok(
    content.includes(expectedCopySuccess),
    `Expected copy success toast text to be present: ${expectedCopySuccess}`
  );
  assert.ok(
    content.includes(expectedCopyFailure),
    `Expected copy failure toast text to be present: ${expectedCopyFailure}`
  );
  assert.ok(
    content.includes(expectedToastClass),
    `Expected toast container to be present: ${expectedToastClass}`
  );
  assert.ok(
    content.includes(expectedToggleClass),
    `Expected toggle class to be present: ${expectedToggleClass}`
  );
  assert.ok(
    content.includes(expectedChevronClass),
    `Expected chevron class to be present: ${expectedChevronClass}`
  );
  assert.ok(
    content.includes(expectedHeaderLabel),
    `Expected header label to be present: ${expectedHeaderLabel}`
  );
  assert.ok(
    content.includes(expectedSearchPlaceholder),
    `Expected search placeholder to be present: ${expectedSearchPlaceholder}`
  );
  assert.ok(
    content.includes(expectedSearchClass),
    `Expected search input class to be present: ${expectedSearchClass}`
  );
  assert.ok(
    !content.includes(removedHeaderLabel),
    `Expected header label to be removed: ${removedHeaderLabel}`
  );
  assert.ok(
    !content.includes(removedHeaderDesc),
    `Expected header description to be removed: ${removedHeaderDesc}`
  );
  assert.ok(
    detailContent.includes(expectedDetailPanelClass),
    `Expected detail panel class to be present: ${expectedDetailPanelClass}`
  );
  assert.ok(
    detailContent.includes(expectedFileInput),
    `Expected file input to be present: ${expectedFileInput}`
  );
  assert.ok(
    detailContent.includes(expectedFileAccept),
    `Expected file accept to be present: ${expectedFileAccept}`
  );
  assert.ok(
    detailContent.includes(expectedUploadLabel),
    `Expected upload label to be present: ${expectedUploadLabel}`
  );
};

try {
  runTests();
  console.log("sentencePracticeLink tests passed");
} catch (error) {
  console.error("sentencePracticeLink tests failed");
  console.error(error);
  process.exit(1);
}
