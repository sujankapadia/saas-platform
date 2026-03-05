import { test, expect } from "../fixtures/auth";
import { createFeedbackViaApi, loginViaApi } from "../utils/api";
import { TEST_USERS } from "../utils/constants";
import { FeedbackListPage } from "../pages/feedback-list.page";
import { AppLayoutPage } from "../pages/app-layout.page";

test.describe("Tenant isolation", () => {
  test.describe.configure({ mode: "serial" });

  const prefix = `iso-${Date.now()}`;
  const tenantATitle = `${prefix} Tenant A Feedback`;
  const tenantBTitle = `${prefix} Tenant B Feedback`;

  test("seed data via API for both tenants", async ({ request }) => {
    const authA = await loginViaApi(
      request,
      TEST_USERS.tenantA.email,
      TEST_USERS.tenantA.password,
    );
    await createFeedbackViaApi(request, authA.token, {
      title: tenantATitle,
      description: "From tenant A",
      category: "TenantA",
    });

    const authB = await loginViaApi(
      request,
      TEST_USERS.tenantB.email,
      TEST_USERS.tenantB.password,
    );
    await createFeedbackViaApi(request, authB.token, {
      title: tenantBTitle,
      description: "From tenant B",
      category: "TenantB",
    });
  });

  test("tenant A sees only their items", async ({ tenantAPage: page }) => {
    const feedbackList = new FeedbackListPage(page);
    await feedbackList.goto();

    await feedbackList.expectItemVisible(tenantATitle);
    await expect(page.getByText(tenantBTitle)).not.toBeVisible();
  });

  test("tenant B sees only their items", async ({ tenantBPage: page }) => {
    const feedbackList = new FeedbackListPage(page);
    await feedbackList.goto();

    await feedbackList.expectItemVisible(tenantBTitle);
    await expect(page.getByText(tenantATitle)).not.toBeVisible();
  });

  test("tenant chips show different IDs", async ({
    tenantAPage: pageA,
    tenantBPage: pageB,
  }) => {
    const layoutA = new AppLayoutPage(pageA);
    const layoutB = new AppLayoutPage(pageB);

    await pageA.goto("/");
    await pageB.goto("/");

    await expect(layoutA.tenantChip).toBeVisible();
    await expect(layoutB.tenantChip).toBeVisible();

    const chipTextA = await layoutA.tenantChip.textContent();
    const chipTextB = await layoutB.tenantChip.textContent();
    expect(chipTextA).not.toEqual(chipTextB);
  });
});
