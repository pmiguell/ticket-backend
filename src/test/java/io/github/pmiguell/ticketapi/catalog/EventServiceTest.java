package io.github.pmiguell.ticketapi.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("EventService")
class EventServiceTest {

    private static final UUID ORGANIZER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID EVENT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID OTHER_EVENT_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private static final String TITLE = "Saturday Night Show";
    private static final String DESCRIPTION = "Live music";
    private static final Instant STARTS_AT = Instant.parse("2027-03-20T23:00:00Z");
    private static final BigDecimal PRICE = new BigDecimal("80.00");

    @Mock
    private EventRepository eventRepository;

    private EventService service;

    @BeforeEach
    void setUp() {
        service = new EventService(eventRepository);
    }

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("saves an event built from the request and the organizer id")
        void savesEventFromRequest() {
            when(eventRepository.save(any(EventEntity.class)))
                    .thenReturn(storedEvent(EVENT_ID, TITLE, DESCRIPTION));

            service.create(new CreateEventRequest(TITLE, DESCRIPTION, STARTS_AT, PRICE), ORGANIZER_ID);

            ArgumentCaptor<EventEntity> captor = ArgumentCaptor.forClass(EventEntity.class);
            verify(eventRepository).save(captor.capture());
            verifyNoMoreInteractions(eventRepository);
            assertThat(captor.getValue())
                    .usingRecursiveComparison()
                    .isEqualTo(new EventEntity(TITLE, DESCRIPTION, STARTS_AT, PRICE, ORGANIZER_ID));
        }

        @Test
        @DisplayName("responds with the event returned by the repository, including its generated id")
        void respondsWithPersistedEvent() {
            when(eventRepository.save(any(EventEntity.class)))
                    .thenReturn(storedEvent(EVENT_ID, TITLE, DESCRIPTION));

            EventResponse response = service.create(
                    new CreateEventRequest(TITLE, DESCRIPTION, STARTS_AT, PRICE), ORGANIZER_ID);

            assertThat(response)
                    .isEqualTo(new EventResponse(EVENT_ID, TITLE, DESCRIPTION, STARTS_AT, PRICE));
        }

        @Test
        @DisplayName("keeps a missing description empty")
        void keepsMissingDescriptionEmpty() {
            when(eventRepository.save(any(EventEntity.class)))
                    .thenReturn(storedEvent(EVENT_ID, TITLE, null));

            EventResponse response = service.create(
                    new CreateEventRequest(TITLE, null, STARTS_AT, PRICE), ORGANIZER_ID);

            ArgumentCaptor<EventEntity> captor = ArgumentCaptor.forClass(EventEntity.class);
            verify(eventRepository).save(captor.capture());
            assertThat(captor.getValue().getDescription()).isNull();
            assertThat(response.description()).isNull();
        }

        @Test
        @DisplayName("does not swallow repository failures")
        void propagatesRepositoryFailure() {
            when(eventRepository.save(any(EventEntity.class)))
                    .thenThrow(new DataIntegrityViolationException("organizer does not exist"));

            assertThatThrownBy(() -> service.create(
                    new CreateEventRequest(TITLE, DESCRIPTION, STARTS_AT, PRICE), ORGANIZER_ID))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Nested
    @DisplayName("list")
    class ListEvents {

        @Test
        @DisplayName("returns an empty list when there are no events")
        void returnsEmptyList() {
            when(eventRepository.findAll()).thenReturn(List.of());

            assertThat(service.list()).isEmpty();
        }

        @Test
        @DisplayName("maps every stored event, keeping the repository order")
        void mapsEveryEvent() {
            when(eventRepository.findAll()).thenReturn(List.of(
                    storedEvent(EVENT_ID, "Event A", DESCRIPTION),
                    storedEvent(OTHER_EVENT_ID, "Event B", null)));

            assertThat(service.list()).containsExactly(
                    new EventResponse(EVENT_ID, "Event A", DESCRIPTION, STARTS_AT, PRICE),
                    new EventResponse(OTHER_EVENT_ID, "Event B", null, STARTS_AT, PRICE));
        }

        @Test
        @DisplayName("only reads from the repository")
        void onlyReads() {
            when(eventRepository.findAll()).thenReturn(List.of());

            service.list();

            verify(eventRepository).findAll();
            verifyNoMoreInteractions(eventRepository);
        }
    }

    private static EventEntity storedEvent(UUID id, String title, String description) {
        EventEntity event = new EventEntity(title, description, STARTS_AT, PRICE, ORGANIZER_ID);
        ReflectionTestUtils.setField(event, "id", id);
        return event;
    }
}