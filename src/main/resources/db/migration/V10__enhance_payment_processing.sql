ALTER TABLE payments
    ADD COLUMN provider VARCHAR(30) NOT NULL DEFAULT 'RAZORPAY',
    ADD COLUMN attempt_number INT NOT NULL DEFAULT 1,
    ADD COLUMN refunded_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN gateway_refund_id VARCHAR(100);

CREATE INDEX idx_payments_gateway_payment
    ON payments(gateway_payment_id);

CREATE TABLE payment_webhook_events (
                                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        event_id VARCHAR(150) NOT NULL,
                                        event_type VARCHAR(100) NOT NULL,
                                        processed BOOLEAN NOT NULL DEFAULT FALSE,
                                        processed_at DATETIME(6),
                                        created_at DATETIME(6) NOT NULL,
                                        updated_at DATETIME(6) NOT NULL,
                                        version BIGINT NOT NULL DEFAULT 0,

                                        CONSTRAINT uk_payment_webhook_event_id UNIQUE (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE payment_refunds (
                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 payment_id BIGINT NOT NULL,
                                 gateway_refund_id VARCHAR(100) NOT NULL,
                                 amount DECIMAL(10,2) NOT NULL,
                                 status VARCHAR(30) NOT NULL,
                                 reason VARCHAR(255),

                                 created_at DATETIME(6) NOT NULL,
                                 updated_at DATETIME(6) NOT NULL,
                                 version BIGINT NOT NULL DEFAULT 0,

                                 CONSTRAINT uk_payment_refund_gateway_id UNIQUE (gateway_refund_id),
                                 CONSTRAINT fk_payment_refund_payment
                                     FOREIGN KEY (payment_id) REFERENCES payments(id),

                                 INDEX idx_payment_refund_payment (payment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;