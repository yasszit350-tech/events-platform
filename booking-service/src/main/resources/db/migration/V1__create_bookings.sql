CREATE TABLE bookings (
 id BIGSERIAL PRIMARY KEY,
 event_id BIGINT NOT NULL,
 customer_email VARCHAR(180) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_bookings_event_id ON bookings(event_id);
