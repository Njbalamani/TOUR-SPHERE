package com.toursphere.itinerary;

import com.toursphere.common.exception.ForbiddenOperationException;
import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.security.CurrentUser;
import com.toursphere.user.Role;
import com.toursphere.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ItineraryService {

    private static final Comparator<ItineraryItem> ITEM_ORDER =
            Comparator.comparing(ItineraryItem::getDayNumber)
                    .thenComparing(item -> item.getSortOrder() == null ? 0 : item.getSortOrder())
                    .thenComparing(item -> item.getStartTime() == null ? LocalTime.MAX : item.getStartTime());

    private final ItineraryRepository itineraryRepository;
    private final DestinationRepository destinationRepository;
    private final RoutingService routingService;
    private final CurrentUser currentUser;

    public ItineraryService(ItineraryRepository itineraryRepository,
                            DestinationRepository destinationRepository,
                            RoutingService routingService,
                            CurrentUser currentUser) {
        this.itineraryRepository = itineraryRepository;
        this.destinationRepository = destinationRepository;
        this.routingService = routingService;
        this.currentUser = currentUser;
    }

    @Transactional
    public ItineraryDtos.ItineraryDetail create(ItineraryDtos.CreateItineraryRequest request) {
        User user = currentUser.require();
        Itinerary itinerary = Itinerary.builder()
                .user(user)
                .title(request.title().trim())
                .destination(request.destinationId() == null ? null
                        : destinationRepository.findById(request.destinationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId())))
                .startDate(request.startDate())
                .endDate(request.endDate())
                .notes(request.notes())
                .status(ItineraryStatus.DRAFT)
                .build();
        itineraryRepository.save(itinerary);
        return toDetail(itinerary);
    }

    @Transactional(readOnly = true)
    public List<ItineraryDtos.ItinerarySummary> listMine() {
        return itineraryRepository.findByUserIdOrderByCreatedAtDesc(currentUser.id())
                .stream().map(this::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public ItineraryDtos.ItineraryDetail get(Long id) {
        Itinerary itinerary = load(id);
        assertOwnerOrAdmin(itinerary);
        return toDetail(itinerary);
    }

    @Transactional(readOnly = true)
    public ItineraryDtos.ItineraryDetail getByShareToken(String token) {
        Itinerary itinerary = itineraryRepository.findByShareToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Shared itinerary not found"));
        if (!itinerary.isShared()) {
            throw new ResourceNotFoundException("Shared itinerary not found");
        }
        return toDetail(itinerary);
    }

    @Transactional
    public ItineraryDtos.ItineraryDetail addItem(Long id, ItineraryDtos.AddItemRequest request) {
        Itinerary itinerary = load(id);
        assertOwnerOrAdmin(itinerary);
        ItineraryItem item = ItineraryItem.builder()
                .itinerary(itinerary)
                .dayNumber(request.dayNumber())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .type(request.type())
                .refId(request.refId())
                .title(request.title().trim())
                .notes(request.notes())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .estimatedCost(request.estimatedCost() == null ? BigDecimal.ZERO : request.estimatedCost())
                .sortOrder(itinerary.getItems().size())
                .build();
        itinerary.addItem(item);
        recompute(itinerary);
        return toDetail(itinerary);
    }

    @Transactional
    public ItineraryDtos.ItineraryDetail removeItem(Long id, Long itemId) {
        Itinerary itinerary = load(id);
        assertOwnerOrAdmin(itinerary);
        itinerary.getItems().removeIf(i -> i.getId().equals(itemId));
        recompute(itinerary);
        return toDetail(itinerary);
    }

    @Transactional
    public ItineraryDtos.ShareResponse share(Long id) {
        Itinerary itinerary = load(id);
        assertOwnerOrAdmin(itinerary);
        if (itinerary.getShareToken() == null) {
            itinerary.setShareToken(UUID.randomUUID().toString().replace("-", ""));
        }
        itinerary.setShared(true);
        return new ItineraryDtos.ShareResponse(itinerary.getId(), true, itinerary.getShareToken());
    }

    @Transactional
    public ItineraryDtos.ShareResponse unshare(Long id) {
        Itinerary itinerary = load(id);
        assertOwnerOrAdmin(itinerary);
        itinerary.setShared(false);
        return new ItineraryDtos.ShareResponse(itinerary.getId(), false, itinerary.getShareToken());
    }

    @Transactional(readOnly = true)
    public String exportText(Long id) {
        Itinerary itinerary = load(id);
        assertOwnerOrAdmin(itinerary);
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(itinerary.getTitle()).append("\n\n");
        sb.append("Dates: ").append(itinerary.getStartDate()).append(" -> ").append(itinerary.getEndDate()).append("\n");
        sb.append("Estimated budget: ").append(itinerary.getTotalBudget()).append("\n");
        sb.append("Estimated distance: ").append(itinerary.getEstimatedDistanceKm()).append(" km")
                .append(itinerary.isDistanceApproximate() ? " (approximate)" : "").append("\n\n");
        List<ItineraryItem> items = new ArrayList<>(itinerary.getItems());
        items.sort(ITEM_ORDER);
        int currentDay = -1;
        for (ItineraryItem item : items) {
            if (item.getDayNumber() != currentDay) {
                currentDay = item.getDayNumber();
                sb.append("## Day ").append(currentDay).append("\n");
            }
            sb.append("- ").append(item.getStartTime() == null ? "" : item.getStartTime() + " ")
                    .append(item.getTitle());
            if (item.getEstimatedCost() != null) {
                sb.append(" (cost: ").append(item.getEstimatedCost()).append(")");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private void recompute(Itinerary itinerary) {
        List<ItineraryItem> items = new ArrayList<>(itinerary.getItems());
        items.sort(ITEM_ORDER);
        BigDecimal budget = BigDecimal.ZERO;
        double totalDistance = 0.0;
        boolean approximate = false;
        Double prevLat = null;
        Double prevLng = null;
        for (ItineraryItem item : items) {
            if (item.getEstimatedCost() != null) {
                budget = budget.add(item.getEstimatedCost());
            }
            if (item.getLatitude() != null && item.getLongitude() != null) {
                if (prevLat != null) {
                    RoutingService.RouteResult result = routingService.route(
                            List.of(new double[]{prevLat, prevLng},
                                    new double[]{item.getLatitude(), item.getLongitude()}));
                    item.setTravelDistanceKm(result.distanceKm());
                    totalDistance += result.distanceKm();
                    approximate = approximate || result.approximate();
                }
                prevLat = item.getLatitude();
                prevLng = item.getLongitude();
            }
        }
        itinerary.setTotalBudget(budget);
        itinerary.setEstimatedDistanceKm(com.toursphere.common.GeoUtils.round(totalDistance, 2));
        itinerary.setDistanceApproximate(approximate);
        if (!items.isEmpty() && itinerary.getStatus() == ItineraryStatus.DRAFT) {
            itinerary.setStatus(ItineraryStatus.PLANNED);
        }
    }

    private Itinerary load(Long id) {
        return itineraryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Itinerary", id));
    }

    private void assertOwnerOrAdmin(Itinerary itinerary) {
        User user = currentUser.require();
        boolean admin = user.getRoles().contains(Role.ADMIN);
        boolean owner = itinerary.getUser() != null && itinerary.getUser().getId().equals(user.getId());
        if (!admin && !owner) {
            throw new ForbiddenOperationException("You do not have access to this itinerary");
        }
    }

    private ItineraryDtos.ItinerarySummary toSummary(Itinerary it) {
        return new ItineraryDtos.ItinerarySummary(
                it.getId(), it.getTitle(),
                it.getDestination() != null ? it.getDestination().getName() : null,
                it.getStartDate(), it.getEndDate(), it.getTotalBudget(),
                it.getEstimatedDistanceKm(), it.isDistanceApproximate(), it.isShared(),
                it.getStatus(), it.getItems().size());
    }

    private ItineraryDtos.ItineraryDetail toDetail(Itinerary it) {
        List<ItineraryItem> sorted = new ArrayList<>(it.getItems());
        sorted.sort(ITEM_ORDER);
        List<ItineraryDtos.ItemDto> items = sorted.stream().map(this::toItem).toList();
        return new ItineraryDtos.ItineraryDetail(
                toSummary(it),
                it.getDestination() != null ? it.getDestination().getId() : null,
                it.getNotes(), it.getShareToken(), items);
    }

    private ItineraryDtos.ItemDto toItem(ItineraryItem item) {
        return new ItineraryDtos.ItemDto(item.getId(), item.getDayNumber(), item.getStartTime(),
                item.getEndTime(), item.getType(), item.getRefId(), item.getTitle(), item.getNotes(),
                item.getLatitude(), item.getLongitude(), item.getEstimatedCost(),
                item.getTravelDistanceKm(), item.getSortOrder());
    }
}
