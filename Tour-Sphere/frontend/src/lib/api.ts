import type {
  ActivityDto,
  AuditLogDto,
  AuthResponse,
  BookingRequestDto,
  BudgetRequest,
  BudgetResponse,
  BusinessDetail,
  BusinessSummary,
  CapacityDto,
  CategoryDto,
  DestinationDetail,
  DestinationSummary,
  DestinationVisitorSummary,
  EventDto,
  GeneratedItineraryResponse,
  GenerateItineraryRequest,
  GuideDetail,
  GuideSummary,
  ItineraryDetail,
  ItinerarySummary,
  NearbyResult,
  NotificationDto,
  Overview,
  PageResponse,
  PublicOverview,
  RatingSummary,
  RecommendationRequest,
  RecommendationResponse,
  ReservationDto,
  ReviewDto,
  ShareResponse,
  SustainabilityDto,
  UnreadCount,
  UserDto,
  VisitorMetricDto,
  WeatherResponse,
} from "./types";

const ENV_BASE_URL = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? "http://localhost:8080";
const BASE_URL = ENV_BASE_URL.replace(/\/$/, "");
const RUNTIME_ORIGIN =
  typeof window !== "undefined" && window.location ? window.location.origin : "http://localhost:8080";
const TOKEN_KEY = "toursphere.token";

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string | null): void {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

export class HttpError extends Error {
  status: number;
  details: string[];

  constructor(message: string, status: number, details: string[] = []) {
    super(message);
    this.name = "HttpError";
    this.status = status;
    this.details = details;
  }
}

type Query = Record<string, string | number | boolean | null | undefined>;

function buildUrl(path: string, query?: Query): string {
  const url = new URL(path, BASE_URL || RUNTIME_ORIGIN);
  if (query) {
    for (const [key, value] of Object.entries(query)) {
      if (value !== undefined && value !== null && value !== "") {
        url.searchParams.set(key, String(value));
      }
    }
  }
  return url.toString();
}

async function request<T>(method: string, path: string, options: { query?: Query; body?: unknown } = {}): Promise<T> {
  const headers: Record<string, string> = {};
  const token = getToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  if (options.body !== undefined) {
    headers["Content-Type"] = "application/json";
  }

  const response = await fetch(buildUrl(path, options.query), {
    method,
    headers,
    body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
  });

  if (response.status === 401) {
    setToken(null);
  }

  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    let details: string[] = [];
    try {
      const error = await response.json();
      message = error.message || message;
      details = error.details || [];
    } catch {
      // non-JSON error body
    }
    throw new HttpError(message, response.status, details);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  if (!text) {
    return undefined as T;
  }
  return JSON.parse(text) as T;
}

export const api = {
  // auth
  login: (email: string, password: string) =>
    request<AuthResponse>("POST", "/api/auth/login", { body: { email, password } }),
  register: (payload: { email: string; password: string; fullName: string; phone?: string; requestedRole?: string }) =>
    request<AuthResponse>("POST", "/api/auth/register", { body: payload }),
  me: () => request<UserDto>("GET", "/api/auth/me"),

  // public
  publicOverview: () => request<PublicOverview>("GET", "/api/public/overview"),
  overview: () => request<Overview>("GET", "/api/dashboard/overview"),

  // destinations
  destinations: (query: { q?: string; categoryId?: number; page?: number; size?: number }) =>
    request<PageResponse<DestinationSummary>>("GET", "/api/destinations", { query }),
  featuredDestinations: () => request<DestinationSummary[]>("GET", "/api/destinations/featured"),
  nearbyDestinations: (lat: number, lng: number, radiusKm?: number) =>
    request<NearbyResult[]>("GET", "/api/destinations/nearby", { query: { lat, lng, radiusKm } }),
  destination: (slug: string) => request<DestinationDetail>("GET", `/api/destinations/${encodeURIComponent(slug)}`),
  categories: () => request<CategoryDto[]>("GET", "/api/destination-categories"),

  // businesses
  businesses: (query: { q?: string; type?: string; destinationId?: number; page?: number; size?: number }) =>
    request<PageResponse<BusinessSummary>>("GET", "/api/businesses", { query }),
  topBusinesses: () => request<BusinessSummary[]>("GET", "/api/businesses/top"),
  myBusinesses: () => request<BusinessSummary[]>("GET", "/api/businesses/mine"),
  business: (id: number) => request<BusinessDetail>("GET", `/api/businesses/${id}`),

  // guides
  guides: (query: { destinationId?: number; q?: string }) =>
    request<GuideSummary[]>("GET", "/api/guides", { query }),
  guide: (id: number) => request<GuideDetail>("GET", `/api/guides/${id}`),
  myGuides: () => request<GuideSummary[]>("GET", "/api/guides/mine"),

  // events
  events: (query: { status?: string; destinationId?: number; q?: string }) =>
    request<EventDto[]>("GET", "/api/events", { query }),
  upcomingEvents: () => request<EventDto[]>("GET", "/api/events/upcoming"),
  event: (id: number) => request<EventDto>("GET", `/api/events/${id}`),

  // activities
  activities: (query: { destinationId?: number; q?: string }) =>
    request<ActivityDto[]>("GET", "/api/activities", { query }),
  activity: (id: number) => request<ActivityDto>("GET", `/api/activities/${id}`),

  // itineraries
  itineraries: () => request<ItinerarySummary[]>("GET", "/api/itineraries"),
  itinerary: (id: number) => request<ItineraryDetail>("GET", `/api/itineraries/${id}`),
  createItinerary: (payload: { title: string; destinationId?: number | null; startDate?: string | null; endDate?: string | null; notes?: string | null }) =>
    request<ItineraryDetail>("POST", "/api/itineraries", { body: payload }),
  addItineraryItem: (id: number, payload: Record<string, unknown>) =>
    request<ItineraryDetail>("POST", `/api/itineraries/${id}/items`, { body: payload }),
  deleteItineraryItem: (id: number, itemId: number) =>
    request<ItineraryDetail>("DELETE", `/api/itineraries/${id}/items/${itemId}`),
  shareItinerary: (id: number) => request<ShareResponse>("POST", `/api/itineraries/${id}/share`),
  unshareItinerary: (id: number) => request<ShareResponse>("DELETE", `/api/itineraries/${id}/share`),
  sharedItinerary: (token: string) => request<ItineraryDetail>("GET", `/api/itineraries/shared/${encodeURIComponent(token)}`),
  exportItineraryUrl: (id: number) => `${BASE_URL}/api/itineraries/${id}/export`,
  exportItinerary: async (id: number): Promise<Blob> => {
    const token = getToken();
    const response = await fetch(buildUrl(`/api/itineraries/${id}/export`), {
      headers: token ? { Authorization: `Bearer ${token}` } : {},
    });
    if (!response.ok) {
      throw new HttpError(`Export failed (${response.status})`, response.status);
    }
    return response.blob();
  },

  // bookings
  createReservation: (payload: Record<string, unknown>) =>
    request<ReservationDto>("POST", "/api/reservations", { body: payload }),
  myReservations: () => request<ReservationDto[]>("GET", "/api/reservations/mine"),
  reservation: (id: number) => request<ReservationDto>("GET", `/api/reservations/${id}`),
  confirmReservation: (id: number) => request<ReservationDto>("PUT", `/api/reservations/${id}/confirm`),
  cancelReservation: (id: number, reason?: string) =>
    request<ReservationDto>("PUT", `/api/reservations/${id}/cancel`, { body: { reason } }),
  createBookingRequest: (payload: { businessId: number; message: string; desiredDate?: string | null; partySize?: number | null; budget?: number | null }) =>
    request<BookingRequestDto>("POST", "/api/reservations/requests", { body: payload }),
  myBookingRequests: () => request<BookingRequestDto[]>("GET", "/api/reservations/requests/mine"),
  bookingRequestsForBusiness: (businessId: number) =>
    request<BookingRequestDto[]>("GET", `/api/reservations/requests/business/${businessId}`),
  respondBookingRequest: (requestId: number, status: string, responseMessage?: string) =>
    request<BookingRequestDto>("PUT", `/api/reservations/requests/${requestId}/respond`, { body: { status, responseMessage } }),

  // reviews
  reviews: (targetType: string, targetId: number) =>
    request<ReviewDto[]>("GET", "/api/reviews", { query: { targetType, targetId } }),
  reviewSummary: (targetType: string, targetId: number) =>
    request<RatingSummary>("GET", "/api/reviews/summary", { query: { targetType, targetId } }),
  myReviews: () => request<ReviewDto[]>("GET", "/api/reviews/mine"),
  createReview: (payload: { targetType: string; targetId: number; rating: number; title?: string; comment: string }) =>
    request<ReviewDto>("POST", "/api/reviews", { body: payload }),
  deleteReview: (id: number) => request<void>("DELETE", `/api/reviews/${id}`),

  // analytics
  visitors: (destinationId: number, from: string, to: string) =>
    request<VisitorMetricDto[]>("GET", "/api/analytics/visitors", { query: { destinationId, from, to } }),
  visitorsSummary: (destinationId: number, days = 30) =>
    request<DestinationVisitorSummary>("GET", "/api/analytics/visitors/summary", { query: { destinationId, days } }),
  capacity: () => request<CapacityDto[]>("GET", "/api/analytics/capacity"),
  sustainability: () => request<SustainabilityDto[]>("GET", "/api/analytics/sustainability"),
  sustainabilityHistory: (destinationId: number) =>
    request<SustainabilityDto[]>("GET", "/api/analytics/sustainability/history", { query: { destinationId } }),

  // notifications
  notifications: () => request<NotificationDto[]>("GET", "/api/notifications"),
  unreadCount: () => request<UnreadCount>("GET", "/api/notifications/unread-count"),
  markRead: (id: number) => request<NotificationDto>("PUT", `/api/notifications/${id}/read`),
  markAllRead: () => request<UnreadCount>("PUT", "/api/notifications/read-all"),

  // recommendations
  recommend: (payload: RecommendationRequest) =>
    request<RecommendationResponse>("POST", "/api/recommendations", { body: payload }),
  similar: (destinationId: number, limit = 4) =>
    request<RecommendationResponse["items"]>("GET", `/api/recommendations/similar/${destinationId}`, { query: { limit } }),

  // weather
  weather: (lat: number, lng: number, label?: string) =>
    request<WeatherResponse>("GET", "/api/weather", { query: { lat, lng, label } }),

  // budget
  estimateBudget: (payload: BudgetRequest) =>
    request<BudgetResponse>("POST", "/api/budget/estimate", { body: payload }),

  // itinerary generation
  generateItinerary: (payload: GenerateItineraryRequest) =>
    request<GeneratedItineraryResponse>("POST", "/api/itineraries/generate", { body: payload }),

  // audit
  auditLogs: (query: { actor?: string; page?: number; size?: number }) =>
    request<PageResponse<AuditLogDto>>("GET", "/api/audit-logs", { query }),
};
