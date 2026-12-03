
CREATE TABLE payments (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          order_id BIGINT NOT NULL,
                          gateway_order_id VARCHAR(100) NOT NULL,
                          gateway_payment_id VARCHAR(100),
                          amount DECIMAL(10,2) NOT NULL,
                          currency VARCHAR(3) NOT NULL DEFAULT 'INR',
                          status VARCHAR(20) NOT NULL,
                          failure_reason VARCHAR(500),
                          created_at DATETIME(6) NOT NULL,
                          updated_at DATETIME(6) NOT NULL,
                          version BIGINT NOT NULL DEFAULT 0,
                          CONSTRAINT uk_payments_gateway_order
                              UNIQUE (gateway_order_id),
                          CONSTRAINT uk_payments_gateway_payment
                              UNIQUE (gateway_payment_id),
                          CONSTRAINT fk_payments_order
                              FOREIGN KEY (order_id) REFERENCES orders(id),

                          INDEX idx_payments_order (order_id),
                          INDEX idx_payments_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
