package com.toursphere.review;

import com.toursphere.business.TourismBusiness;
import com.toursphere.business.TourismBusinessRepository;
import com.toursphere.common.exception.ConflictException;
import com.toursphere.common.exception.ForbiddenOperationException;
import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.destination.Destination;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.event.TourismEvent;
import com.toursphere.event.TourismEventRepository;
import com.toursphere.guide.Guide;
import com.toursphere.guide.GuideRepository;
import com.toursphere.security.CurrentUser;
import com.toursphere.user.Role;
import com.toursphere.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final DestinationRepository destinationRepository;
    private final TourismBusinessRepository businessRepository;
    private final GuideRepository guideRepository;
    private final TourismEventRepository eventRepository;
    private final CurrentUser currentUser;

    public ReviewService(ReviewRepository reviewRepository,
                         DestinationRepository destinationRepository,
                         TourismBusinessRepository businessRepository,
                         GuideRepository guideRepository,
                         TourismEventRepository eventRepository,
                         CurrentUser currentUser) {
        this.reviewRepository = reviewRepository;
        this.destinationRepository = destinationRepository;
        this.businessRepository = businessRepository;
        this.guideRepository = guideRepository;
        this.eventRepository = eventRepository;
        this.currentUser = currentUser;
    }

    @Transactional
    public ReviewDtos.ReviewDto create(ReviewDtos.CreateReviewRequest request) {
        User user = currentUser.require();
        validateTarget(request.targetType(), request.targetId());
        reviewRepository.findByUserIdAndTargetTypeAndTargetId(user.getId(), request.targetType(), request.targetId())
                .ifPresent(existing -> {
                    throw new ConflictException("You have already reviewed this item");
                });
        Review review = Review.builder()
                .user(user)
                .targetType(request.targetType())
                .targetId(request.targetId())
                .rating(request.rating())
                .title(request.title())
                .comment(request.comment())
                .build();
        reviewRepository.save(review);
        recomputeAggregate(request.targetType(), request.targetId());
        return toDto(review);
    }

    @Transactional
    public ReviewDtos.ReviewDto update(Long id, ReviewDtos.CreateReviewRequest request) {
        Review review = load(id);
        assertOwner(review);
        review.setRating(request.rating());
        review.setTitle(request.title());
        review.setComment(request.comment());
        recomputeAggregate(review.getTargetType(), review.getTargetId());
        return toDto(review);
    }

    @Transactional
    public void delete(Long id) {
        Review review = load(id);
        assertOwner(review);
        ReviewTargetType type = review.getTargetType();
        Long targetId = review.getTargetId();
        reviewRepository.delete(review);
        recomputeAggregate(type, targetId);
    }

    @Transactional(readOnly = true)
    public List<ReviewDtos.ReviewDto> byTarget(ReviewTargetType type, Long targetId) {
        return reviewRepository.findByTargetTypeAndTargetIdOrderByCreatedAtDesc(type, targetId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ReviewDtos.RatingSummary summary(ReviewTargetType type, Long targetId) {
        Double avg = reviewRepository.averageRating(type, targetId);
        long count = reviewRepository.countByTargetTypeAndTargetId(type, targetId);
        return new ReviewDtos.RatingSummary(avg == null ? 0.0 : Math.round(avg * 100.0) / 100.0, count);
    }

    @Transactional(readOnly = true)
    public List<ReviewDtos.ReviewDto> mine() {
        return reviewRepository.findByUserIdOrderByCreatedAtDesc(currentUser.id())
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return reviewRepository.countAllReviews();
    }

    private void validateTarget(ReviewTargetType type, Long targetId) {
        boolean exists = switch (type) {
            case DESTINATION -> destinationRepository.existsById(targetId);
            case BUSINESS -> businessRepository.existsById(targetId);
            case GUIDE -> guideRepository.existsById(targetId);
            case EVENT -> eventRepository.existsById(targetId);
        };
        if (!exists) {
            throw new ResourceNotFoundException(type + " not found: " + targetId);
        }
    }

    private void recomputeAggregate(ReviewTargetType type, Long targetId) {
        Double avgRaw = reviewRepository.averageRating(type, targetId);
        double avg = avgRaw == null ? 0.0 : Math.round(avgRaw * 100.0) / 100.0;
        int count = (int) reviewRepository.countByTargetTypeAndTargetId(type, targetId);
        switch (type) {
            case DESTINATION -> destinationRepository.findById(targetId).ifPresent((Destination d) -> {
                d.setAverageRating(avg);
                d.setRatingCount(count);
            });
            case BUSINESS -> businessRepository.findById(targetId).ifPresent((TourismBusiness b) -> {
                b.setAverageRating(avg);
                b.setRatingCount(count);
            });
            case GUIDE -> guideRepository.findById(targetId).ifPresent((Guide g) -> {
                g.setAverageRating(avg);
                g.setRatingCount(count);
            });
            case EVENT -> {
                // events do not maintain aggregate rating columns
            }
        }
    }

    private Review load(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", id));
    }

    private void assertOwner(Review review) {
        User user = currentUser.require();
        boolean admin = user.getRoles().contains(Role.ADMIN);
        if (!admin && !review.getUser().getId().equals(user.getId())) {
            throw new ForbiddenOperationException("You can only modify your own reviews");
        }
    }

    private ReviewDtos.ReviewDto toDto(Review r) {
        return new ReviewDtos.ReviewDto(r.getId(), r.getTargetType(), r.getTargetId(), r.getRating(),
                r.getTitle(), r.getComment(),
                r.getUser() != null ? r.getUser().getFullName() : "Anonymous",
                r.getCreatedAt());
    }
}
