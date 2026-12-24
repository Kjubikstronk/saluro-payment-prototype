CREATE TABLE codes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(19) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL,
    original_amount DECIMAL(19,2) NOT NULL,
    remaining_amount DECIMAL(19,2) NOT NULL,
    created_by BIGINT,
    created_for BIGINT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_used_at TIMESTAMP NULL,
    CONSTRAINT fk_codes_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_codes_created_for FOREIGN KEY (created_for) REFERENCES users(id),
    INDEX idx_codes_code (code),
    INDEX idx_codes_type_active (type, is_active),
    INDEX idx_codes_created_for (created_for)
);

