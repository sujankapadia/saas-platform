import type { Page, Locator } from "@playwright/test";
import { expect } from "@playwright/test";

export class FeedbackListPage {
  readonly heading: Locator;
  readonly newFeedbackButton: Locator;
  readonly emptyState: Locator;
  readonly table: Locator;

  constructor(private page: Page) {
    this.heading = page.getByRole("heading", { name: "Feedback", exact: true });
    this.newFeedbackButton = page.getByRole("button", { name: "New Feedback" });
    this.emptyState = page.getByText("No feedback items yet. Create one to get started.");
    this.table = page.getByRole("table");
  }

  async goto() {
    await this.page.goto("/");
    await expect(this.heading).toBeVisible();
  }

  feedbackRow(title: string): Locator {
    return this.page.getByRole("row").filter({ hasText: title });
  }

  async expectItemVisible(title: string) {
    await expect(this.feedbackRow(title)).toBeVisible();
  }

  async expectItemCount(count: number) {
    // Table body rows (excluding header row)
    await expect(this.page.getByRole("row")).toHaveCount(count + 1);
  }

  async expectEmpty() {
    await expect(this.emptyState).toBeVisible();
  }
}
