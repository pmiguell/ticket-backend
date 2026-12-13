CREATE TABLE users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'CUSTOMER')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE events (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title        VARCHAR(150)   NOT NULL,
    description  TEXT,
    starts_at    TIMESTAMPTZ    NOT NULL,
    price        NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    organizer_id UUID           NOT NULL REFERENCES users (id)
);

CREATE TABLE seats (
    id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID        NOT NULL REFERENCES events (id),
    code     VARCHAR(10) NOT NULL,
    UNIQUE (event_id, code)
);

CREATE TABLE reservations (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID        NOT NULL REFERENCES users (id),
    seat_id    UUID        NOT NULL REFERENCES seats (id),
    status     VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'PAID', 'CANCELLED', 'EXPIRED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- only one active reservation per location
CREATE UNIQUE INDEX uq_active_reservation_per_seat
    ON reservations (seat_id)
    WHERE status IN ('PENDING', 'PAID');