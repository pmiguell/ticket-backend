package io.github.pmiguell.ticketapi.catalog;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateEventRequest(@NotBlank
                                 @Size(max = 150)
                                 String title,
                                 @Size(max = 2000)
                                 String description,
                                 @NotNull
                                 @Future
                                 Instant startsAt,
                                 @NotNull
                                 @PositiveOrZero
                                 @Digits(integer = 8, fraction = 2)
                                 BigDecimal price) {
}
