CREATE TABLE reviews (
                         id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                         order_id      BIGINT        NOT NULL,
                         customer_id   BIGINT        NOT NULL,
                         restaurant_id BIGINT        NOT NULL,
                         rating        INT           NOT NULL,
                         comment       VARCHAR(1000),
                         created_at    DATETIME(6)   NOT NULL,
                         updated_at    DATETIME(6)   NOT NULL,
                         version       BIGINT        NOT NULL DEFAULT 0,
                         CONSTRAINT uk_reviews_order UNIQUE (order_id),
                         CONSTRAINT fk_reviews_order      FOREIGN KEY (order_id)      REFERENCES orders(id),
                         CONSTRAINT fk_reviews_customer   FOREIGN KEY (customer_id)   REFERENCES users(id),
                         CONSTRAINT fk_reviews_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
                         INDEX idx_reviews_restaurant (restaurant_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;