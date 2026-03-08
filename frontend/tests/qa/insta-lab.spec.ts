import { expect, test } from "@playwright/test";

test("insta lab shared board flow", async ({ page }) => {
  await page.goto("/insta-lab");

  await expect(page.getByText("Instagram Front Lab")).toBeVisible();
  await page.getByRole("button", { name: "도구함" }).click();
  await expect(page.getByText("tools.selectTab() 같은 방식으로 어디서든 바로 호출합니다.")).toBeVisible();

  await page.getByRole("button", { name: "새 글" }).click();
  await page.getByPlaceholder("오늘 연구한 프론트 패턴을 짧게 적어보세요.").fill("스토어 한 판으로 자식뷰를 빠르게 묶는다.");
  await page.getByRole("button", { name: "게시" }).click();
  await expect(page.getByText("스토어 한 판으로 자식뷰를 빠르게 묶는다.")).toBeVisible();

  await page.locator(".feed-card").first().getByRole("button", { name: /좋아요-/ }).click();
  await page.getByRole("button", { name: "릴스" }).click();
  await expect(page.locator(".insta-nav-button.is-active")).toContainText("릴스");
});
