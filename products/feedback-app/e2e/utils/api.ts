import type { APIRequestContext } from "@playwright/test";

export interface AuthResponse {
  token: string;
  refreshToken: string;
  userId: string;
  tenantId: string;
}

export interface FeedbackItem {
  id: string;
  tenantId: string;
  title: string;
  description: string;
  status: string;
  category: string;
}

export async function registerViaApi(
  request: APIRequestContext,
  email: string,
  password: string,
): Promise<AuthResponse> {
  const response = await request.post("/api/auth/register", {
    data: { email, password },
  });
  if (!response.ok()) {
    throw new Error(
      `Register failed for ${email}: ${response.status()} ${await response.text()}`,
    );
  }
  return response.json();
}

export async function loginViaApi(
  request: APIRequestContext,
  email: string,
  password: string,
): Promise<AuthResponse> {
  const response = await request.post("/api/auth/login", {
    data: { email, password },
  });
  if (!response.ok()) {
    throw new Error(
      `Login failed for ${email}: ${response.status()} ${await response.text()}`,
    );
  }
  return response.json();
}

export async function createFeedbackViaApi(
  request: APIRequestContext,
  token: string,
  feedback: {
    title: string;
    description: string;
    status?: string;
    category?: string;
  },
): Promise<FeedbackItem> {
  const response = await request.post("/api/feedback", {
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    },
    data: {
      title: feedback.title,
      description: feedback.description,
      status: feedback.status ?? "OPEN",
      category: feedback.category ?? "",
    },
  });
  if (!response.ok()) {
    throw new Error(
      `Create feedback failed: ${response.status()} ${await response.text()}`,
    );
  }
  return response.json();
}
