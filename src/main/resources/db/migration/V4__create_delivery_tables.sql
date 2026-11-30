CREATE TABLE delivery_partners (
                                   id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   user_id         BIGINT      NOT NULL,
                                   vehicle_type    VARCHAR(20) NOT NULL,
                                   vehicle_number  VARCHAR(20) NOT NULL,
                                   is_available    BOOLEAN     NOT NULL DEFAULT FALSE,
                                   created_at      DATETIME(6) NOT NULL,
                                   updated_at      DATETIME(6) NOT NULL,
                                   version         BIGINT      NOT NULL DEFAULT 0,
                                   CONSTRAINT uk_delivery_partners_user UNIQUE (user_id),
                                   CONSTRAINT fk_delivery_partners_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE deliveries (
                            id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                            order_id      BIGINT      NOT NULL,
                            partner_id    BIGINT      NOT NULL,
                            assigned_at   DATETIME(6) NOT NULL,
                            picked_up_at  DATETIME(6) NULL,
                            delivered_at  DATETIME(6) NULL,
                            created_at    DATETIME(6) NOT NULL,
                            updated_at    DATETIME(6) NOT NULL,
                            version       BIGINT      NOT NULL DEFAULT 0,
                            CONSTRAINT uk_deliveries_order   UNIQUE (order_id),
                            CONSTRAINT fk_deliveries_order   FOREIGN KEY (order_id)   REFERENCES orders(id),
                            CONSTRAINT fk_deliveries_partner FOREIGN KEY (partner_id) REFERENCES delivery_partners(id),
                            INDEX idx_deliveries_partner (partner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;