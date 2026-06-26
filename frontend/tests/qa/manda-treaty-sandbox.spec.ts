import { expect, test } from "@playwright/test";

test("manda treaty sandbox confirm and cancel flow", async function ({ page }) {
  await page.goto("/sandbox/manda-treaty");

  await expect(page.getByRole("heading", { name: "운명공동체 특약 변경" })).toBeVisible();
  await expect(page.getByText("상해입원")).toBeVisible();
  await expect(page.getByText("프론트 하드코딩 샌드박스 데이터를 불러왔습니다.")).toBeVisible();
  await expect(page.getByRole("heading", { name: "화면 이벤트 흐름" })).toBeVisible();

  await page.getByRole("button", { name: "시나리오 실행" }).click();
  await expect(page.getByRole("dialog")).toContainText("운명공동체 2 상해수술");
  await page.getByRole("button", { name: "확인" }).click();

  await expect(page.getByRole("dialog")).toContainText("운명공동체 63 암수술");
  await page.getByRole("button", { name: "취소" }).click();

  await expect(page.getByText("특약 62 변경을 취소해서 선택 전 상태로 복귀했습니다.")).toBeVisible();
  await expect(page.locator("tbody").first().getByText("상해입원")).toBeVisible();
});
