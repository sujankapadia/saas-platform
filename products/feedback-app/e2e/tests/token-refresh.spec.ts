import { test, expect } from "../fixtures/auth";
import { LOCAL_STORAGE_KEYS } from "../utils/constants";
import { FeedbackListPage } from "../pages/feedback-list.page";

test.describe("Token refresh", () => {
  test("corrupt access token auto-refreshes and page loads", async ({
    tenantAPage: page,
  }) => {
    // Corrupt only the access token; refresh token remains valid
    await page.goto("/login"); // Need a page loaded to access localStorage
    await page.evaluate((tokenKey) => {
      localStorage.setItem(tokenKey, "corrupted-access-token");
    }, LOCAL_STORAGE_KEYS.token);

    await page.goto("/");
    const feedbackList = new FeedbackListPage(page);
    await expect(feedbackList.heading).toBeVisible();
  });

  test("corrupt both tokens shows session expired error", async ({
    tenantAPage: page,
  }) => {
    await page.goto("/login");
    await page.evaluate(
      (keys) => {
        localStorage.setItem(keys.token, "corrupted-access-token");
        localStorage.setItem(keys.refreshToken, "corrupted-refresh-token");
      },
      LOCAL_STORAGE_KEYS,
    );

    await page.goto("/");
    // apiClient throws "Session expired", but React Query retries after tokens
    // are cleared, producing "Request failed: 403" on the second attempt
    await expect(page.getByRole("alert")).toBeVisible();
  });

  test("no tokens redirects to login", async ({
    unauthenticatedPage: page,
  }) => {
    await page.goto("/");
    await expect(page).toHaveURL(/\/login/);
  });
});
