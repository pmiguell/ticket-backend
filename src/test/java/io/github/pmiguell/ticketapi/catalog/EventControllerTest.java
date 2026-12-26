package io.github.pmiguell.ticketapi.catalog;

import com.jayway.jsonpath.JsonPath;
import io.github.pmiguell.ticketapi.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Import(TestcontainersConfiguration.class)
@Transactional
@DisplayName("Events")
class EventControllerTest {

    private static final String EVENTS_PATH = "/events";
    private static final UUID ORGANIZER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private static final int TITLE_MAX_LENGTH = 150;
    private static final int DESCRIPTION_MAX_LENGTH = 2000;

    private static final String VALID_TITLE = "Saturday Night Show";
    private static final String VALID_DESCRIPTION = "Live music";
    private static final BigDecimal VALID_PRICE = new BigDecimal("80.00");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void insertOrganizer() {
        jdbcTemplate.update("""
                INSERT INTO users (id, name, email, password_hash, role)
                VALUES (?, 'Test Admin', 'admin@test.com', 'hash', 'ADMIN')
                """, ORGANIZER_ID);
    }

    @Nested
    @DisplayName("POST /events")
    class CreateEvent {

        @Nested
        @DisplayName("with a valid payload")
        class WithValidPayload {

            @Test
            @DisplayName("responds 201 with the created event")
            void respondsWithCreatedEvent() throws Exception {
                postEvent(EventPayload.valid())
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.eventId").isNotEmpty())
                        .andExpect(jsonPath("$.title").value(VALID_TITLE))
                        .andExpect(jsonPath("$.description").value(VALID_DESCRIPTION))
                        .andExpect(jsonPath("$.price").value(80.0));
            }

            @Test
            @DisplayName("persists the event for the organizer")
            void persistsEvent() throws Exception {
                postEvent(EventPayload.valid()).andExpect(status().isCreated());

                assertThat(eventRepository.findAll()).singleElement().satisfies(event -> {
                    assertThat(event.getTitle()).isEqualTo(VALID_TITLE);
                    assertThat(event.getDescription()).isEqualTo(VALID_DESCRIPTION);
                    assertThat(event.getPrice()).isEqualByComparingTo(VALID_PRICE);
                    assertThat(event.getOrganizerId()).isEqualTo(ORGANIZER_ID);
                });
            }

            @Test
            @DisplayName("accepts a missing description")
            void acceptsMissingDescription() throws Exception {
                postEvent(EventPayload.valid().without("description"))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.description").doesNotExist());
            }

            @Test
            @DisplayName("accepts a free event")
            void acceptsFreeEvent() throws Exception {
                postEvent(EventPayload.valid().with("price", BigDecimal.ZERO))
                        .andExpect(status().isCreated());
            }

            @ParameterizedTest(name = "accepts {0}")
            @MethodSource("boundaryPayloads")
            @DisplayName("responds 201 at the validation limits")
            void acceptsBoundaryValues(String scenario, EventPayload payload) throws Exception {
                postEvent(payload).andExpect(status().isCreated());
            }

            static Stream<Arguments> boundaryPayloads() {
                return Stream.of(
                        Arguments.of("a title with exactly " + TITLE_MAX_LENGTH + " characters",
                                EventPayload.valid().with("title", "a".repeat(TITLE_MAX_LENGTH))),
                        Arguments.of("a description with exactly " + DESCRIPTION_MAX_LENGTH + " characters",
                                EventPayload.valid().with("description", "a".repeat(DESCRIPTION_MAX_LENGTH))),
                        Arguments.of("the highest allowed price",
                                EventPayload.valid().with("price", new BigDecimal("99999999.99"))),
                        Arguments.of("a price with a single decimal place",
                                EventPayload.valid().with("price", new BigDecimal("80.5")))
                );
            }
        }

        @Nested
        @DisplayName("with an invalid payload")
        class WithInvalidPayload {

            @ParameterizedTest(name = "rejects {0}")
            @MethodSource("invalidPayloads")
            @DisplayName("responds 400 and persists nothing")
            void rejectsPayload(String scenario, EventPayload payload) throws Exception {
                postEvent(payload).andExpect(status().isBadRequest());

                assertThat(eventRepository.count()).isZero();
            }

            static Stream<Arguments> invalidPayloads() {
                return Stream.of(
                        Arguments.of("a blank title",
                                EventPayload.valid().with("title", "   ")),
                        Arguments.of("a missing title",
                                EventPayload.valid().without("title")),
                        Arguments.of("a title longer than " + TITLE_MAX_LENGTH + " characters",
                                EventPayload.valid().with("title", "a".repeat(TITLE_MAX_LENGTH + 1))),
                        Arguments.of("a description longer than " + DESCRIPTION_MAX_LENGTH + " characters",
                                EventPayload.valid().with("description", "a".repeat(DESCRIPTION_MAX_LENGTH + 1))),
                        Arguments.of("a start date in the past",
                                EventPayload.valid().with("startsAt", Instant.now().minus(1, ChronoUnit.DAYS))),
                        Arguments.of("a missing start date",
                                EventPayload.valid().without("startsAt")),
                        Arguments.of("a negative price",
                                EventPayload.valid().with("price", new BigDecimal("-1"))),
                        Arguments.of("a missing price",
                                EventPayload.valid().without("price")),
                        Arguments.of("a price with more than two decimal places",
                                EventPayload.valid().with("price", new BigDecimal("80.555"))),
                        Arguments.of("a price with more than eight integer digits",
                                EventPayload.valid().with("price", new BigDecimal("100000000.00"))),
                        Arguments.of("a start date that is not a valid timestamp",
                                EventPayload.valid().with("startsAt", "not-a-date")),
                        Arguments.of("a price that is not a number",
                                EventPayload.valid().with("price", "abc"))
                );
            }
        }

        @Nested
        @DisplayName("with a malformed request")
        class WithMalformedRequest {

            @Test
            @DisplayName("responds 400 for an empty body")
            void respondsBadRequestForEmptyBody() throws Exception {
                postRaw("", MediaType.APPLICATION_JSON)
                        .andExpect(status().isBadRequest());
            }

            @Test
            @DisplayName("responds 400 for malformed JSON")
            void respondsBadRequestForMalformedJson() throws Exception {
                postRaw("{\"title\": ", MediaType.APPLICATION_JSON)
                        .andExpect(status().isBadRequest());
            }

            @Test
            @DisplayName("responds 415 for an unsupported content type")
            void respondsUnsupportedMediaType() throws Exception {
                postRaw(EventPayload.valid().toJson(), MediaType.TEXT_PLAIN)
                        .andExpect(status().isUnsupportedMediaType());
            }
        }
    }

    @Nested
    @DisplayName("GET /events")
    class ListEvents {

        @Test
        @DisplayName("returns an empty list when there are no events")
        void returnsEmptyList() throws Exception {
            mockMvc.perform(get(EVENTS_PATH))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        @DisplayName("returns every created event")
        void returnsAllEvents() throws Exception {
            createEvent(EventPayload.valid().with("title", "Event A"));
            createEvent(EventPayload.valid().with("title", "Event B"));

            mockMvc.perform(get(EVENTS_PATH))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[?(@.title == 'Event A')]").exists())
                    .andExpect(jsonPath("$[?(@.title == 'Event B')]").exists());
        }

        @Test
        @DisplayName("returns the details and the id given at creation")
        void returnsEventDetails() throws Exception {
            String createdBody = postEvent(EventPayload.valid())
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getContentAsString();
            String eventId = JsonPath.read(createdBody, "$.eventId");

            mockMvc.perform(get(EVENTS_PATH))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].eventId").value(eventId))
                    .andExpect(jsonPath("$[0].title").value(VALID_TITLE))
                    .andExpect(jsonPath("$[0].description").value(VALID_DESCRIPTION))
                    .andExpect(jsonPath("$[0].startsAt").isNotEmpty())
                    .andExpect(jsonPath("$[0].price").value(80.0));
        }
    }

    private ResultActions postEvent(EventPayload payload) throws Exception {
        return mockMvc.perform(post(EVENTS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload.toJson()));
    }

    private ResultActions postRaw(String body, MediaType contentType) throws Exception {
        return mockMvc.perform(post(EVENTS_PATH)
                .contentType(contentType)
                .content(body));
    }

    private void createEvent(EventPayload payload) throws Exception {
        postEvent(payload).andExpect(status().isCreated());
    }

    private static final class EventPayload {

        private final Map<String, Object> fields = new LinkedHashMap<>();

        static EventPayload valid() {
            return new EventPayload()
                    .with("title", VALID_TITLE)
                    .with("description", VALID_DESCRIPTION)
                    .with("startsAt", Instant.now().plus(30, ChronoUnit.DAYS))
                    .with("price", VALID_PRICE);
        }

        EventPayload with(String field, Object value) {
            fields.put(field, value);
            return this;
        }

        EventPayload without(String field) {
            fields.remove(field);
            return this;
        }

        String toJson() {
            return fields.entrySet().stream()
                    .map(entry -> "\"%s\":%s".formatted(entry.getKey(), render(entry.getValue())))
                    .collect(joining(",", "{", "}"));
        }

        private static String render(Object value) {
            return value instanceof Number ? value.toString() : "\"%s\"".formatted(value);
        }
    }
}