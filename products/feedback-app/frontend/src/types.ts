export interface AuthResponse {
  token: string;
  refreshToken: string;
  userId: string;
  tenantId: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
}

export interface RefreshRequest {
  refreshToken: string;
}

export type FeedbackStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';

export interface FeedbackItem {
  id: string;
  tenantId: string;
  title: string;
  description: string;
  status: FeedbackStatus;
  category: string;
  submitterEmail: string;
  submitterName: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateFeedbackRequest {
  title: string;
  description: string;
  status: FeedbackStatus;
  category: string;
}
