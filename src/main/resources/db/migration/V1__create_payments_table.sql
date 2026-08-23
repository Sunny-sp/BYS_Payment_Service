CREATE TABLE payments (
                          id BIGSERIAL PRIMARY KEY,

                          booking_id BIGINT NOT NULL,

                          user_id BIGINT NOT NULL,

                          amount NUMERIC(12, 2) NOT NULL,

                          status VARCHAR(20) NOT NULL,

                          transaction_id VARCHAR(100) UNIQUE,

                          created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                          updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_payments_booking_id
    ON payments (booking_id);

CREATE INDEX idx_payments_user_id
    ON payments (user_id);