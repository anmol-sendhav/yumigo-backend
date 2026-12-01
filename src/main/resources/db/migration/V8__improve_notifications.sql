DELETE FROM notifications WHERE user_id NOT IN (SELECT id FROM users);
UPDATE notifications SET order_id = NULL
WHERE order_id IS NOT NULL AND order_id NOT IN (SELECT id FROM orders);

ALTER TABLE notifications
    ADD CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
            ON DELETE CASCADE,
    ADD CONSTRAINT fk_notifications_order
    FOREIGN KEY (order_id)
    REFERENCES orders(id)
    ON DELETE SET NULL,
    ADD INDEX idx_notifications_user_read_created
    (user_id, is_read, created_at);