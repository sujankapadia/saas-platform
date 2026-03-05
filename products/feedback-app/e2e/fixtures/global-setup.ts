import { test as setup } from "@playwright/test";
import {
  TEST_USERS,
  LOCAL_STORAGE_KEYS,
  storageStatePath,
  type TestTenant,
} from "../utils/constants";
import { registerViaApi } from "../utils/api";

const tenants: TestTenant[] = ["tenantA", "tenantB"];

for (const tenant of tenants) {
  setup(`register ${tenant}`, async ({ page, request }) => {
    const user = TEST_USERS[tenant];

    const auth = await registerViaApi(request, user.email, user.password);

    // Inject tokens into browser localStorage
    await page.goto("/login");
    await page.evaluate(
      ({ keys, auth: a }) => {
        localStorage.setItem(keys.token, a.token);
        localStorage.setItem(keys.refreshToken, a.refreshToken);
        localStorage.setItem(keys.userId, a.userId);
        localStorage.setItem(keys.tenantId, a.tenantId);
      },
      { keys: LOCAL_STORAGE_KEYS, auth },
    );

    // Navigate to app and verify auth works
    await page.goto("/");
    await page.getByRole("heading", { name: "Feedback", exact: true }).waitFor();

    // Save storage state for reuse by auth fixtures
    await page.context().storageState({ path: storageStatePath(tenant) });
  });
}
