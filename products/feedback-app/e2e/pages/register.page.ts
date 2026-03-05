import type { Page, Locator } from "@playwright/test";
import { expect } from "@playwright/test";

export class RegisterPage {
  readonly heading: Locator;
  readonly emailField: Locator;
  readonly passwordField: Locator;
  readonly registerButton: Locator;
  readonly errorAlert: Locator;
  readonly loginLink: Locator;

  constructor(private page: Page) {
    this.heading = page.getByRole("heading", { name: "Register" });
    this.emailField = page.getByLabel("Email");
    this.passwordField = page.getByLabel("Password");
    this.registerButton = page.getByRole("button", { name: "Register" });
    this.errorAlert = page.getByRole("alert");
    this.loginLink = page.getByRole("link", { name: "Login" });
  }

  async goto() {
    await this.page.goto("/register");
    await expect(this.heading).toBeVisible();
  }

  async register(email: string, password: string) {
    await this.emailField.fill(email);
    await this.passwordField.fill(password);
    await this.registerButton.click();
  }

  async expectError(message: string) {
    await expect(this.errorAlert).toContainText(message);
  }
}
