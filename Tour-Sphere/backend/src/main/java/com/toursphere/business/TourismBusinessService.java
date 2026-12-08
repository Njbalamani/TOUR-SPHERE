package com.toursphere.business;

import com.toursphere.common.dto.PageResponse;
import com.toursphere.common.exception.ForbiddenOperationException;
import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.security.CurrentUser;
import com.toursphere.user.Role;
import com.toursphere.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class TourismBusinessService {

    private final TourismBusinessRepository businessRepository;
    private final com.toursphere.business.BusinessServiceRepository serviceRepository;
    private final AccommodationRepository accommodationRepository;
    private final DestinationRepository destinationRepository;
    private final CurrentUser currentUser;

    public TourismBusinessService(TourismBusinessRepository businessRepository,
                                  com.toursphere.business.BusinessServiceRepository serviceRepository,
                                  AccommodationRepository accommodationRepository,
                                  DestinationRepository destinationRepository,
                                  CurrentUser currentUser) {
        this.businessRepository = businessRepository;
        this.serviceRepository = serviceRepository;
        this.accommodationRepository = accommodationRepository;
        this.destinationRepository = destinationRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public PageResponse<BusinessDtos.BusinessSummary> search(String q, BusinessType type,
                                                             Long destinationId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.ASC, "name"));
        Page<TourismBusiness> result = businessRepository.search(
                q == null ? "" : q.trim(), type, destinationId == null ? -1L : destinationId, pageable);
        return PageResponse.of(result, this::toSummary);
    }

    @Transactional(readOnly = true)
    public BusinessDtos.BusinessDetail get(Long id) {
        return toDetail(load(id));
    }

    @Transactional(readOnly = true)
    public List<BusinessDtos.BusinessSummary> mine() {
        return businessRepository.findByOwnerId(currentUser.id()).stream().map(this::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<BusinessDtos.BusinessSummary> topVerified() {
        return businessRepository.findTopVerified(PageRequest.of(0, 8)).stream().map(this::toSummary).toList();
    }

    @Transactional
    public BusinessDtos.BusinessDetail create(BusinessDtos.CreateBusinessRequest request) {
        User owner = currentUser.require();
        TourismBusiness business = TourismBusiness.builder()
                .owner(owner)
                .name(request.name().trim())
                .type(request.type())
                .description(request.description())
                .email(request.email())
                .phone(request.phone())
                .website(request.website())
                .address(request.address())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .destination(request.destinationId() == null ? null
                        : destinationRepository.findById(request.destinationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId())))
                .heroImageUrl(request.heroImageUrl())
                .verificationStatus(VerificationStatus.PENDING)
                .active(true)
                .build();
        businessRepository.save(business);
        return toDetail(business);
    }

    @Transactional
    public BusinessDtos.BusinessDetail update(Long id, BusinessDtos.CreateBusinessRequest request) {
        TourismBusiness business = load(id);
        assertOwnerOrAdmin(business);
        business.setName(request.name().trim());
        business.setType(request.type());
        business.setDescription(request.description());
        business.setEmail(request.email());
        business.setPhone(request.phone());
        business.setWebsite(request.website());
        business.setAddress(request.address());
        business.setLatitude(request.latitude());
        business.setLongitude(request.longitude());
        business.setHeroImageUrl(request.heroImageUrl());
        if (request.destinationId() != null) {
            business.setDestination(destinationRepository.findById(request.destinationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId())));
        }
        return toDetail(business);
    }

    @Transactional
    public BusinessDtos.ServiceDto addService(Long businessId, BusinessDtos.CreateServiceRequest request) {
        TourismBusiness business = load(businessId);
        assertOwnerOrAdmin(business);
        BusinessService service = BusinessService.builder()
                .business(business)
                .name(request.name().trim())
                .description(request.description())
                .category(request.category())
                .priceAmount(request.priceAmount())
                .currency(request.currency() == null ? "USD" : request.currency())
                .durationMinutes(request.durationMinutes())
                .capacity(request.capacity())
                .available(request.available() == null || request.available())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .imageUrl(request.imageUrl())
                .build();
        business.addService(service);
        businessRepository.save(business);
        return toService(service);
    }

    @Transactional
    public BusinessDtos.AccommodationDto addAccommodation(Long businessId,
                                                          BusinessDtos.CreateAccommodationRequest request) {
        TourismBusiness business = load(businessId);
        assertOwnerOrAdmin(business);
        Accommodation accommodation = Accommodation.builder()
                .business(business)
                .name(request.name().trim())
                .roomType(request.roomType())
                .maxGuests(request.maxGuests())
                .pricePerNight(request.pricePerNight())
                .currency(request.currency() == null ? "USD" : request.currency())
                .totalRooms(request.totalRooms())
                .amenities(request.amenities())
                .available(request.available() == null || request.available())
                .build();
        business.addAccommodation(accommodation);
        businessRepository.save(business);
        return toAccommodation(accommodation);
    }

    @Transactional
    public BusinessDtos.BusinessDetail verify(Long id, VerificationStatus status) {
        TourismBusiness business = load(id);
        business.setVerificationStatus(status);
        if (status == VerificationStatus.VERIFIED) {
            business.setVerifiedAt(Instant.now());
        }
        return toDetail(business);
    }

    @Transactional(readOnly = true)
    public List<BusinessDtos.ServiceDto> services(Long businessId) {
        return serviceRepository.findByBusinessIdAndAvailableTrue(businessId).stream()
                .sorted(Comparator.comparing(BusinessService::getName))
                .map(this::toService).toList();
    }

    @Transactional(readOnly = true)
    public long countActive() {
        return businessRepository.countByActiveTrue();
    }

    private TourismBusiness load(Long id) {
        return businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TourismBusiness", id));
    }

    private void assertOwnerOrAdmin(TourismBusiness business) {
        User user = currentUser.require();
        boolean admin = user.getRoles().contains(Role.ADMIN)
                || user.getRoles().contains(Role.TOURISM_AUTHORITY);
        boolean owner = business.getOwner() != null && business.getOwner().getId().equals(user.getId());
        if (!admin && !owner) {
            throw new ForbiddenOperationException("You do not have permission to modify this business");
        }
    }

    private BusinessDtos.BusinessSummary toSummary(TourismBusiness b) {
        return new BusinessDtos.BusinessSummary(b.getId(), b.getName(), b.getType(), b.getDescription(),
                b.getAddress(), b.getDestination() != null ? b.getDestination().getRegion() : null,
                b.getLatitude(), b.getLongitude(), b.getHeroImageUrl(), b.getVerificationStatus(),
                b.getAverageRating(), b.getRatingCount(), b.isActive());
    }

    private BusinessDtos.BusinessDetail toDetail(TourismBusiness b) {
        List<BusinessDtos.ServiceDto> services = b.getServices().stream()
                .sorted(Comparator.comparing(BusinessService::getName))
                .map(this::toService).toList();
        List<BusinessDtos.AccommodationDto> accommodations = b.getAccommodations().stream()
                .sorted(Comparator.comparing(Accommodation::getName))
                .map(this::toAccommodation).toList();
        return new BusinessDtos.BusinessDetail(b.getId(), b.getName(), b.getType(), b.getDescription(),
                b.getEmail(), b.getPhone(), b.getWebsite(), b.getAddress(),
                b.getDestination() != null ? b.getDestination().getRegion() : null,
                b.getLatitude(), b.getLongitude(),
                b.getDestination() != null ? b.getDestination().getId() : null,
                b.getDestination() != null ? b.getDestination().getName() : null,
                b.getHeroImageUrl(), b.getVerificationStatus(), b.getVerifiedAt(),
                b.getAverageRating(), b.getRatingCount(), b.isActive(), services, accommodations);
    }

    private BusinessDtos.ServiceDto toService(BusinessService s) {
        return new BusinessDtos.ServiceDto(s.getId(), s.getName(), s.getDescription(), s.getCategory(),
                s.getPriceAmount(), s.getCurrency(), s.getDurationMinutes(), s.getCapacity(),
                s.isAvailable(), s.getLatitude(), s.getLongitude(), s.getImageUrl());
    }

    private BusinessDtos.AccommodationDto toAccommodation(Accommodation a) {
        return new BusinessDtos.AccommodationDto(a.getId(), a.getName(), a.getRoomType(), a.getMaxGuests(),
                a.getPricePerNight(), a.getCurrency(), a.getTotalRooms(), a.getAmenities(), a.isAvailable());
    }
}
