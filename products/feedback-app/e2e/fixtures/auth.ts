import { test as base, type Page } from "@playwright/test";
import { storageStatePath } from "../utils/constants";

type AuthFixtures = {
  tenantAPage: Page;
  tenantBPage: Page;
  unauthenticatedPage: Page;
};

export const test = base.extend<AuthFixtures>({
  tenantAPage: async ({ browser }, use) => {
    const context = await browser.newContext({
      storageState: storageStatePath("tenantA"),
    });
    const page = context.pages()[0] ?? (await context.newPage());
    await use(page);
    await context.close();
  },

  tenantBPage: async ({ browser }, use) => {
    const context = await browser.newContext({
      storageState: storageStatePath("tenantB"),
    });
    const page = context.pages()[0] ?? (await context.newPage());
    await use(page);
    await context.close();
  },

  unauthenticatedPage: async ({ browser }, use) => {
    const context = await browser.newContext();
    const page = await context.newPage();
    await use(page);
    await context.close();
  },
});

export { expect } from "@playwright/test";
