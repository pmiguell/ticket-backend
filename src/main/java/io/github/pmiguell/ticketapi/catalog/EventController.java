package io.github.pmiguell.ticketapi.catalog;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private static final UUID TEST_ADMIN_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<List<EventResponse>> listAll() {
        return ResponseEntity.ok(eventService.list());
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(@Valid @RequestBody CreateEventRequest request) {
        EventResponse response = eventService.create(request, TEST_ADMIN_ID);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
