import type { CreateFeedbackRequest, FeedbackItem } from '../types';
import { apiClient } from './client';

export function listFeedback(): Promise<FeedbackItem[]> {
  return apiClient<FeedbackItem[]>('/api/feedback');
}

export function getFeedback(id: string): Promise<FeedbackItem> {
  return apiClient<FeedbackItem>(`/api/feedback/${id}`);
}

export function createFeedback(request: CreateFeedbackRequest): Promise<FeedbackItem> {
  return apiClient<FeedbackItem>('/api/feedback', {
    method: 'POST',
    body: JSON.stringify(request),
  });
}
