import { test, expect } from "../fixtures/auth";
import { LoginPage } from "../pages/login.page";
import { RegisterPage } from "../pages/register.page";
import { AppLayoutPage } from "../pages/app-layout.page";
import { FeedbackListPage } from "../pages/feedback-list.page";
import { TEST_USERS } from "../utils/constants";

test.describe("Login", () => {
  test("valid credentials navigates to feedback list", async ({
    unauthenticatedPage: page,
  }) => {
    const loginPage = new LoginPage(page);
    const feedbackList = new FeedbackListPage(page);

    await loginPage.goto();
    await loginPage.login(TEST_USERS.tenantA.email, TEST_USERS.tenantA.password);
    await expect(feedbackList.heading).toBeVisible();
    await expect(page).toHaveURL("/");
  });

  test("invalid credentials shows error", async ({
    unauthenticatedPage: page,
  }) => {
    const loginPage = new LoginPage(page);

    await loginPage.goto();
    await loginPage.login("nonexistent@test.com", "wrongpassword");
    await expect(loginPage.errorAlert).toBeVisible();
    await loginPage.expectOnLoginPage();
  });
});

test.describe("Register", () => {
  test("new user navigates to feedback list", async ({
    unauthenticatedPage: page,
  }) => {
    const registerPage = new RegisterPage(page);
    const feedbackList = new FeedbackListPage(page);

    const uniqueEmail = `e2e-register-${Date.now()}@test.com`;
    await registerPage.goto();
    await registerPage.register(uniqueEmail, "Test1234!");
    await expect(feedbackList.heading).toBeVisible();
    await expect(page).toHaveURL("/");
  });

  test("duplicate email shows error", async ({
    unauthenticatedPage: page,
  }) => {
    const registerPage = new RegisterPage(page);

    await registerPage.goto();
    await registerPage.register(
      TEST_USERS.tenantA.email,
      TEST_USERS.tenantA.password,
    );
    await expect(registerPage.errorAlert).toBeVisible();
  });
});

test.describe("Logout", () => {
  test("redirects to login and blocks re-entry", async ({
    tenantAPage: page,
  }) => {
    const layout = new AppLayoutPage(page);
    const feedbackList = new FeedbackListPage(page);

    await page.goto("/");
    await expect(feedbackList.heading).toBeVisible();

    await layout.logout();
    await expect(page).toHaveURL(/\/login/);

    // Subsequent access to / should redirect to /login
    await page.goto("/");
    await expect(page).toHaveURL(/\/login/);
  });
});

test.describe("Route guards", () => {
  test("unauthenticated / redirects to /login", async ({
    unauthenticatedPage: page,
  }) => {
    await page.goto("/");
    await expect(page).toHaveURL(/\/login/);
  });

  test("unauthenticated /feedback/new redirects to /login", async ({
    unauthenticatedPage: page,
  }) => {
    await page.goto("/feedback/new");
    await expect(page).toHaveURL(/\/login/);
  });
});

test.describe("Navigation links", () => {
  test("login page links to register", async ({
    unauthenticatedPage: page,
  }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.registerLink.click();
    await expect(page).toHaveURL(/\/register/);
  });

  test("register page links to login", async ({
    unauthenticatedPage: page,
  }) => {
    const registerPage = new RegisterPage(page);
    await registerPage.goto();
    await registerPage.loginLink.click();
    await expect(page).toHaveURL(/\/login/);
  });
});
