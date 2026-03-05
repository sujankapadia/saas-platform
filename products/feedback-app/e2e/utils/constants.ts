import path from "path";

const RUN_ID = process.env.TEST_RUN_ID || String(Date.now());

export const LOCAL_STORAGE_KEYS = {
  token: "auth_token",
  refreshToken: "auth_refresh_token",
  userId: "auth_user_id",
  tenantId: "auth_tenant_id",
} as const;

export interface TestUser {
  email: string;
  password: string;
}

export const TEST_USERS = {
  tenantA: {
    email: `e2e-tenant-a-${RUN_ID}@test.com`,
    password: "Test1234!",
  },
  tenantB: {
    email: `e2e-tenant-b-${RUN_ID}@test.com`,
    password: "Test1234!",
  },
} as const satisfies Record<string, TestUser>;

export type TestTenant = keyof typeof TEST_USERS;

export function storageStatePath(tenant: TestTenant): string {
  return path.join(
    __dirname,
    "..",
    "playwright",
    ".auth",
    `${tenant}.storageState.json`,
  );
}
