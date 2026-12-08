// TypeScript types mirroring the TourSphere backend DTOs.

export type Role =
  | "VISITOR"
  | "GUIDE"
  | "BUSINESS_OWNER"
  | "DESTINATION_MANAGER"
  | "TOURISM_AUTHORITY"
  | "ADMIN";

export type BusinessType =
  | "HOTEL"
  | "GUEST_HOUSE"
  | "TRAVEL_AGENCY"
  | "TOUR_OPERATOR"
  | "GUIDE_SERVICE"
  | "TRANSPORTATION"
  | "EXPERIENCE_PROVIDER";

export type VerificationStatus = "PENDING" | "VERIFIED" | "REJECTED" | "SUSPENDED";
export type EventStatus = "DRAFT" | "PUBLISHED" | "CANCELLED" | "COMPLETED";
export type ItineraryStatus = "DRAFT" | "PLANNED" | "ARCHIVED";
export type ItineraryItemType =
  | "DESTINATION"
  | "ACTIVITY"
  | "ACCOMMODATION"
  | "MEAL"
  | "TRANSFER"
  | "GUIDE"
  | "EVENT";
export type ReservationType = "TOUR" | "GUIDE" | "ACTIVITY" | "ACCOMMODATION" | "EVENT";
export type ReservationStatus = "PENDING" | "CONFIRMED" | "CANCELLED" | "COMPLETED";
export type PaymentStatus =
  | "NOT_REQUIRED"
  | "PENDING_OFFLINE"
  | "AUTHORIZED"
  | "CAPTURED"
  | "FAILED"
  | "REFUNDED"
  | "CANCELLED";
export type BookingRequestStatus = "NEW" | "REVIEWED" | "ACCEPTED" | "DECLINED";
export type ReviewTargetType = "DESTINATION" | "BUSINESS" | "GUIDE" | "EVENT";
export type CrowdingLevel = "LOW" | "MODERATE" | "HIGH" | "CRITICAL";
export type NotificationType = "BOOKING" | "SYSTEM" | "EVENT" | "CAPACITY_ALERT" | "RECOMMENDATION";

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  details: string[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

// ---- Auth / Users ----
export interface UserDto {
  id: number;
  email: string;
  fullName: string;
  phone: string | null;
  roles: Role[];
  enabled: boolean;
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  user: UserDto;
}

// ---- Destinations ----
export interface CategoryDto {
  id: number;
  name: string;
  slug: string;
  description: string | null;
  icon: string | null;
}

export interface ImageDto {
  id: number;
  url: string;
  caption: string | null;
  sortOrder: number;
}

export interface FacilityDto {
  id: number;
  name: string;
  type: string | null;
  description: string | null;
  wheelchairAccessible: boolean;
}

export interface AttractionDto {
  id: number;
  name: string;
  description: string | null;
  category: string | null;
  latitude: number | null;
  longitude: number | null;
  entryFee: number | null;
  openingHours: string | null;
  familyFriendly: boolean;
}

export interface DestinationSummary {
  id: number;
  name: string;
  slug: string;
  summary: string | null;
  region: string | null;
  country: string | null;
  latitude: number | null;
  longitude: number | null;
  heroImageUrl: string | null;
  categoryName: string | null;
  bestSeason: string | null;
  averageRating: number | null;
  ratingCount: number | null;
  featured: boolean;
  sampleData: boolean;
  distanceKm: number | null;
}

export interface DestinationDetail {
  id: number;
  name: string;
  slug: string;
  summary: string | null;
  description: string | null;
  history: string | null;
  latitude: number | null;
  longitude: number | null;
  address: string | null;
  region: string | null;
  country: string | null;
  category: CategoryDto | null;
  heroImageUrl: string | null;
  operatingHours: string | null;
  accessibilityInfo: string | null;
  seasonalInfo: string | null;
  bestSeason: string | null;
  active: boolean;
  featured: boolean;
  sampleData: boolean;
  averageRating: number | null;
  ratingCount: number | null;
  images: ImageDto[];
  facilities: FacilityDto[];
  attractions: AttractionDto[];
}

export interface NearbyResult {
  destination: DestinationSummary;
  distanceKm: number;
}

// ---- Businesses ----
export interface BusinessSummary {
  id: number;
  name: string;
  type: BusinessType;
  description: string | null;
  address: string | null;
  region: string | null;
  latitude: number | null;
  longitude: number | null;
  heroImageUrl: string | null;
  verificationStatus: VerificationStatus;
  averageRating: number | null;
  ratingCount: number | null;
  active: boolean;
}

export interface ServiceDto {
  id: number;
  name: string;
  description: string | null;
  category: string | null;
  priceAmount: number | null;
  currency: string | null;
  durationMinutes: number | null;
  capacity: number | null;
  available: boolean;
  latitude: number | null;
  longitude: number | null;
  imageUrl: string | null;
}

export interface AccommodationDto {
  id: number;
  name: string;
  roomType: string | null;
  maxGuests: number | null;
  pricePerNight: number | null;
  currency: string | null;
  totalRooms: number | null;
  amenities: string | null;
  available: boolean;
}

export interface BusinessDetail {
  id: number;
  name: string;
  type: BusinessType;
  description: string | null;
  email: string | null;
  phone: string | null;
  website: string | null;
  address: string | null;
  region: string | null;
  latitude: number | null;
  longitude: number | null;
  destinationId: number | null;
  destinationName: string | null;
  heroImageUrl: string | null;
  verificationStatus: VerificationStatus;
  verifiedAt: string | null;
  averageRating: number | null;
  ratingCount: number | null;
  active: boolean;
  services: ServiceDto[];
  accommodations: AccommodationDto[];
}

// ---- Guides ----
export interface GuideSummary {
  id: number;
  userId: number | null;
  displayName: string;
  bio: string | null;
  languages: string[];
  specializations: string[];
  hourlyRate: number | null;
  currency: string | null;
  yearsExperience: number | null;
  destinationId: number | null;
  destinationName: string | null;
  verificationStatus: VerificationStatus;
  available: boolean;
  averageRating: number | null;
  ratingCount: number | null;
  photoUrl: string | null;
}

export interface AvailabilityDto {
  id: number;
  availableDate: string;
  startTime: string | null;
  endTime: string | null;
  available: boolean;
  note: string | null;
}

export interface GuideDetail {
  summary: GuideSummary;
  availability: AvailabilityDto[];
}

// ---- Events ----
export interface EventDto {
  id: number;
  name: string;
  description: string | null;
  destinationId: number | null;
  destinationName: string | null;
  organizerId: number | null;
  venueName: string | null;
  latitude: number | null;
  longitude: number | null;
  startDate: string;
  endDate: string;
  startTime: string | null;
  endTime: string | null;
  capacity: number | null;
  bookedCount: number | null;
  availableSeats: number | null;
  ticketPrice: number | null;
  currency: string | null;
  category: string | null;
  status: EventStatus;
  heroImageUrl: string | null;
}

// ---- Activities ----
export interface ActivityDto {
  id: number;
  destinationId: number | null;
  destinationName: string | null;
  businessId: number | null;
  name: string;
  description: string | null;
  category: string | null;
  durationMinutes: number | null;
  priceAmount: number | null;
  currency: string | null;
  latitude: number | null;
  longitude: number | null;
  difficulty: string | null;
  active: boolean;
  imageUrl: string | null;
}

// ---- Itineraries ----
export interface ItinerarySummary {
  id: number;
  title: string;
  destinationName: string | null;
  startDate: string | null;
  endDate: string | null;
  totalBudget: number | null;
  estimatedDistanceKm: number | null;
  distanceApproximate: boolean;
  shared: boolean;
  status: ItineraryStatus;
  itemCount: number;
}

export interface ItemDto {
  id: number;
  dayNumber: number;
  startTime: string | null;
  endTime: string | null;
  type: ItineraryItemType;
  refId: number | null;
  title: string;
  notes: string | null;
  latitude: number | null;
  longitude: number | null;
  estimatedCost: number | null;
  travelDistanceKm: number | null;
  sortOrder: number;
}

export interface ItineraryDetail {
  summary: ItinerarySummary;
  destinationId: number | null;
  notes: string | null;
  shareToken: string | null;
  items: ItemDto[];
}

export interface ShareResponse {
  itineraryId: number;
  shared: boolean;
  shareToken: string | null;
}

// ---- Booking ----
export interface PaymentDto {
  id: number;
  provider: string;
  status: PaymentStatus;
  amount: number | null;
  currency: string | null;
  providerReference: string | null;
  message: string | null;
}

export interface ReservationDto {
  id: number;
  type: ReservationType;
  status: ReservationStatus;
  confirmationCode: string;
  businessId: number | null;
  businessName: string | null;
  destinationId: number | null;
  destinationName: string | null;
  guideId: number | null;
  guideName: string | null;
  eventId: number | null;
  eventName: string | null;
  activityId: number | null;
  activityName: string | null;
  itineraryId: number | null;
  startDate: string | null;
  endDate: string | null;
  guests: number;
  totalAmount: number | null;
  currency: string | null;
  notes: string | null;
  cancellationReason: string | null;
  createdAt: string;
  paymentStatus: PaymentStatus;
  paymentMessage: string | null;
  payments: PaymentDto[];
}

export interface BookingRequestDto {
  id: number;
  businessId: number | null;
  businessName: string | null;
  message: string;
  desiredDate: string | null;
  partySize: number | null;
  budget: number | null;
  status: BookingRequestStatus;
  responseMessage: string | null;
  createdAt: string;
}

// ---- Reviews ----
export interface ReviewDto {
  id: number;
  targetType: ReviewTargetType;
  targetId: number;
  rating: number;
  title: string | null;
  comment: string | null;
  reviewerName: string;
  createdAt: string;
}

export interface RatingSummary {
  averageRating: number;
  count: number;
}

// ---- Analytics ----
export interface VisitorMetricDto {
  id: number;
  destinationId: number;
  destinationName: string;
  metricDate: string;
  visitorCount: number;
  simulated: boolean;
  source: string | null;
  occupancyEstimate: number | null;
}

export interface TrendPoint {
  date: string;
  visitors: number;
  simulated: boolean;
}

export interface DestinationVisitorSummary {
  destinationId: number;
  destinationName: string;
  totalVisitors: number;
  trend: TrendPoint[];
}

export interface CapacityDto {
  destinationId: number;
  destinationName: string;
  dailyCapacity: number;
  currentOccupancy: number;
  utilizationPct: number;
  crowdingLevel: CrowdingLevel;
  thresholdPct: number;
  alert: boolean;
  updatedAt: string;
}

export interface SustainabilityDto {
  id: number;
  destinationId: number;
  destinationName: string;
  metricDate: string;
  visitorDistributionIndex: number | null;
  capacityUtilizationPct: number | null;
  seasonalPressureIndex: number | null;
  publicFacilityUtilizationPct: number | null;
  localBusinessParticipationPct: number | null;
  estimated: boolean;
  notes: string | null;
}

// ---- Dashboard ----
export interface PopularDestination {
  id: number;
  name: string;
  slug: string;
  heroImageUrl: string | null;
  region: string | null;
  averageRating: number | null;
  ratingCount: number | null;
}

export interface BookingTrendPoint {
  date: string;
  count: number;
}

export interface EventBrief {
  id: number;
  name: string;
  startDate: string;
  endDate: string;
  capacity: number | null;
  bookedCount: number | null;
}

export interface Overview {
  totalDestinations: number;
  activeBusinesses: number;
  totalReservations: number;
  confirmedReservations: number;
  pendingReservations: number;
  totalVisitors: number;
  totalReviews: number;
  verifiedGuides: number;
  availableGuides: number;
  publishedEvents: number;
  eventParticipation: number;
  confirmedRevenue: number;
  popularDestinations: PopularDestination[];
  bookingTrend: BookingTrendPoint[];
  upcomingEvents: EventBrief[];
}

export interface PublicOverview {
  destinations: number;
  businesses: number;
  events: number;
  guides: number;
}

// ---- Notifications ----
export interface NotificationDto {
  id: number;
  title: string;
  message: string;
  type: NotificationType;
  read: boolean;
  createdAt: string;
}

export interface UnreadCount {
  count: number;
}

// ---- Recommendations ----
export interface RecommendationItem {
  destinationId: number;
  name: string;
  slug: string;
  region: string | null;
  country: string | null;
  categoryName: string | null;
  bestSeason: string | null;
  averageRating: number | null;
  latitude: number | null;
  longitude: number | null;
  heroImageUrl: string | null;
  score: number;
  reasons: string[];
}

export interface RecommendationResponse {
  modelVersion: string;
  source: string;
  generatedAt: string;
  items: RecommendationItem[];
}

export interface RecommendationRequest {
  interests: string[];
  preferredActivities: string[];
  budget: number | null;
  durationDays: number | null;
  preferredRegion: string | null;
  preferredCategoryId: number | null;
  limit: number | null;
}

// ---- Weather ----
export interface CurrentWeather {
  temperatureC: number | null;
  apparentTemperatureC: number | null;
  windSpeedKph: number | null;
  weatherCode: number | null;
  condition: string | null;
  time: string | null;
}
export interface DailyForecast {
  date: string;
  maxTempC: number | null;
  minTempC: number | null;
  weatherCode: number | null;
  condition: string | null;
  precipitationMm: number | null;
  travelSuitability: string | null;
}
export interface WeatherResponse {
  latitude: number;
  longitude: number;
  locationLabel: string | null;
  provider: string;
  live: boolean;
  message: string;
  current: CurrentWeather | null;
  forecast: DailyForecast[];
}

// ---- Budget ----
export interface BudgetRequest {
  travelers: number;
  days: number;
  nights?: number | null;
  accommodationPerNight?: number | null;
  transportTotal?: number | null;
  foodPerPersonPerDay?: number | null;
  activitiesTotal?: number | null;
  feesTotal?: number | null;
  extrasTotal?: number | null;
  currency?: string;
}
export interface BudgetLineItem { category: string; amount: number; note: string; }
export interface BudgetResponse {
  travelers: number; days: number; nights: number; currency: string;
  accommodation: number; transportation: number; food: number; activities: number;
  entranceFees: number; extras: number; total: number; perPerson: number;
  breakdown: BudgetLineItem[]; note: string;
}

// ---- Itinerary generation ----
export interface GenerateItineraryRequest {
  title: string;
  destinationId: number;
  startDate?: string | null;
  days?: number | null;
  travelers?: number | null;
  budget?: number | null;
  interests?: string[];
  preferredActivities?: string[];
  pace?: string | null;
}
export interface GeneratedItineraryResponse {
  summary: ItinerarySummary;
  itineraryId: number;
  explanations: string[];
}

// ---- Audit ----
export interface AuditLogDto {
  id: number;
  actorEmail: string | null;
  action: string;
  entityType: string | null;
  entityId: string | null;
  httpMethod: string | null;
  path: string | null;
  statusCode: number | null;
  ipAddress: string | null;
  details: string | null;
  createdAt: string;
}
