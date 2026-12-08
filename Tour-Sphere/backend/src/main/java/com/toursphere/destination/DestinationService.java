package com.toursphere.destination;

import com.toursphere.common.GeoUtils;
import com.toursphere.common.dto.PageResponse;
import com.toursphere.common.exception.BadRequestException;
import com.toursphere.common.exception.ConflictException;
import com.toursphere.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class DestinationService {

    private final DestinationRepository destinationRepository;
    private final DestinationCategoryRepository categoryRepository;
    private final String geoProvider;
    private final double defaultRadiusKm;

    public DestinationService(DestinationRepository destinationRepository,
                              DestinationCategoryRepository categoryRepository,
                              @Value("${toursphere.geo.provider:portable}") String geoProvider,
                              @Value("${toursphere.geo.default-radius-km:50}") double defaultRadiusKm) {
        this.destinationRepository = destinationRepository;
        this.categoryRepository = categoryRepository;
        this.geoProvider = geoProvider;
        this.defaultRadiusKm = defaultRadiusKm;
    }

    @Transactional(readOnly = true)
    public PageResponse<DestinationDtos.DestinationSummary> search(String q, Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.ASC, "name"));
        Page<Destination> result = destinationRepository.search(
                q == null ? "" : q.trim(),
                categoryId == null ? -1L : categoryId,
                pageable);
        return PageResponse.of(result, d -> toSummary(d, null));
    }

    @Transactional(readOnly = true)
    public DestinationDtos.DestinationDetail getBySlug(String slug) {
        Destination destination = destinationRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", slug));
        return toDetail(destination);
    }

    @Transactional(readOnly = true)
    public DestinationDtos.DestinationDetail getById(Long id) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", id));
        return toDetail(destination);
    }

    @Transactional(readOnly = true)
    public List<DestinationDtos.DestinationSummary> featured() {
        return destinationRepository.findTop6ByActiveTrueAndFeaturedTrueOrderByAverageRatingDesc()
                .stream().map(d -> toSummary(d, null)).toList();
    }

    @Transactional(readOnly = true)
    public List<DestinationDtos.NearbyResult> nearby(double lat, double lng, Double radiusKm) {
        validateCoordinates(lat, lng);
        double radius = (radiusKm == null || radiusKm <= 0) ? defaultRadiusKm : Math.min(radiusKm, 2000);
        List<Destination> candidates;
        if ("postgis".equalsIgnoreCase(geoProvider)) {
            List<Long> ids = destinationRepository.findIdsWithinPostgisRadius(lat, lng, radius * 1000.0);
            candidates = ids.isEmpty() ? List.of() : destinationRepository.findAllById(ids);
        } else {
            double[] box = GeoUtils.boundingBox(lat, lng, radius);
            candidates = destinationRepository.findWithinBoundingBox(box[0], box[1], box[2], box[3]);
        }
        return candidates.stream()
                .map(d -> {
                    double distance = GeoUtils.haversineKm(lat, lng, d.getLatitude(), d.getLongitude());
                    return new DestinationDtos.NearbyResult(
                            toSummary(d, GeoUtils.round(distance, 2)), GeoUtils.round(distance, 2));
                })
                .filter(r -> r.distanceKm() <= radius)
                .sorted(Comparator.comparingDouble(DestinationDtos.NearbyResult::distanceKm))
                .limit(50)
                .toList();
    }

    @Transactional
    public DestinationDtos.DestinationDetail create(DestinationDtos.CreateDestinationRequest request) {
        String slug = uniqueSlug(slugify(request.name()));
        DestinationCategory category = resolveCategory(request.categoryId());
        Destination destination = Destination.builder()
                .name(request.name().trim())
                .slug(slug)
                .summary(request.summary())
                .description(request.description())
                .history(request.history())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .address(request.address())
                .region(request.region())
                .country(request.country())
                .category(category)
                .heroImageUrl(request.heroImageUrl())
                .operatingHours(request.operatingHours())
                .accessibilityInfo(request.accessibilityInfo())
                .seasonalInfo(request.seasonalInfo())
                .bestSeason(request.bestSeason())
                .featured(Boolean.TRUE.equals(request.featured()))
                .active(true)
                .build();
        destinationRepository.save(destination);
        return toDetail(destination);
    }

    @Transactional
    public DestinationDtos.DestinationDetail update(Long id, DestinationDtos.CreateDestinationRequest request) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", id));
        destination.setName(request.name().trim());
        destination.setSummary(request.summary());
        destination.setDescription(request.description());
        destination.setHistory(request.history());
        destination.setLatitude(request.latitude());
        destination.setLongitude(request.longitude());
        destination.setAddress(request.address());
        destination.setRegion(request.region());
        destination.setCountry(request.country());
        destination.setCategory(resolveCategory(request.categoryId()));
        destination.setHeroImageUrl(request.heroImageUrl());
        destination.setOperatingHours(request.operatingHours());
        destination.setAccessibilityInfo(request.accessibilityInfo());
        destination.setSeasonalInfo(request.seasonalInfo());
        destination.setBestSeason(request.bestSeason());
        if (request.featured() != null) {
            destination.setFeatured(request.featured());
        }
        return toDetail(destination);
    }

    @Transactional
    public void deactivate(Long id) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", id));
        destination.setActive(false);
    }

    @Transactional
    public DestinationDtos.AttractionDto addAttraction(Long destinationId, DestinationDtos.AttractionDto request) {
        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", destinationId));
        Attraction attraction = Attraction.builder()
                .destination(destination)
                .name(request.name())
                .description(request.description())
                .category(request.category())
                .latitude(request.latitude() != null ? request.latitude() : destination.getLatitude())
                .longitude(request.longitude() != null ? request.longitude() : destination.getLongitude())
                .entryFee(request.entryFee() == null ? BigDecimal.ZERO : request.entryFee())
                .openingHours(request.openingHours())
                .familyFriendly(request.familyFriendly())
                .build();
        destination.addAttraction(attraction);
        destinationRepository.save(destination);
        return toAttraction(attraction);
    }

    @Transactional
    public DestinationDtos.ImageDto addImage(Long destinationId, DestinationDtos.ImageDto request) {
        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", destinationId));
        DestinationImage image = DestinationImage.builder()
                .destination(destination)
                .url(request.url())
                .caption(request.caption())
                .sortOrder(request.sortOrder() == null ? 0 : request.sortOrder())
                .build();
        destination.addImage(image);
        destinationRepository.save(destination);
        return new DestinationDtos.ImageDto(image.getId(), image.getUrl(), image.getCaption(), image.getSortOrder());
    }

    @Transactional(readOnly = true)
    public List<DestinationDtos.CategoryDto> categories() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(DestinationDtos.CategoryDto::from).toList();
    }

    @Transactional
    public DestinationDtos.CategoryDto createCategory(DestinationDtos.CategoryDto request) {
        String slug = request.slug() != null && !request.slug().isBlank()
                ? slugify(request.slug()) : slugify(request.name());
        if (categoryRepository.existsBySlug(slug)) {
            throw new ConflictException("Category slug already exists: " + slug);
        }
        DestinationCategory category = DestinationCategory.builder()
                .name(request.name().trim())
                .slug(slug)
                .description(request.description())
                .icon(request.icon())
                .build();
        categoryRepository.save(category);
        return DestinationDtos.CategoryDto.from(category);
    }

    @Transactional(readOnly = true)
    public long countActive() {
        return destinationRepository.countByActiveTrue();
    }

    private DestinationCategory resolveCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("DestinationCategory", categoryId));
    }

    private void validateCoordinates(double lat, double lng) {
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new BadRequestException("Invalid coordinates");
        }
    }

    private String uniqueSlug(String base) {
        String slug = base;
        int suffix = 1;
        while (destinationRepository.existsBySlug(slug)) {
            slug = base + "-" + suffix++;
        }
        return slug;
    }

    static String slugify(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }

    private DestinationDtos.DestinationSummary toSummary(Destination d, Double distanceKm) {
        return new DestinationDtos.DestinationSummary(
                d.getId(), d.getName(), d.getSlug(), d.getSummary(), d.getRegion(), d.getCountry(),
                d.getLatitude(), d.getLongitude(), d.getHeroImageUrl(),
                d.getCategory() != null ? d.getCategory().getName() : null,
                d.getBestSeason(), d.getAverageRating(), d.getRatingCount(), d.isFeatured(),
                d.isSampleData(), distanceKm);
    }

    private DestinationDtos.DestinationDetail toDetail(Destination d) {
        List<DestinationDtos.ImageDto> images = d.getImages().stream()
                .sorted(Comparator.comparing(DestinationImage::getSortOrder))
                .map(i -> new DestinationDtos.ImageDto(i.getId(), i.getUrl(), i.getCaption(), i.getSortOrder()))
                .toList();
        List<DestinationDtos.FacilityDto> facilities = d.getFacilities().stream()
                .map(f -> new DestinationDtos.FacilityDto(f.getId(), f.getName(), f.getType(),
                        f.getDescription(), f.isWheelchairAccessible()))
                .toList();
        List<DestinationDtos.AttractionDto> attractions = d.getAttractions().stream()
                .map(this::toAttraction)
                .toList();
        return new DestinationDtos.DestinationDetail(
                d.getId(), d.getName(), d.getSlug(), d.getSummary(), d.getDescription(), d.getHistory(),
                d.getLatitude(), d.getLongitude(), d.getAddress(), d.getRegion(), d.getCountry(),
                d.getCategory() != null ? DestinationDtos.CategoryDto.from(d.getCategory()) : null,
                d.getHeroImageUrl(), d.getOperatingHours(), d.getAccessibilityInfo(), d.getSeasonalInfo(),
                d.getBestSeason(), d.isActive(), d.isFeatured(), d.isSampleData(),
                d.getAverageRating(), d.getRatingCount(), images, facilities, attractions);
    }

    private DestinationDtos.AttractionDto toAttraction(Attraction a) {
        return new DestinationDtos.AttractionDto(a.getId(), a.getName(), a.getDescription(), a.getCategory(),
                a.getLatitude(), a.getLongitude(), a.getEntryFee(), a.getOpeningHours(), a.isFamilyFriendly());
    }
}
