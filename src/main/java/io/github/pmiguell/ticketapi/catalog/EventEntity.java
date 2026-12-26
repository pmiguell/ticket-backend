package io.github.pmiguell.ticketapi.catalog;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String title;
    private String description;
    private Instant startsAt;
    private BigDecimal price;
    private UUID organizerId;

    @Builder
    public EventEntity(String title, String description, Instant startsAt, BigDecimal price, UUID organizerId) {
        this.title = title;
        this.description = description;
        this.startsAt = startsAt;
        this.price = price;
        this.organizerId = organizerId;
    }
}
