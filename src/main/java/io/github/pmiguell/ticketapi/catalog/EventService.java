package io.github.pmiguell.ticketapi.catalog;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;

    public EventResponse create(CreateEventRequest request, UUID organizerId) {
        EventEntity eventEntity = EventEntity.builder()
                .title(request.title())
                .description(request.description())
                .startsAt(request.startsAt())
                .price(request.price())
                .organizerId(organizerId)
                .build();

        return toResponse(eventRepository.save(eventEntity));
    }

    public List<EventResponse> list() {
        return eventRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private EventResponse toResponse(EventEntity eventEntity) {
        return new EventResponse(eventEntity.getId(), eventEntity.getTitle(), eventEntity.getDescription(), eventEntity.getStartsAt(), eventEntity.getPrice());
    }

}
