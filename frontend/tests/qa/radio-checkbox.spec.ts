import { test, expect } from "@playwright/test";

test.describe("Radio and Checkbox Pages", () => {
  test("radio page should load successfully", async ({ page }) => {
    await page.goto("/radio-page");
    
    // 페이지 제목 확인
    await expect(page.getByRole("heading", { name: /라디오 버튼 패턴 샘플/i })).toBeVisible();
    
    // 라디오 버튼 컴포넌트들이 렌더링되었는지 확인
    const radioBoxes = page.locator(".radio-box");
    await expect(radioBoxes).toHaveCount(3); // 성별, 연령대, 선호 연락처
    
    // 첫 번째 라디오 박스 확인 (성별)
    const firstBox = radioBoxes.first();
    await expect(firstBox.getByText("성별")).toBeVisible();
    await expect(firstBox.getByText("남성")).toBeVisible();
    await expect(firstBox.getByText("여성")).toBeVisible();
    
    console.log("✅ Radio page loaded successfully");
  });

  test("checkbox page should load successfully", async ({ page }) => {
    await page.goto("/checkbox-page");
    
    // 페이지 제목 확인
    await expect(page.getByRole("heading", { name: /체크박스 패턴 샘플/i })).toBeVisible();
    
    // 체크박스 컴포넌트들이 렌더링되었는지 확인
    const checkBoxes = page.locator(".check-box");
    await expect(checkBoxes).toHaveCount(3); // 관심사, 알림 유형, 선호 요일
    
    // 첫 번째 체크박스 확인 (관심사)
    const firstBox = checkBoxes.first();
    await expect(firstBox.getByText("관심사")).toBeVisible();
    await expect(firstBox.getByText("기술")).toBeVisible();
    await expect(firstBox.getByText("디자인")).toBeVisible();
    
    console.log("✅ Checkbox page loaded successfully");
  });

  test("radio button selection should work", async ({ page }) => {
    await page.goto("/radio-page");
    
    // 첫 번째 라디오 그룹에서 "여성" 선택
    const femaleOption = page.locator('.radio-box').first().getByLabel("여성");
    await femaleOption.click();
    
    // 선택 상태 확인 (is-selected 클래스)
    const selectedItem = page.locator('.radio-item.is-selected').first();
    await expect(selectedItem).toContainText("여성");
    
    console.log("✅ Radio button selection works");
  });

  test("checkbox selection should work", async ({ page }) => {
    await page.goto("/checkbox-page");
    
    // 첫 번째 체크박스 그룹에서 "디자인" 체크
    const designOption = page.locator('.check-box').first().getByText("디자인");
    await designOption.click();
    
    // 체크된 상태 확인 (is-checked 클래스)
    const checkedItem = page.locator('.check-item.is-checked');
    await expect(checkedItem.first()).toContainText("디자인");
    
    console.log("✅ Checkbox selection works");
  });

  test("dashboard should have links to radio and checkbox pages", async ({ page }) => {
    await page.goto("/");
    
    // 대시보드에서 라디오/체크박스 링크 확인
    const radioLink = page.getByRole("button", { name: /라디오 버튼 샘플/i });
    const checkboxLink = page.getByRole("button", { name: /체크박스 샘플/i });
    
    await expect(radioLink).toBeVisible();
    await expect(checkboxLink).toBeVisible();
    
    // 라디오 페이지로 이동 테스트
    await radioLink.click();
    await expect(page).toHaveURL(/.*\/radio-page/);
    
    // 다시 대시보드로 돌아가서 체크박스 페이지 테스트
    await page.goto("/");
    await checkboxLink.click();
    await expect(page).toHaveURL(/.*\/checkbox-page/);
    
    console.log("✅ Dashboard links work correctly");
  });
});
