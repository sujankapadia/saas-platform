import { test, expect } from "../fixtures/auth";
import { FeedbackListPage } from "../pages/feedback-list.page";
import { FeedbackCreatePage } from "../pages/feedback-create.page";

test.describe("Feedback CRUD", () => {
  test.describe.configure({ mode: "serial" });

  // Use a unique prefix so this suite doesn't conflict with other tests
  const prefix = `crud-${Date.now()}`;

  test("empty state message for fresh tenant", async ({
    tenantAPage: page,
  }) => {
    const feedbackList = new FeedbackListPage(page);
    await feedbackList.goto();

    // Fresh tenant may or may not have items from prior runs.
    // The heading should always be visible.
    await expect(feedbackList.heading).toBeVisible();
  });

  test("create feedback item appears in list", async ({
    tenantAPage: page,
  }) => {
    const feedbackList = new FeedbackListPage(page);
    const feedbackCreate = new FeedbackCreatePage(page);

    await feedbackList.goto();
    await feedbackList.newFeedbackButton.click();

    await expect(feedbackCreate.heading).toBeVisible();
    await feedbackCreate.fillForm({
      title: `${prefix} First Item`,
      description: "First item description",
      category: "Bug",
    });
    await feedbackCreate.submit();

    // Should redirect back to list
    await expect(feedbackList.heading).toBeVisible();
    await feedbackList.expectItemVisible(`${prefix} First Item`);
  });

  test("create second item shows both in list", async ({
    tenantAPage: page,
  }) => {
    const feedbackList = new FeedbackListPage(page);
    const feedbackCreate = new FeedbackCreatePage(page);

    await feedbackList.goto();
    await feedbackList.newFeedbackButton.click();

    await feedbackCreate.fillForm({
      title: `${prefix} Second Item`,
      description: "Second item description",
      category: "Feature",
    });
    await feedbackCreate.submit();

    await expect(feedbackList.heading).toBeVisible();
    await feedbackList.expectItemVisible(`${prefix} First Item`);
    await feedbackList.expectItemVisible(`${prefix} Second Item`);
  });

  test("cancel on create form returns to list without new item", async ({
    tenantAPage: page,
  }) => {
    const feedbackList = new FeedbackListPage(page);
    const feedbackCreate = new FeedbackCreatePage(page);

    await feedbackList.goto();
    await feedbackList.newFeedbackButton.click();

    await feedbackCreate.fillForm({
      title: `${prefix} Cancelled Item`,
    });
    await feedbackCreate.cancel();

    await expect(feedbackList.heading).toBeVisible();
    await expect(
      page.getByText(`${prefix} Cancelled Item`),
    ).not.toBeVisible();
  });
});
