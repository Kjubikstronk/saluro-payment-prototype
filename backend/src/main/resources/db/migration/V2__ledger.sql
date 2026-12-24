ALTER TABLE users
    ADD COLUMN balance DECIMAL(19,2) NOT NULL DEFAULT 0.00;

CREATE TABLE transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id BIGINT NOT NULL,
    recipient_id BIGINT NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    metadata VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_sender FOREIGN KEY (sender_id) REFERENCES users(id),
    CONSTRAINT fk_transactions_recipient FOREIGN KEY (recipient_id) REFERENCES users(id),
    INDEX idx_transactions_sender (sender_id),
    INDEX idx_transactions_recipient (recipient_id),
    INDEX idx_transactions_created_at (created_at)
);
