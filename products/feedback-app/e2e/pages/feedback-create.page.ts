import type { Page, Locator } from "@playwright/test";
import { expect } from "@playwright/test";

export class FeedbackCreatePage {
  readonly heading: Locator;
  readonly titleField: Locator;
  readonly descriptionField: Locator;
  readonly statusField: Locator;
  readonly categoryField: Locator;
  readonly submitButton: Locator;
  readonly cancelButton: Locator;
  readonly errorAlert: Locator;

  constructor(private page: Page) {
    this.heading = page.getByRole("heading", { name: "New Feedback" });
    this.titleField = page.getByLabel("Title");
    this.descriptionField = page.getByLabel("Description");
    this.statusField = page.getByLabel("Status");
    this.categoryField = page.getByLabel("Category");
    this.submitButton = page.getByRole("button", { name: "Submit" });
    this.cancelButton = page.getByRole("button", { name: "Cancel" });
    this.errorAlert = page.getByRole("alert");
  }

  async goto() {
    await this.page.goto("/feedback/new");
    await expect(this.heading).toBeVisible();
  }

  async fillForm(opts: {
    title: string;
    description?: string;
    status?: string;
    category?: string;
  }) {
    await this.titleField.fill(opts.title);
    if (opts.description) {
      await this.descriptionField.fill(opts.description);
    }
    if (opts.status) {
      await this.statusField.click();
      await this.page
        .getByRole("option", { name: opts.status })
        .click();
    }
    if (opts.category) {
      await this.categoryField.fill(opts.category);
    }
  }

  async submit() {
    await this.submitButton.click();
  }

  async cancel() {
    await this.cancelButton.click();
  }
}
