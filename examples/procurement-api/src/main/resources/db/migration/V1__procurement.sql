CREATE TABLE purchase_request (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(120) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(16) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT chk_purchase_amount CHECK (amount > 0),
    CONSTRAINT chk_purchase_status CHECK (status IN ('DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED')),
    INDEX idx_purchase_created (created_at, id),
    INDEX idx_purchase_status_created (status, created_at, id)
);

CREATE TABLE purchase_transition (
    id BIGINT NOT NULL AUTO_INCREMENT,
    purchase_id BIGINT NOT NULL,
    from_status VARCHAR(16) NOT NULL,
    to_status VARCHAR(16) NOT NULL,
    actor VARCHAR(80) NOT NULL,
    reason VARCHAR(300) NOT NULL,
    occurred_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_transition_purchase FOREIGN KEY (purchase_id) REFERENCES purchase_request(id),
    INDEX idx_transition_purchase (purchase_id, id)
);
