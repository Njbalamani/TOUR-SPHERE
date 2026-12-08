package com.toursphere.booking;

import com.toursphere.activity.Activity;
import com.toursphere.activity.ActivityRepository;
import com.toursphere.business.Accommodation;
import com.toursphere.business.AccommodationRepository;
import com.toursphere.business.TourismBusiness;
import com.toursphere.business.TourismBusinessRepository;
import com.toursphere.common.exception.BadRequestException;
import com.toursphere.common.exception.ConflictException;
import com.toursphere.common.exception.ForbiddenOperationException;
import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.destination.Destination;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.event.EventService;
import com.toursphere.event.TourismEvent;
import com.toursphere.event.TourismEventRepository;
import com.toursphere.guide.Guide;
import com.toursphere.guide.GuideRepository;
import com.toursphere.itinerary.ItineraryRepository;
import com.toursphere.security.CurrentUser;
import com.toursphere.user.Role;
import com.toursphere.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ReservationRepository reservationRepository;
    private final BookingRequestRepository bookingRequestRepository;
    private final PaymentTransactionRepository paymentRepository;
    private final TourismBusinessRepository businessRepository;
    private final DestinationRepository destinationRepository;
    private final GuideRepository guideRepository;
    private final TourismEventRepository eventRepository;
    private final ActivityRepository activityRepository;
    private final AccommodationRepository accommodationRepository;
    private final ItineraryRepository itineraryRepository;
    private final EventService eventService;
    private final PaymentGateway paymentGateway;
    private final CurrentUser currentUser;

    public BookingService(ReservationRepository reservationRepository,
                          BookingRequestRepository bookingRequestRepository,
                          PaymentTransactionRepository paymentRepository,
                          TourismBusinessRepository businessRepository,
                          DestinationRepository destinationRepository,
                          GuideRepository guideRepository,
                          TourismEventRepository eventRepository,
                          ActivityRepository activityRepository,
                          AccommodationRepository accommodationRepository,
                          ItineraryRepository itineraryRepository,
                          EventService eventService,
                          PaymentGateway paymentGateway,
                          CurrentUser currentUser) {
        this.reservationRepository = reservationRepository;
        this.bookingRequestRepository = bookingRequestRepository;
        this.paymentRepository = paymentRepository;
        this.businessRepository = businessRepository;
        this.destinationRepository = destinationRepository;
        this.guideRepository = guideRepository;
        this.eventRepository = eventRepository;
        this.activityRepository = activityRepository;
        this.accommodationRepository = accommodationRepository;
        this.itineraryRepository = itineraryRepository;
        this.eventService = eventService;
        this.paymentGateway = paymentGateway;
        this.currentUser = currentUser;
    }

    @Transactional
    public BookingDtos.ReservationDto create(BookingDtos.CreateReservationRequest request) {
        User user = currentUser.require();
        Reservation.ReservationBuilder builder = Reservation.builder()
                .user(user)
                .type(request.type())
                .guests(request.guests())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .notes(request.notes())
                .status(ReservationStatus.PENDING);

        TourismBusiness business = null;
        Destination destination = null;
        BigDecimal amount = null;
        String currency = request.currency();

        switch (request.type()) {
            case EVENT -> {
                TourismEvent event = eventRepository.findById(required(request.eventId(), "eventId"))
                        .orElseThrow(() -> new ResourceNotFoundException("TourismEvent", request.eventId()));
                builder.event(event);
                business = event.getOrganizer();
                destination = event.getDestination();
                if (request.startDate() == null) {
                    builder.startDate(event.getStartDate());
                }
                eventService.reserveSeats(event.getId(), request.guests());
                amount = multiply(event.getTicketPrice(), request.guests());
                currency = currency != null ? currency : event.getCurrency();
            }
            case ACTIVITY -> {
                Activity activity = activityRepository.findById(required(request.activityId(), "activityId"))
                        .orElseThrow(() -> new ResourceNotFoundException("Activity", request.activityId()));
                builder.activity(activity);
                business = activity.getBusiness();
                destination = activity.getDestination();
                amount = multiply(activity.getPriceAmount(), request.guests());
                currency = currency != null ? currency : activity.getCurrency();
            }
            case GUIDE -> {
                Guide guide = guideRepository.findById(required(request.guideId(), "guideId"))
                        .orElseThrow(() -> new ResourceNotFoundException("Guide", request.guideId()));
                builder.guide(guide);
                destination = guide.getDestination();
                amount = multiply(guide.getHourlyRate(), request.guests());
                currency = currency != null ? currency : guide.getCurrency();
            }
            case ACCOMMODATION -> {
                Accommodation accommodation = accommodationRepository.findById(required(request.accommodationId(), "accommodationId"))
                        .orElseThrow(() -> new ResourceNotFoundException("Accommodation", request.accommodationId()));
                business = accommodation.getBusiness();
                long nights = nights(request.startDate(), request.endDate());
                amount = multiply(accommodation.getPricePerNight(), (int) nights);
                currency = currency != null ? currency : accommodation.getCurrency();
            }
            case TOUR -> {
                amount = BigDecimal.ZERO;
            }
            default -> amount = BigDecimal.ZERO;
        }

        if (request.businessId() != null) {
            business = businessRepository.findById(request.businessId())
                    .orElseThrow(() -> new ResourceNotFoundException("TourismBusiness", request.businessId()));
        }
        if (request.destinationId() != null) {
            destination = destinationRepository.findById(request.destinationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId()));
        }
        if (request.itineraryId() != null) {
            builder.itinerary(itineraryRepository.findById(request.itineraryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Itinerary", request.itineraryId())));
        }
        if (request.totalAmount() != null) {
            amount = request.totalAmount();
        }
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }

        builder.business(business).destination(destination)
                .totalAmount(amount)
                .currency(currency == null ? "USD" : currency)
                .confirmationCode(generateConfirmationCode());

        boolean free = amount.compareTo(BigDecimal.ZERO) <= 0;
        builder.status(free ? ReservationStatus.CONFIRMED : ReservationStatus.PENDING);

        Reservation reservation = builder.build();
        reservationRepository.save(reservation);

        PaymentGateway.PaymentResult result = paymentGateway.process(new PaymentGateway.PaymentRequest(
                amount, reservation.getCurrency(), reservation.getConfirmationCode(),
                "Reservation " + reservation.getType()));
        PaymentTransaction payment = PaymentTransaction.builder()
                .reservation(reservation)
                .provider(result.provider())
                .status(result.status())
                .amount(amount)
                .currency(reservation.getCurrency())
                .providerReference(result.reference())
                .message(result.message())
                .build();
        paymentRepository.save(payment);

        return toDto(reservation);
    }

    @Transactional(readOnly = true)
    public List<BookingDtos.ReservationDto> listMine() {
        return reservationRepository.findByUserIdOrderByCreatedAtDesc(currentUser.id())
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public BookingDtos.ReservationDto get(Long id) {
        Reservation reservation = load(id);
        assertViewAccess(reservation);
        return toDto(reservation);
    }

    @Transactional(readOnly = true)
    public List<BookingDtos.ReservationDto> listForBusiness(Long businessId) {
        assertBusinessOwnerOrAdmin(businessId);
        return reservationRepository.findByBusinessIdOrderByCreatedAtDesc(businessId)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public BookingDtos.ReservationDto confirm(Long id) {
        Reservation reservation = load(id);
        User user = currentUser.require();
        boolean admin = user.getRoles().contains(Role.ADMIN)
                || user.getRoles().contains(Role.TOURISM_AUTHORITY);
        boolean owner = reservation.getBusiness() != null && reservation.getBusiness().getOwner() != null
                && reservation.getBusiness().getOwner().getId().equals(user.getId());
        if (!admin && !owner) {
            throw new ForbiddenOperationException("Only the business owner or authority can confirm this reservation");
        }
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Cancelled reservations cannot be confirmed");
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        paymentRepository.findByReservationIdOrderByCreatedAtDesc(id).stream()
                .filter(p -> p.getStatus() == PaymentStatus.PENDING_OFFLINE)
                .findFirst()
                .ifPresent(p -> {
                    p.setStatus(PaymentStatus.CAPTURED);
                    p.setMessage("Manually confirmed after offline settlement by the operator.");
                });
        return toDto(reservation);
    }

    @Transactional
    public BookingDtos.ReservationDto cancel(Long id, String reason) {
        Reservation reservation = load(id);
        User user = currentUser.require();
        boolean admin = user.getRoles().contains(Role.ADMIN)
                || user.getRoles().contains(Role.TOURISM_AUTHORITY);
        boolean owner = reservation.getUser().getId().equals(user.getId());
        if (!admin && !owner) {
            throw new ForbiddenOperationException("You do not have permission to cancel this reservation");
        }
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            return toDto(reservation);
        }
        if (reservation.getType() == ReservationType.EVENT && reservation.getEvent() != null) {
            eventService.releaseSeats(reservation.getEvent().getId(), reservation.getGuests());
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancellationReason(reason);
        paymentRepository.findByReservationIdOrderByCreatedAtDesc(id).stream()
                .filter(p -> p.getStatus() == PaymentStatus.PENDING_OFFLINE
                        || p.getStatus() == PaymentStatus.CAPTURED)
                .findFirst()
                .ifPresent(p -> {
                    p.setStatus(p.getStatus() == PaymentStatus.CAPTURED
                            ? PaymentStatus.REFUNDED : PaymentStatus.CANCELLED);
                    p.setMessage("Reservation cancelled: " + (reason == null ? "no reason provided" : reason));
                });
        return toDto(reservation);
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return reservationRepository.count();
    }

    @Transactional(readOnly = true)
    public long countByStatus(ReservationStatus status) {
        return reservationRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public BigDecimal confirmedRevenue() {
        return reservationRepository.sumConfirmedRevenue();
    }

    @Transactional(readOnly = true)
    public List<BookingDtos.ReservationDto> recent() {
        return reservationRepository.findTop10ByOrderByCreatedAtDesc()
                .stream().map(this::toDto).toList();
    }

    // ---- Booking requests ----

    @Transactional
    public BookingDtos.BookingRequestDto createRequest(BookingDtos.CreateBookingRequestRequest request) {
        User user = currentUser.require();
        TourismBusiness business = businessRepository.findById(request.businessId())
                .orElseThrow(() -> new ResourceNotFoundException("TourismBusiness", request.businessId()));
        BookingRequest bookingRequest = BookingRequest.builder()
                .user(user)
                .business(business)
                .message(request.message())
                .desiredDate(request.desiredDate())
                .partySize(request.partySize())
                .budget(request.budget())
                .status(BookingRequestStatus.NEW)
                .build();
        bookingRequestRepository.save(bookingRequest);
        return toRequestDto(bookingRequest);
    }

    @Transactional(readOnly = true)
    public List<BookingDtos.BookingRequestDto> myRequests() {
        return bookingRequestRepository.findByUserIdOrderByCreatedAtDesc(currentUser.id())
                .stream().map(this::toRequestDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingDtos.BookingRequestDto> requestsForBusiness(Long businessId) {
        assertBusinessOwnerOrAdmin(businessId);
        return bookingRequestRepository.findByBusinessIdOrderByCreatedAtDesc(businessId)
                .stream().map(this::toRequestDto).toList();
    }

    @Transactional
    public BookingDtos.BookingRequestDto respondToRequest(Long requestId, BookingDtos.RespondBookingRequest response) {
        BookingRequest bookingRequest = bookingRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("BookingRequest", requestId));
        if (bookingRequest.getBusiness() != null) {
            assertBusinessOwnerOrAdmin(bookingRequest.getBusiness().getId());
        }
        bookingRequest.setStatus(response.status());
        bookingRequest.setResponseMessage(response.responseMessage());
        return toRequestDto(bookingRequest);
    }

    private void assertViewAccess(Reservation reservation) {
        User user = currentUser.require();
        boolean admin = user.getRoles().contains(Role.ADMIN)
                || user.getRoles().contains(Role.TOURISM_AUTHORITY);
        boolean owner = reservation.getUser().getId().equals(user.getId());
        boolean businessOwner = reservation.getBusiness() != null
                && reservation.getBusiness().getOwner() != null
                && reservation.getBusiness().getOwner().getId().equals(user.getId());
        if (!admin && !owner && !businessOwner) {
            throw new ForbiddenOperationException("You do not have access to this reservation");
        }
    }

    private void assertBusinessOwnerOrAdmin(Long businessId) {
        User user = currentUser.require();
        boolean admin = user.getRoles().contains(Role.ADMIN)
                || user.getRoles().contains(Role.TOURISM_AUTHORITY);
        if (admin) {
            return;
        }
        TourismBusiness business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("TourismBusiness", businessId));
        if (business.getOwner() == null || !business.getOwner().getId().equals(user.getId())) {
            throw new ForbiddenOperationException("You do not own this business");
        }
    }

    private Reservation load(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private Long required(Long value, String field) {
        if (value == null) {
            throw new BadRequestException(field + " is required for this reservation type");
        }
        return value;
    }

    private BigDecimal multiply(BigDecimal price, int quantity) {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(Math.max(quantity, 1)));
    }

    private long nights(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) {
            return 1;
        }
        long days = ChronoUnit.DAYS.between(start, end);
        return Math.max(days, 1);
    }

    private String generateConfirmationCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder("TS-");
            for (int i = 0; i < 8; i++) {
                sb.append(CODE_ALPHABET.charAt(RANDOM.nextInt(CODE_ALPHABET.length())));
            }
            code = sb.toString();
        } while (reservationRepository.existsByConfirmationCode(code));
        return code;
    }

    private BookingDtos.ReservationDto toDto(Reservation r) {
        List<PaymentTransaction> payments = paymentRepository.findByReservationIdOrderByCreatedAtDesc(r.getId());
        List<BookingDtos.PaymentDto> paymentDtos = payments.stream()
                .map(p -> new BookingDtos.PaymentDto(p.getId(), p.getProvider(), p.getStatus(),
                        p.getAmount(), p.getCurrency(), p.getProviderReference(), p.getMessage()))
                .toList();
        PaymentTransaction latest = payments.isEmpty() ? null : payments.get(0);
        return new BookingDtos.ReservationDto(
                r.getId(), r.getType(), r.getStatus(), r.getConfirmationCode(),
                r.getBusiness() != null ? r.getBusiness().getId() : null,
                r.getBusiness() != null ? r.getBusiness().getName() : null,
                r.getDestination() != null ? r.getDestination().getId() : null,
                r.getDestination() != null ? r.getDestination().getName() : null,
                r.getGuide() != null ? r.getGuide().getId() : null,
                r.getGuide() != null ? r.getGuide().getDisplayName() : null,
                r.getEvent() != null ? r.getEvent().getId() : null,
                r.getEvent() != null ? r.getEvent().getName() : null,
                r.getActivity() != null ? r.getActivity().getId() : null,
                r.getActivity() != null ? r.getActivity().getName() : null,
                r.getItinerary() != null ? r.getItinerary().getId() : null,
                r.getStartDate(), r.getEndDate(), r.getGuests(), r.getTotalAmount(), r.getCurrency(),
                r.getNotes(), r.getCancellationReason(), r.getCreatedAt(),
                latest != null ? latest.getStatus() : PaymentStatus.NOT_REQUIRED,
                latest != null ? latest.getMessage() : null,
                paymentDtos);
    }

    private BookingDtos.BookingRequestDto toRequestDto(BookingRequest br) {
        return new BookingDtos.BookingRequestDto(
                br.getId(),
                br.getBusiness() != null ? br.getBusiness().getId() : null,
                br.getBusiness() != null ? br.getBusiness().getName() : null,
                br.getMessage(), br.getDesiredDate(), br.getPartySize(), br.getBudget(),
                br.getStatus(), br.getResponseMessage(), br.getCreatedAt());
    }
}
