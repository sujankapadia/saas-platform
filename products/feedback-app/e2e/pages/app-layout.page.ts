import type { Page, Locator } from "@playwright/test";
import { expect } from "@playwright/test";

export class AppLayoutPage {
  readonly title: Locator;
  readonly tenantChip: Locator;
  readonly logoutButton: Locator;

  constructor(private page: Page) {
    this.title = page.getByRole("heading", { name: "Feedback App" });
    this.tenantChip = page.locator(".MuiChip-root").filter({ hasText: "Tenant:" });
    this.logoutButton = page.getByRole("button", { name: "Logout" });
  }

  async expectVisible() {
    await expect(this.title).toBeVisible();
  }

  async expectTenantChip(partialTenantId: string) {
    await expect(this.tenantChip).toContainText(`Tenant: ${partialTenantId}`);
  }

  async logout() {
    await this.logoutButton.click();
  }
}
