import { expect, test } from "@playwright/test";

function uniqueUserName(): string {
  return "qa-user-" + Date.now();
}

test("login to dashboard and exercise task flow", async ({ page }) => {
  const userName = uniqueUserName();

  await page.goto("/login");
  await expect(page.getByRole("heading", { name: "로그인" })).toBeVisible();

  await page.getByLabel("아이디").fill(userName);
  await page.getByLabel("비밀번호").fill("qa-pass-1");
  await page.getByRole("button", { name: "로그인 / 가입" }).click();

  await expect(page).toHaveURL(/\/$/);
  await expect(page.getByRole("heading", { name: "오늘의 숙제 등록" })).toBeVisible();

  const taskTitle = "QA 숙제 " + Date.now();
  await page.getByLabel("숙제 이름").fill(taskTitle);
  await page.getByRole("button", { name: "숙제 추가" }).click();

  const taskCard = page.locator(".task-card").filter({ hasText: taskTitle }).first();
  await expect(taskCard).toBeVisible();

  await taskCard.getByRole("button", { name: "완료 처리" }).click();
  await expect(taskCard.getByText("DONE")).toBeVisible();

  await taskCard.getByRole("button", { name: "완료 취소" }).click();
  await expect(taskCard.getByText("DONE")).toHaveCount(0);

  await taskCard.getByRole("button", { name: "삭제" }).click();
  await expect(taskCard).toHaveCount(0);

  await page.getByRole("button", { name: "보험료 계산기" }).click();
  await expect(page).toHaveURL(/\/premium-calculator-packages$/);
  await expect(page.getByRole("heading", { name: "보험료 계산 결과" })).toBeVisible();
});
