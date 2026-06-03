import { expect, test } from "@playwright/test";

test("select page parent-owned cascading flow", async ({ page }) => {
  await page.goto("/select-page?src=dashboard");

  await expect(page.getByRole("heading", { name: "셀렉트 박스 패턴 샘플" })).toBeVisible();
  await expect(page.getByText("src dashboard")).toBeVisible();

  const planType = page.locator('[data-box-id="planType"]');
  const payMethod = page.locator('[data-box-id="payMethod"]');
  const napTerm = page.locator('[data-box-id="napTerm"]');
  const joinAmount = page.locator('[data-box-id="joinAmount"]');
  const riderYn = page.locator('[data-box-id="riderYn"]');

  await expect(planType).toHaveValue("STANDARD");
  await expect(payMethod).toHaveValue("MONTHLY");
  await expect(napTerm).toHaveValue("20");
  await expect(joinAmount).toHaveValue("20000000");
  await expect(riderYn).toHaveValue("Y");

  await planType.selectOption("PREMIUM");
  await expect(riderYn).toHaveValue("N");
  await expect(riderYn.locator("option")).toHaveCount(1);
  await expect(napTerm.locator("option")).toHaveCount(2);
  await expect(joinAmount.locator("option")).toHaveCount(3);

  await planType.selectOption("STANDARD");
  await riderYn.selectOption("N");
  await payMethod.selectOption("YEARLY");
  await expect(napTerm).toHaveValue("20");
  await expect(napTerm.locator("option")).toHaveCount(1);

  page.on("dialog", async (dialog) => {
    await expect(dialog.message()).toBe("가입금액은 최대 3,000만원까지 선택할 수 있습니다.");
    await dialog.accept();
  });

  await joinAmount.selectOption("40000000");
  await expect(joinAmount).toHaveValue("20000000");
  await expect(page.getByText("가입 금액 변경이 취소되어 이전 상태로 복원되었습니다.")).toBeVisible();
});
