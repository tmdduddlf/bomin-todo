import { expect, test } from "@playwright/test";

test("premium ccsf packages flow", async ({ page }) => {
  await page.goto("/premium-calculator-packages");

  await expect(page.getByRole("heading", { name: "보험료 계산 결과" })).toBeVisible();
  await expect(page.getByRole("button", { name: "추천 패키지탭" })).toBeVisible();
  await expect(page.getByRole("button", { name: "셀프 패키지탭" })).toBeVisible();

  await page.getByRole("button", { name: /표준 균형형/ }).click();
  await expect(page.locator(".cc-card.is-selected")).toContainText("표준 균형형");
  await expect(page.locator("select.treaty-select").first()).toHaveValue("1000");

  const firstSelect = page.locator("select.treaty-select").first();
  await firstSelect.selectOption("500");
  await expect(firstSelect).toHaveValue("500");

  await expect(page.locator(".package-tab.is-active")).toContainText("셀프 패키지탭");
  await expect(page.locator(".cc-card")).toHaveCount(0);

  await page.getByRole("button", { name: "추천 패키지탭" }).click();
  await expect(page.locator(".package-tab.is-active")).toContainText("추천 패키지탭");
  await expect(page.locator(".cc-card.is-selected")).toContainText("표준 균형형");
  await expect(page.locator("select.treaty-select").first()).toHaveValue("1000");

  await page.getByRole("button", { name: "셀프 패키지탭" }).click();
  await expect(page.locator(".package-tab.is-active")).toContainText("셀프 패키지탭");
  await expect(page.locator("select.treaty-select").first()).toHaveValue("500");

  const premiumText = await page.locator(".premium-hero-amount").textContent();
  const premiumNumber = Number((premiumText || "").replace(/[^\d]/g, ""));
  expect(premiumNumber).toBeGreaterThan(0);
});
