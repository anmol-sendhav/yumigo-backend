CREATE TABLE coupons (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         code VARCHAR(50) NOT NULL UNIQUE,
                         description VARCHAR(255),
                         discount_type VARCHAR(20) NOT NULL,
                         discount_value DECIMAL(10,2) NOT NULL,
                         max_discount DECIMAL(10,2),
                         min_order_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                         valid_from DATETIME(6) NOT NULL,
                         valid_to DATETIME(6) NOT NULL,
                         usage_limit INT,
                         used_count INT NOT NULL DEFAULT 0,
                         is_active BOOLEAN NOT NULL DEFAULT TRUE,
                         created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                         updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                         ON UPDATE CURRENT_TIMESTAMP(6),
                         version BIGINT NOT NULL DEFAULT 0
);