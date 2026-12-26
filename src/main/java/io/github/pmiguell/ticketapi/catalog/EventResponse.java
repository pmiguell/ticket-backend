package io.github.pmiguell.ticketapi.catalog;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record EventResponse(UUID eventId, String title, String description, Instant startsAt, BigDecimal price) {
}
