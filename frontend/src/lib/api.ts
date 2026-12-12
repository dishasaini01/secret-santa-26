export type ReactionType = "MADE_MY_DAY" | "NEEDED_THIS" | "WARM_HEART";

export interface SubmitLetterPayload {
  content: string;
  email: string;
  noteToSelf?: string;
}

export interface SubmitLetterResponse {
  message: string;
  receiptToken: string;
  deliveryDate: string;
  retentionDeleteAt: string;
  totalLettersWaiting: number;
}

export interface ProjectStatsResponse {
  totalLetters: number;
  totalReactions: number;
  submissionsOpen: boolean;
  submissionsCloseAt: string;
  deliveryDate: string;
  retentionDeleteAt: string;
}

export interface ReceivedLetterResponse {
  content: string;
  noteToSelf: string | null;
  deliveredAt: string;
  reaction: ReactionType | null;
  reactedAt: string | null;
}

export interface ReactionResponse {
  reaction: ReactionType;
  reactedAt: string;
  thankYouMessage: string;
}

export interface ReceiptStatusResponse {
  delivered: boolean;
  hasReaction: boolean;
  reaction: ReactionType | null;
  statusMessage: string;
  createdAt: string;
}

export interface ApiErrorPayload {
  error: string;
  message: string;
  timestamp?: string;
}

const API_BASE_URL = (
  process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080"
).replace(/\/$/, "");

export class ApiClientError extends Error {
  status: number;
  code: string;

  constructor(status: number, code: string, message: string) {
    super(message);
    this.status = status;
    this.code = code;
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {}),
    },
    cache: "no-store",
  });

  if (!response.ok) {
    let payload: ApiErrorPayload | null = null;
    try {
      payload = (await response.json()) as ApiErrorPayload;
    } catch {
      payload = null;
    }
    throw new ApiClientError(
      response.status,
      payload?.error || "REQUEST_FAILED",
      payload?.message || "Something went wrong. Please try again in a moment."
    );
  }

  return (await response.json()) as T;
}

export function fetchProjectStats(): Promise<ProjectStatsResponse> {
  return request<ProjectStatsResponse>("/api/stats");
}

export function submitLetter(
  payload: SubmitLetterPayload
): Promise<SubmitLetterResponse> {
  return request<SubmitLetterResponse>("/api/letters", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export function fetchReceivedLetter(
  deliveryToken: string
): Promise<ReceivedLetterResponse> {
  return request<ReceivedLetterResponse>(
    `/api/letters/${encodeURIComponent(deliveryToken)}`
  );
}

export function sendLetterReaction(
  deliveryToken: string,
  reaction: ReactionType
): Promise<ReactionResponse> {
  return request<ReactionResponse>(
    `/api/letters/${encodeURIComponent(deliveryToken)}/reaction`,
    {
      method: "POST",
      body: JSON.stringify({ reaction }),
    }
  );
}

export function fetchReceiptStatus(
  receiptToken: string
): Promise<ReceiptStatusResponse> {
  return request<ReceiptStatusResponse>(
    `/api/receipts/${encodeURIComponent(receiptToken)}`
  );
}
