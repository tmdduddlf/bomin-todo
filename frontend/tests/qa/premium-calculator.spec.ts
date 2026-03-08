import { expect, test } from "@playwright/test";

test("premium calculator landing and recalculation flow", async ({ page }) => {
  await page.goto("/premium-calculator");

  await expect(page.getByRole("heading", { name: "보험료 계산기" })).toBeVisible();
  await expect(page.getByText("추천설계 3팩")).toBeVisible();
  await expect(page.getByRole("heading", { name: "보험료 계산 결과" })).toBeVisible();

  await page.getByRole("button", { name: /스탠다드팩/ }).click();
  await expect(page.locator(".pack-button.selected")).toContainText("스탠다드팩");

  const firstAmountButton = page.locator(".amount-button").first();
  await firstAmountButton.click();
  await expect(page.getByText("가입금액 선택")).toBeVisible();

  await page.getByRole("button", { name: "1500 만원" }).click();
  await expect(page.getByText("가입금액 선택")).toHaveCount(0);
  await expect(page.locator(".amount-button").first()).toContainText("1500 만원");
  await expect(page.getByRole("heading", { name: "보험료 계산 결과" })).toBeVisible();

  const summaryText = await page.locator(".summary-item").first().textContent();
  const summaryNumber = Number((summaryText || "").replace(/[^\d]/g, ""));
  expect(summaryNumber).toBeGreaterThan(0);
});
