package com.toursphere.event;

import com.toursphere.business.TourismBusinessRepository;
import com.toursphere.common.exception.BadRequestException;
import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.destination.DestinationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EventService {

    private final TourismEventRepository eventRepository;
    private final DestinationRepository destinationRepository;
    private final TourismBusinessRepository businessRepository;

    public EventService(TourismEventRepository eventRepository,
                        DestinationRepository destinationRepository,
                        TourismBusinessRepository businessRepository) {
        this.eventRepository = eventRepository;
        this.destinationRepository = destinationRepository;
        this.businessRepository = businessRepository;
    }

    @Transactional(readOnly = true)
    public List<EventDtos.EventDto> search(EventStatus status, Long destinationId, String q) {
        return eventRepository.search(status, destinationId == null ? -1L : destinationId,
                        q == null ? "" : q.trim())
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<EventDtos.EventDto> upcoming() {
        return eventRepository.findUpcoming(LocalDate.now()).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public EventDtos.EventDto get(Long id) {
        return toDto(load(id));
    }

    @Transactional
    public EventDtos.EventDto create(EventDtos.CreateEventRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("Event end date must not be before start date");
        }
        TourismEvent event = TourismEvent.builder()
                .name(request.name().trim())
                .description(request.description())
                .destination(request.destinationId() == null ? null
                        : destinationRepository.findById(request.destinationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId())))
                .organizer(request.organizerId() == null ? null
                        : businessRepository.findById(request.organizerId())
                        .orElseThrow(() -> new ResourceNotFoundException("TourismBusiness", request.organizerId())))
                .venueName(request.venueName())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .capacity(request.capacity() == null ? 0 : request.capacity())
                .bookedCount(0)
                .ticketPrice(request.ticketPrice())
                .currency(request.currency() == null ? "USD" : request.currency())
                .category(request.category())
                .heroImageUrl(request.heroImageUrl())
                .status(Boolean.TRUE.equals(request.publish()) ? EventStatus.PUBLISHED : EventStatus.DRAFT)
                .build();
        eventRepository.save(event);
        return toDto(event);
    }

    @Transactional
    public EventDtos.EventDto updateStatus(Long id, EventStatus status) {
        TourismEvent event = load(id);
        event.setStatus(status);
        return toDto(event);
    }

    @Transactional
    public void reserveSeats(Long eventId, int seats) {
        TourismEvent event = load(eventId);
        int capacity = event.getCapacity() == null ? 0 : event.getCapacity();
        int booked = event.getBookedCount() == null ? 0 : event.getBookedCount();
        if (capacity > 0 && booked + seats > capacity) {
            throw new BadRequestException("Not enough seats available for this event");
        }
        event.setBookedCount(booked + seats);
    }

    @Transactional
    public void releaseSeats(Long eventId, int seats) {
        TourismEvent event = load(eventId);
        int booked = event.getBookedCount() == null ? 0 : event.getBookedCount();
        event.setBookedCount(Math.max(0, booked - seats));
    }

    @Transactional(readOnly = true)
    public long countPublished() {
        return eventRepository.countByStatus(EventStatus.PUBLISHED);
    }

    private TourismEvent load(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TourismEvent", id));
    }

    private EventDtos.EventDto toDto(TourismEvent e) {
        Integer capacity = e.getCapacity();
        Integer booked = e.getBookedCount();
        Integer available = capacity != null && capacity > 0
                ? Math.max(0, capacity - (booked == null ? 0 : booked)) : null;
        return new EventDtos.EventDto(
                e.getId(), e.getName(), e.getDescription(),
                e.getDestination() != null ? e.getDestination().getId() : null,
                e.getDestination() != null ? e.getDestination().getName() : null,
                e.getOrganizer() != null ? e.getOrganizer().getId() : null,
                e.getVenueName(), e.getLatitude(), e.getLongitude(), e.getStartDate(), e.getEndDate(),
                e.getStartTime(), e.getEndTime(), capacity, booked, available,
                e.getTicketPrice(), e.getCurrency(), e.getCategory(), e.getStatus(), e.getHeroImageUrl());
    }
}
