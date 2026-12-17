CREATE TABLE member (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    login_id      VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64)    NOT NULL,
    name          VARCHAR(50) NOT NULL,
    phone         VARCHAR(20),
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
