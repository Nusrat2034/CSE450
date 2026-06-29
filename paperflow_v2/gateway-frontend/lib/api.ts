export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL ?? "";

/**
 * Maps frontend paths to backend service endpoints via API Gateway (Next.js rewrites)
 */
const IDENTITY_PATH = "/api/identity/paperflow/v1";
const CONFERENCE_PATH = "/api/conference/paperflow/v1";
const SUBMISSION_PATH = "/api/submission/paperflow/v1";
const REVIEW_PATH = "/api/review/paperflow/v1";
const WORKFLOW_PATH = "/api/workflow";
const COPYCHECK_PATH = "/api/copycheck";

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const url = `${API_BASE_URL}${path}`;
  console.debug(`[api] ${options.method ?? "GET"} ${url}`);
  const res = await fetch(url, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    },
    ...options,
    cache: "no-store"
  });

  if (!res.ok) {
    let message = "Request failed. Please try again.";
    try {
      const raw = await res.text();
      if (raw) {
        try {
          const parsed = JSON.parse(raw) as {
            message?: string;
            error?: string;
            details?: string;
          };
          message =
            parsed.message ||
            parsed.error ||
            parsed.details ||
            message;
        } catch {
          if (!raw.trim().startsWith("<")) {
            message = raw.trim();
          }
        }
      }
    } catch {
      message = "Unable to reach server. Please try again.";
    }

    if (res.status >= 500) {
      throw new Error("Server error. Please try again later.");
    }
    if (res.status === 404) {
      throw new Error("Requested resource was not found.");
    }
    throw new Error(message);
  }

  const text = await res.text();
  if (!text) return undefined as T;
  return JSON.parse(text) as T;
}

// Auth

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
  affiliation?: string;
  country?: string;
}

export interface RegisterResponse {
  userId: string;
  status: string;
  message: string;
}

export function registerUser(body: RegisterRequest) {
  return request<RegisterResponse>(`${IDENTITY_PATH}/auth/register`, {
    method: "POST",
    body: JSON.stringify(body)
  });
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  userId: string;
  email: string;
  fullName: string;
  roles: string[];
}

export function loginUser(body: LoginRequest) {
  return request<LoginResponse>(`${IDENTITY_PATH}/auth/login`, {
    method: "POST",
    body: JSON.stringify(body)
  });
}

export interface UpdateProfileRequest {
  fullName: string;
  affiliation?: string;
  country?: string;
}

export interface UpdateProfileResponse {
  userId: string;
  status: string;
  message: string;
}

export function updateProfile(userId: string, body: UpdateProfileRequest) {
  return request<UpdateProfileResponse>(
    `${IDENTITY_PATH}/auth/profile?userId=${encodeURIComponent(userId)}`,
    {
      method: "PUT",
      body: JSON.stringify(body),
    }
  );
}

// Conferences

export interface ConferenceSummary {
  id: string;
  title: string;
  researchArea: string;
  bannerUrl?: string;
}

export interface ListConferencesResponse {
  data: ConferenceSummary[];
  meta: { total: number };
}

export function listConferences(params?: {
  status?: string;
  area?: string;
  page?: number;
  limit?: number;
}) {
  const search = new URLSearchParams();
  if (params?.status) search.set("status", params.status);
  if (params?.area) search.set("area", params.area);
  if (params?.page) search.set("page", String(params.page));
  if (params?.limit) search.set("limit", String(params.limit));

  const qs = search.toString();
  const path = `${CONFERENCE_PATH}/conferences` + (qs ? `?${qs}` : "");

  return request<ListConferencesResponse>(path);
}

export interface CreateConferenceRequest {
  chairId: string;
  title: string;
  acronym: string;
  researchArea: string;
  startDate: string;
  endDate: string;
  submissionDeadline: string;
  venue: string;
  submissionType: string;
}

export interface CreateConferenceResponse {
  conferenceId: string;
  status: string;
}

export function createConference(body: CreateConferenceRequest) {
  return request<CreateConferenceResponse>(`${CONFERENCE_PATH}/conferences`, {
    method: "POST",
    body: JSON.stringify(body)
  });
}

// Papers

export interface SubmitPaperResponse {
  paperId: string;
  status: string;
}

export interface PaperSummary {
  id: string;
  title: string;
  status: string;
  conference_name: string;
}

export interface ListIndividualPapersResponse {
  data: PaperSummary[];
  total: number;
}

export function listIndividualPapers(user_id: string) {
  const userId = encodeURIComponent(user_id);
  return request<ListIndividualPapersResponse>(`${SUBMISSION_PATH}/papers?userId=${userId}`);
}

export interface ListConferencePapersResponse {
  data: PaperSummary[];
  total: number;
}

export function listConferenceAllPapers(conferenceId: string) {
  const qs = encodeURIComponent(conferenceId);
  return request<ListConferencePapersResponse>(`${SUBMISSION_PATH}/papers?conferenceId=${qs}`);
}

export async function submitPaper(formData: FormData): Promise<SubmitPaperResponse> {
  const res = await fetch(`${API_BASE_URL}${SUBMISSION_PATH}/papers`, {
    method: "POST",
    body: formData
  });

  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || "Failed to submit paper");
  }

  return res.json();
}

export interface PaperDetail {
  id: string;
  title: string;
  abstractText: string;
  status: string;
  conferenceId: string;
  filePath: string;
}

export function getPaperDetail(paperId: string) {
  return request<PaperDetail>(`${SUBMISSION_PATH}/papers/${paperId}`);
}

// Reviews & Assignments

export interface PendingReviewsResponse {
  assignments: {
    paperTitle: string;
    deadline: string;
    status: string;
    assignmentId: string;
    paperId: string;
  }[];
}

export function getPendingReviews(reviewerId: string) {
  const path = `${REVIEW_PATH}/reviews/pending?reviewerId=${encodeURIComponent(
    reviewerId
  )}`;
  return request<PendingReviewsResponse>(path);
}

export interface SubmitReviewRequest {
  assignmentId: string;
  score: number;
  confidence: string;
  recommendation: "ACCEPT" | "REJECT" | "REVISE";
  comments?: string;
}

export interface SubmitReviewResponse {
  reviewId: string;
  status: string;
}

export function submitReview(body: SubmitReviewRequest) {
  return request<SubmitReviewResponse>(`${REVIEW_PATH}/reviews`, {
    method: "POST",
    body: JSON.stringify(body)
  });
}

export interface InviteReviewersRequest {
  emails: string[];
}

export interface InviteReviewersResponse {
  conferenceId: string;
  invitedCount: number;
  invitedReviewerIds: string[];
  message: string;
}

export function inviteReviewers(conferenceId: string, body: InviteReviewersRequest) {
  return request<InviteReviewersResponse>(`${REVIEW_PATH}/conferences/${encodeURIComponent(conferenceId)}/invite`, {
    method: "POST",
    body: JSON.stringify(body)
  });
}

export function manualAssignReviewer(paperId: string, reviewerEmail: string) {
  return request<{ assignmentId: string; status: string }>(
    `${REVIEW_PATH}/assignments`,
    { method: "POST", body: JSON.stringify({ paperId, reviewerEmail }) }
  );
}

export interface AssignReviewersResponse {
  conferenceId: string;
  totalPapers: number;
  totalAssignmentsCreated: number;
  message: string;
}

export function assignReviewers(conferenceId: string) {
  return request<AssignReviewersResponse>(`${REVIEW_PATH}/conferences/${encodeURIComponent(conferenceId)}/assign`, {
    method: "POST"
  });
}

export interface AssignmentReviewerSummary {
  reviewerId: string;
  reviewerEmail: string;
  reviewerName: string;
}

export interface PaperAssignmentSummary {
  paperId: string;
  paperTitle: string;
  reviewers: AssignmentReviewerSummary[];
}

export interface ConferenceAssignmentsResponse {
  conferenceId: string;
  totalPapers: number;
  assignments: PaperAssignmentSummary[];
}

export function getAssignments(conferenceId: string) {
  return request<ConferenceAssignmentsResponse>(
    `${REVIEW_PATH}/conferences/${encodeURIComponent(conferenceId)}/assignments`
  );
}

export interface ReviewerDashboardPaper {
  conferenceId: string;
  conferenceTitle: string;
  paperId: string;
  paperTitle: string;
}

export interface ReviewerDashboardResponse {
  reviewerId: string;
  papers: ReviewerDashboardPaper[];
}

export interface PaperSubmissionSummary {
  paperId: string;
  paperTitle: string;
  status: string;
  reviewerCount: number;
  averageScore: number;
}

export interface ConferenceSubmissionsResponse {
  conferenceId: string;
  totalPapers: number;
  papers: PaperSubmissionSummary[];
}

export function getConferenceSubmissions(conferenceId: string) {
  return request<ConferenceSubmissionsResponse>(
    `${REVIEW_PATH}/conferences/${encodeURIComponent(conferenceId)}/submissions`
  );
}

// Copy Check

export interface CheckResult {
  paperId: string;
  copyCheckerStatus: string | null;
  selfReferralStatus: string | null;
  linkToCopyCheckerReport: string | null;
}

export interface BulkCheckResponse {
  results: CheckResult[];
}

export function getCopyCheckResult(paperId: string) {
  return request<CheckResult>(`${COPYCHECK_PATH}/paperflow/v1/checks/${encodeURIComponent(paperId)}`);
}

export function runCopyCheck(paperId: string) {
  return request<CheckResult>(`${COPYCHECK_PATH}/paperflow/v1/checks/${encodeURIComponent(paperId)}/run`, {
    method: "POST"
  });
}

export function getCopyChecksByConference(conferenceId: string) {
  return request<BulkCheckResponse>(`${COPYCHECK_PATH}/paperflow/v1/checks/conference/${encodeURIComponent(conferenceId)}`);
}

// Paper Versions

export interface PaperVersion {
  contentId: string;
  version: number;
  fileUrl: string;
  uploadedAt: string;
}

export interface PaperVersionsResponse {
  paperId: string;
  versions: PaperVersion[];
}

export function getPaperVersions(paperId: string) {
  return request<PaperVersionsResponse>(`${SUBMISSION_PATH}/papers/${encodeURIComponent(paperId)}/versions`);
}

// Conference Invitations

export interface InvitationSummary {
  id: string;
  email: string;
  role: string;
  status: string;
}

export function getConferenceInvitations(conferenceId: string) {
  return request<InvitationSummary[]>(`${CONFERENCE_PATH}/conferences/${encodeURIComponent(conferenceId)}/invitations`);
}

export function respondToInvitation(conferenceId: string, invitationId: string, response: "ACCEPTED" | "DECLINED") {
  return request<{ id: string; status: string }>(`${CONFERENCE_PATH}/conferences/${encodeURIComponent(conferenceId)}/invitations/${encodeURIComponent(invitationId)}/respond`, {
    method: "POST",
    body: JSON.stringify({ response })
  });
}

export function getReviewerDashboard(userId: string) {
  const path = `${REVIEW_PATH}/reviews/reviewer-dashboard?reviewerId=${encodeURIComponent(
    userId
  )}`;
  return request<ReviewerDashboardResponse>(path);
}
